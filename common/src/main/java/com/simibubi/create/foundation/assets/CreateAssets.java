package com.simibubi.create.foundation.assets;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.simibubi.create.Create;
import com.simibubi.create.foundation.assets.AssetDownloader.Wanted;
import com.simibubi.create.foundation.assets.AssetManifest.Entry;
import com.simibubi.create.platform.Services;
import com.simibubi.create.platform.services.IPlatformHelper.ModInfo;

public final class CreateAssets {
	public static final String MANIFEST = "createbeta/assets.manifest";
	private static final String LANG_ADDITIONS = "createbeta/lang_additions.json";
	private static final String EDITS = "createbeta/asset_patches.json";
	private static final String SERVER_LANG = "assets/[^/]+/lang/en_us\\.json";
	private static final String INDEX = ".index";
	private static final String LOCK = ".lock";
	private static final String MOD_PACK_PREFIX = "mod/";
	private static final long LONGEST_WAIT = TimeUnit.SECONDS.toNanos(5);
	private static final long LOCK_RETRY_MILLIS = 250;
	static final Logger LOGGER = LoggerFactory.getLogger("Create Beta");

	private static final AtomicBoolean STARTED = new AtomicBoolean();
	private static volatile CompletableFuture<Boolean> job = new CompletableFuture<>();
	private static volatile List<AssetFolder> folders = List.of();
	private static volatile List<AssetFolder> incomplete = List.of();
	private static volatile @Nullable Problem problem;
	private static volatile boolean setupFailed;
	private static volatile int missing;
	private static volatile List<Wanted> needed = List.of();
	private static volatile List<Wanted> stillMissing = List.of();
	private static volatile List<AssetError> errors = List.of();
	private static volatile Stage stage = Stage.CHECKING;
	private static volatile int total;
	private static volatile @Nullable AssetDownloader downloader;
	private static volatile boolean cancelled;
	private static volatile boolean readIncomplete;
	private static final AtomicBoolean WAITED_IN_VAIN = new AtomicBoolean();
	private static final AtomicLong WAIT_UNTIL = new AtomicLong();

	public enum Problem {
		SETUP,
		DOWNLOAD,
		DISK,
		CANCELLED,
		JAR
	}

	public record Progress(Stage stage, int done, int total, long bytes) {
	}

	public enum Stage {
		CHECKING,
		WAITING,
		DOWNLOADING,
		READING_JAR
	}

	private CreateAssets() {
	}

	public static void start() {
		if (!STARTED.compareAndSet(false, true)) {
			return;
		}
		List<ModInfo> mods = Services.PLATFORM.getMods().stream()
			.sorted(Comparator.comparing((ModInfo mod) -> !mod.id().equals(Create.ID)).thenComparing(ModInfo::id)).toList();
		List<AssetFolder> found = new ArrayList<>();
		for (ModInfo mod : mods) {
			try (InputStream in = Services.PLATFORM.openModFile(mod.id(), MANIFEST)) {
				if (in != null) {
					AssetManifest manifest = AssetManifest.read(in);
					if (found.stream().noneMatch(folder -> folder.digest().equals(manifest.digest()))) {
						found.add(prepare(mod, manifest, found));
					}
				} else if (mod.id().equals(Create.ID)) {
					throw new IOException("The asset manifest is missing from the jar");
				}
			} catch (IOException | RuntimeException e) {
				LOGGER.error("Couldn't prepare the asset folder of {}", mod.name(), e);
				setupFailed = true;
			}
		}
		folders = List.copyOf(found);
		launch(job, List.of(), false);
	}

	private static AssetFolder prepare(ModInfo mod, AssetManifest manifest, List<AssetFolder> others) throws IOException {
		Path path = AssetFolder.locate(manifest.folder());
		if (path == null) {
			throw new IOException("The folder can't be used");
		}
		for (AssetFolder other : others) {
			if (other.path().startsWith(path) || path.startsWith(other.path())) {
				throw new IOException(path + " already belongs to " + other.mod().name());
			}
		}
		List<Entry> wanted = Services.PLATFORM.isDedicatedServer()
			? manifest.entries().stream().filter(entry -> entry.output().matches(SERVER_LANG)).toList()
			: manifest.entries();
		AssetFolder folder = new AssetFolder(mod, path, manifest.digest(), wanted, readJson(mod, LANG_ADDITIONS), readJson(mod, EDITS));
		folder.createFolders();
		return folder;
	}

	public static CompletableFuture<Boolean> retry() {
		return again(List.of());
	}

	public static CompletableFuture<Boolean> useJars(List<Path> files) {
		cancel();
		return job.handle((ok, error) -> again(List.copyOf(files))).thenCompose(next -> next);
	}

	private static synchronized CompletableFuture<Boolean> again(List<Path> files) {
		CompletableFuture<Boolean> current = job;
		if (!current.isDone() || Boolean.TRUE.equals(current.getNow(false))) {
			return current;
		}
		CompletableFuture<Boolean> next = new CompletableFuture<>();
		launch(next, files, true);
		job = next;
		return next;
	}

	public static void cancel() {
		if (job.isDone()) {
			return;
		}
		cancelled = true;
		AssetDownloader current = downloader;
		if (current != null) {
			current.stop();
		}
	}

	public static CompletableFuture<Boolean> job() {
		return job;
	}

	public static @Nullable Progress progress() {
		if (job.isDone()) {
			return null;
		}
		AssetDownloader current = downloader;
		return current == null ? new Progress(stage, 0, 0, 0)
			: new Progress(stage, Math.max(0, total - current.filesLeft()), total, current.bytesReceived());
	}

	public record Need(String jar, String mods, int missing) {
	}

	public static List<Need> needs() {
		AssetDownloader current = downloader;
		Map<String, Long> missing = (current == null ? stillMissing : current.missing()).stream()
			.collect(Collectors.groupingBy(CreateAssets::jarName, Collectors.counting()));
		Map<String, Set<String>> mods = new TreeMap<>();
		for (Wanted file : needed) {
			mods.computeIfAbsent(jarName(file), jar -> new TreeSet<>()).add(file.folder().mod().name());
		}
		return mods.entrySet().stream()
			.map(entry -> new Need(entry.getKey(), String.join(", ", entry.getValue()), missing.getOrDefault(entry.getKey(), 0L).intValue())).toList();
	}

	private static String jarName(Wanted file) {
		return file.entry().source().jarName();
	}

	public static List<AssetError> errors() {
		AssetDownloader current = downloader;
		return current == null ? errors : current.errors();
	}

	public static boolean reloadDue() {
		return readIncomplete && job.isDone() && job.getNow(false);
	}

	public static void reloading() {
		readIncomplete = false;
	}

	public static @Nullable Problem problem() {
		return problem;
	}

	public static int missingFiles() {
		return missing;
	}

	public static List<AssetFolder> incompleteFolders() {
		return incomplete;
	}

	private static void launch(CompletableFuture<Boolean> result, List<Path> files, boolean repeated) {
		cancelled = false;
		stage = Stage.CHECKING;
		problem = null;
		missing = 0;
		errors = List.of();
		needed = List.of();
		stillMissing = List.of();
		incomplete = List.of();
		Thread thread = new Thread(() -> {
			boolean ok = false;
			try {
				ok = run(folders, files, repeated);
			} finally {
				downloader = null;
				if (!ok && cancelled) {
					problem = Problem.CANCELLED;
				} else if (!ok && problem == null) {
					problem = Problem.DISK;
				} else if (ok && setupFailed) {
					ok = false;
					problem = Problem.SETUP;
				}
				result.complete(ok);
			}
		}, "Create Beta assets");
		thread.setDaemon(true);
		thread.start();
	}

	public static @Nullable AssetFolder folder(String modId) {
		for (AssetFolder folder : folders) {
			if (folder.mod().id().equals(modId)) {
				return folder;
			}
		}
		return null;
	}

	public static List<Path> serverLanguages() {
		awaitReady();
		return folders.stream()
			.flatMap(folder -> folder.entries().stream().filter(entry -> entry.output().matches(SERVER_LANG))
				.map(entry -> folder.path().resolve(entry.output())))
			.filter(Files::isRegularFile).toList();
	}

	public static List<AssetFolder> foldersOf(String packId) {
		List<String> ids = packId.startsWith(MOD_PACK_PREFIX) ? List.of(packId.substring(MOD_PACK_PREFIX.length()).split(",")) : List.of(packId);
		return folders.stream().filter(folder -> ids.contains(folder.mod().id())).toList();
	}

	public static boolean awaitReady() {
		CompletableFuture<Boolean> current = job;
		boolean ready = false;
		try {
			long now = System.nanoTime();
			long until = WAIT_UNTIL.updateAndGet(set -> set == 0 ? now + LONGEST_WAIT : set);
			ready = current.isDone() ? current.join() : until > now && current.get(until - now, TimeUnit.NANOSECONDS);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		} catch (ExecutionException | TimeoutException ignored) {
		}
		if (!ready) {
			if (!current.isDone() && !WAITED_IN_VAIN.getAndSet(true)) {
				LOGGER.info("The assets are still on their way, so the game starts without them for now");
			}
			readIncomplete = true;
		}
		return ready;
	}

	private static boolean lock(FileChannel channel) throws IOException {
		boolean waited = false;
		while (channel.tryLock() == null) {
			if (cancelled) {
				throw new IOException("Another copy of the game is still using the folder");
			}
			waited = true;
			stage = Stage.WAITING;
			try {
				Thread.sleep(LOCK_RETRY_MILLIS);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				throw new IOException(e);
			}
		}
		stage = Stage.CHECKING;
		return waited;
	}

	private static boolean run(List<AssetFolder> folders, List<Path> files, boolean repeated) {
		long started = System.nanoTime();
		List<FileChannel> locks = new ArrayList<>();
		try {
			List<Wanted> outdated = new ArrayList<>();
			Set<AssetFolder> stale = new LinkedHashSet<>();
			Set<AssetFolder> broken = new LinkedHashSet<>();
			boolean changed = repeated;
			for (AssetFolder folder : folders) {
				try {
					FileChannel channel = FileChannel.open(folder.path().resolve(LOCK), StandardOpenOption.CREATE,
						StandardOpenOption.WRITE, LinkOption.NOFOLLOW_LINKS);
					locks.add(channel);
					changed |= lock(channel);
					folder.forgetRefused();
					AtomicBoolean unsaved = new AtomicBoolean();
					List<Entry> wanted = AssetIndex.missing(folder, AssetIndex.read(folder.path().resolve(INDEX)), unsaved);
					wanted.forEach(entry -> outdated.add(new Wanted(folder, entry)));
					if (!wanted.isEmpty() || unsaved.get()) {
						stale.add(folder);
					}
				} catch (IOException | RuntimeException e) {
					LOGGER.error("Couldn't check the asset folder of {}", folder.mod().name(), e);
					broken.add(folder);
				}
			}
			Collection<Wanted> left = List.of();
			if (!outdated.isEmpty()) {
				changed = true;
				total = outdated.size();
				needed = List.copyOf(outdated);
				try (AssetDownloader current = new AssetDownloader(AssetDownloader.Hosts.REAL)) {
					stage = files.isEmpty() ? Stage.DOWNLOADING : Stage.READING_JAR;
					downloader = current;
					if (cancelled) {
						current.stop();
					}
					left = files.isEmpty() ? current.download(outdated) : current.readJars(files, outdated);
					errors = current.errors();
				}
			}
			Set<AssetFolder> unfinished = left.stream().map(Wanted::folder).collect(Collectors.toCollection(LinkedHashSet::new));
			for (AssetFolder folder : stale) {
				Set<Entry> absent = left.stream().filter(file -> file.folder() == folder).map(Wanted::entry).collect(Collectors.toSet());
				try {
					AssetIndex.write(folder, folder.path().resolve(INDEX), absent);
				} catch (IOException | RuntimeException e) {
					LOGGER.error("Couldn't save the asset index of {}", folder.mod().name(), e);
					broken.add(folder);
				}
			}
			unfinished.addAll(broken);
			if (!unfinished.isEmpty()) {
				LOGGER.warn("{} asset files of {} couldn't be downloaded or checked", left.size(),
					unfinished.stream().map(folder -> folder.mod().name()).collect(Collectors.joining(", ")));
				missing = left.size();
				stillMissing = List.copyOf(left);
				incomplete = List.copyOf(unfinished);
				problem = left.stream().allMatch(file -> file.folder().refused(file.entry())) ? Problem.DISK
					: files.isEmpty() ? Problem.DOWNLOAD : Problem.JAR;
				return false;
			}
			if (!outdated.isEmpty()) {
				LOGGER.info("Fetched {} asset files in {} ms", outdated.size(), (System.nanoTime() - started) / 1_000_000);
			}
			if (!changed) {
				readIncomplete = false;
			}
			return true;
		} catch (RuntimeException e) {
			LOGGER.error("Couldn't fetch the assets", e);
			problem = Problem.DISK;
			return false;
		} finally {
			for (FileChannel lock : locks) {
				try {
					lock.close();
				} catch (IOException e) {
					LOGGER.warn("Couldn't let go of an asset folder: {}", e.toString());
				}
			}
		}
	}

	private static JsonObject readJson(ModInfo mod, String file) throws IOException {
		try (InputStream in = Services.PLATFORM.openModFile(mod.id(), file)) {
			return in == null ? new JsonObject()
				: JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
		}
	}
}
