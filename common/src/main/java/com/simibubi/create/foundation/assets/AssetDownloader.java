package com.simibubi.create.foundation.assets;

import java.io.BufferedInputStream;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.foundation.assets.AssetError.Reason;
import com.simibubi.create.foundation.assets.AssetManifest.Entry;
import com.simibubi.create.foundation.assets.AssetManifest.Source;

final class AssetDownloader implements AutoCloseable {
	private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(10);
	private static final long STALL_SECONDS = 15;
	private static final long SLOW_BYTES = STALL_SECONDS * (32 << 10);
	private static final long SLOWEST_JAR_BYTES = STALL_SECONDS * (4 << 10);
	private static final long MAX_ARCHIVE_BYTES = 256L << 20;
	private static final int ARCHIVE_THRESHOLD = 100;
	private static final int MAX_FILE_BYTES = 32 << 20;
	private static final int FILE_REQUESTS = 16;
	private static final int ATTEMPTS = 3;
	private static final int QUICK_ATTEMPTS = 2;
	private static final Duration HEADERS_TIMEOUT = Duration.ofSeconds(20);
	private static final long FILE_TIMEOUT_SECONDS = 60;
	private static final int GIVE_UP_AFTER = 8;

	private final Hosts hosts;
	private final HttpClient http;
	private final ExecutorService workers;
	private final ExecutorService streams;
	private final ScheduledExecutorService watchdog;
	private final AtomicLong received = new AtomicLong();
	private volatile List<Set<Wanted>> pending = List.of();
	private final Map<String, AssetError> errors = Collections.synchronizedMap(new LinkedHashMap<>());
	private volatile boolean stopped;

	record Hosts(String archives, String files, String jars) {
		static final Hosts REAL = new Hosts("https://codeload.github.com/", "https://raw.githubusercontent.com/", "https://cdn.modrinth.com/data/");
	}

	record Wanted(AssetFolder folder, Entry entry) {
	}

	AssetDownloader(Hosts hosts) {
		this.hosts = hosts;
		this.workers = Executors.newFixedThreadPool(Math.max(2, Math.min(8, Runtime.getRuntime().availableProcessors())),
			named("Create Beta asset writer"));
		this.streams = Executors.newCachedThreadPool(named("Create Beta asset download"));
		this.watchdog = Executors.newSingleThreadScheduledExecutor(named("Create Beta asset watchdog"));
		this.http = HttpClient.newBuilder()
			.version(HttpClient.Version.HTTP_2)
			.connectTimeout(CONNECT_TIMEOUT)
			.followRedirects(HttpClient.Redirect.NEVER)
			.executor(streams)
			.build();
	}

	Collection<Wanted> download(List<Wanted> files) {
		Map<Source, Set<Wanted>> bySource = new HashMap<>();
		for (Wanted file : files) {
			bySource.computeIfAbsent(file.entry().source(), source -> ConcurrentHashMap.newKeySet()).add(file);
		}
		pending = List.copyOf(bySource.values());
		List<CompletableFuture<Void>> sources = new ArrayList<>();
		bySource.forEach((source, left) -> sources.add(CompletableFuture.runAsync(() -> {
			try {
				fetch(source, left);
			} catch (RuntimeException e) {
				if (!stopped) {
					CreateAssets.LOGGER.warn("Couldn't download the assets of {}", source.repository(), e);
				}
			}
		}, streams)));
		sources.forEach(CompletableFuture::join);
		return bySource.values().stream().flatMap(Set::stream).toList();
	}

	Collection<Wanted> readJars(List<Path> jars, List<Wanted> files) {
		Set<Wanted> left = ConcurrentHashMap.newKeySet();
		left.addAll(files);
		pending = List.of(left);
		for (Path jar : jars) {
			List<Future<?>> writes = new ArrayList<>();
			try (InputStream in = new BufferedInputStream(Files.newInputStream(jar))) {
				searchJar(new ZipInputStream(in), left, writes);
			} catch (IOException | RuntimeException e) {
				CreateAssets.LOGGER.warn("Couldn't read {}: {}", jar.getFileName(), e.toString());
				failed(new AssetError(jar.getFileName().toString(), Reason.JAR, ""));
			} finally {
				awaitAll(writes);
			}
		}
		return left;
	}

	List<Wanted> missing() {
		return pending.stream().flatMap(Set::stream).toList();
	}

	int filesLeft() {
		return pending.stream().mapToInt(Set::size).sum();
	}

	List<AssetError> errors() {
		synchronized (errors) {
			return List.copyOf(errors.values());
		}
	}

	private void failed(AssetError error) {
		boolean known = error.reason() == Reason.REFUSED && errors.containsKey(error.place() + Reason.OFFLINE);
		if (!stopped && !known) {
			errors.putIfAbsent((error.reason() == Reason.DISK ? "" : error.place()) + error.reason(), error);
		}
	}

	long bytesReceived() {
		return received.get();
	}

	void stop() {
		stopped = true;
		http.shutdownNow();
		streams.shutdownNow();
		watchdog.shutdownNow();
		for (Runnable dropped : workers.shutdownNow()) {
			if (dropped instanceof Future<?> write) {
				write.cancel(false);
			}
		}
	}

	private void fetch(Source source, Set<Wanted> left) {
		if (left.size() >= ARCHIVE_THRESHOLD) {
			readArchive(source, left);
		}
		if (worthTrying(left) && left.size() < ARCHIVE_THRESHOLD) {
			fetchFiles(source, left, QUICK_ATTEMPTS);
		}
		if (worthTrying(left)) {
			readJar(source, left);
		}
		if (worthTrying(left)) {
			fetchFiles(source, left, ATTEMPTS);
		}
	}

	private boolean worthTrying(Set<Wanted> left) {
		return !stopped && left.stream().anyMatch(file -> !file.folder().refused(file.entry()));
	}

	private void readArchive(Source source, Set<Wanted> left) {
		Map<String, List<Wanted>> byPath = new HashMap<>();
		for (Wanted file : left) {
			byPath.computeIfAbsent(file.entry().sourcePath(), path -> new ArrayList<>()).add(file);
		}
		readZip(hosts.archives() + source.repository() + "/zip/" + source.commit(), SLOW_BYTES, (zip, writes) -> {
			ZipEntry zipEntry;
			while (!byPath.isEmpty() && (zipEntry = zip.getNextEntry()) != null) {
				String name = zipEntry.getName();
				int slash = name.indexOf('/');
				List<Wanted> targets = zipEntry.isDirectory() || slash < 0 ? null : byPath.remove(name.substring(slash + 1));
				if (targets != null) {
					byte[] data = readCapped(zip);
					writes.add(workers.submit(() -> writeAll(targets, data, left)));
				}
			}
		});
	}

	private void readJar(Source source, Set<Wanted> left) {
		CreateAssets.LOGGER.info("Fetching {} asset files of {} from Modrinth instead", left.size(), source.repository());
		readZip(hosts.jars() + source.jar(), SLOWEST_JAR_BYTES, (zip, writes) -> searchJar(zip, left, writes));
	}

	private void searchJar(ZipInputStream zip, Set<Wanted> left, List<Future<?>> writes) throws IOException {
		Map<String, List<Wanted>> byHash = new HashMap<>();
		Set<String> names = new HashSet<>();
		for (Wanted file : left) {
			file.entry().hashes().forEach(hash -> byHash.computeIfAbsent(hash, key -> new ArrayList<>()).add(file));
			names.add(fileName(file.entry().sourcePath()));
		}
		searchJar(zip, true, names, byHash, new HashSet<>(left), left, writes);
	}

	private void searchJar(ZipInputStream zip, boolean outer, Set<String> names, Map<String, List<Wanted>> byHash, Set<Wanted> pending,
		Set<Wanted> left, List<Future<?>> writes) throws IOException {
		ZipEntry zipEntry;
		while (!stopped && !pending.isEmpty() && (zipEntry = zip.getNextEntry()) != null) {
			String name = zipEntry.getName();
			if (outer && name.endsWith(".jar")) {
				searchJar(new ZipInputStream(zip), false, names, byHash, pending, left, writes);
			} else if (names.contains(fileName(name))) {
				byte[] data = readCapped(zip);
				List<Wanted> targets = byHash.get(AssetManifest.sha256(data));
				if (targets == null) {
					byte[] plain = withoutCarriageReturns(data);
					if (plain.length < data.length) {
						data = plain;
						targets = byHash.get(AssetManifest.sha256(data));
					}
				}
				if (targets != null) {
					List<Wanted> fresh = targets.stream().filter(pending::remove).toList();
					byte[] found = data;
					if (!fresh.isEmpty()) {
						writes.add(workers.submit(() -> writeAll(fresh, found, left)));
					}
				}
			}
		}
	}

	private static String fileName(String path) {
		return path.substring(path.lastIndexOf('/') + 1);
	}

	private static byte[] withoutCarriageReturns(byte[] data) {
		byte[] plain = new byte[data.length];
		int length = 0;
		for (int i = 0; i < data.length; i++) {
			if (data[i] != '\r' || i + 1 == data.length || data[i + 1] != '\n') {
				plain[length++] = data[i];
			}
		}
		return Arrays.copyOf(plain, length);
	}

	private void readZip(String address, long leastBytes, ZipReader reader) {
		List<Future<?>> writes = new ArrayList<>();
		URI uri = URI.create(address);
		AtomicBoolean slow = new AtomicBoolean();
		try {
			HttpResponse<InputStream> response = http.send(request(uri).timeout(HEADERS_TIMEOUT).build(),
				HttpResponse.BodyHandlers.ofInputStream());
			try (WatchedStream body = new WatchedStream(response.body())) {
				if (response.statusCode() != 200) {
					CreateAssets.LOGGER.warn("{} answered {}", uri, response.statusCode());
					failed(new AssetError(uri.getHost(), Reason.STATUS, Integer.toString(response.statusCode())));
					return;
				}
				ScheduledFuture<?> check = watchdog.scheduleAtFixedRate(() -> {
					if (body.tooSlow(leastBytes)) {
						slow.set(true);
						closeQuietly(body);
					}
				}, STALL_SECONDS, STALL_SECONDS, TimeUnit.SECONDS);
				try {
					reader.read(new ZipInputStream(body), writes);
				} finally {
					check.cancel(false);
				}
			}
		} catch (IOException e) {
			if (!stopped) {
				CreateAssets.LOGGER.warn("The download from {} stopped early: {}", address, e.toString());
				if (!slow.get()) {
					failed(AssetError.of(uri.getHost(), e));
				}
			}
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		} finally {
			if (slow.get()) {
				failed(new AssetError(uri.getHost(), Reason.SLOW, ""));
			}
			awaitAll(writes);
		}
	}

	private interface ZipReader {
		void read(ZipInputStream zip, List<Future<?>> writes) throws IOException;
	}

	private void fetchFiles(Source source, Set<Wanted> left, int attempts) {
		Queue<Wanted> queue = new ConcurrentLinkedQueue<>(left);
		List<CompletableFuture<Void>> requests = new ArrayList<>();
		AtomicInteger fetched = new AtomicInteger();
		AtomicInteger failed = new AtomicInteger();
		for (int i = Math.min(FILE_REQUESTS, queue.size()); i > 0; i--) {
			requests.add(CompletableFuture.runAsync(() -> {
				Wanted file;
				while (!stopped && (fetched.get() > 0 || failed.get() < GIVE_UP_AFTER) && (file = queue.poll()) != null) {
					byte[] data = fetchFile(source, file.entry(), attempts);
					if (data == null) {
						failed.incrementAndGet();
					} else {
						fetched.incrementAndGet();
						writeAll(List.of(file), data, left);
					}
				}
			}, streams));
		}
		requests.forEach(CompletableFuture::join);
	}

	private byte @Nullable [] fetchFile(Source source, Entry entry, int attempts) {
		URI uri = URI.create(hosts.files() + source.repository() + "/" + source.commit() + "/" + entry.sourcePath());
		for (int attempt = 1; attempt <= attempts && !stopped; attempt++) {
			CompletableFuture<HttpResponse<InputStream>> call = http.sendAsync(request(uri).timeout(HEADERS_TIMEOUT).build(),
				HttpResponse.BodyHandlers.ofInputStream());
			ScheduledFuture<?> deadline = null;
			try (InputStream body = new WatchedStream(call.get(FILE_TIMEOUT_SECONDS, TimeUnit.SECONDS).body())) {
				deadline = watchdog.schedule(() -> closeQuietly(body), FILE_TIMEOUT_SECONDS, TimeUnit.SECONDS);
				int status = call.join().statusCode();
				if (status != 200) {
					failed(new AssetError(uri.getHost(), Reason.STATUS, Integer.toString(status)));
				} else {
					return readCapped(body);
				}
			} catch (InterruptedException e) {
				call.cancel(true);
				Thread.currentThread().interrupt();
				return null;
			} catch (IOException | ExecutionException | TimeoutException e) {
				call.cancel(true);
				CreateAssets.LOGGER.debug("Couldn't fetch {}", uri, e);
				failed(AssetError.of(uri.getHost(), e));
			} finally {
				if (deadline != null) {
					deadline.cancel(false);
				}
			}
			if (attempt < attempts) {
				try {
					Thread.sleep(500L << attempt);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
					return null;
				}
			}
		}
		return null;
	}

	private void writeAll(List<Wanted> targets, byte[] data, Set<Wanted> left) {
		for (Wanted target : targets) {
			try {
				target.folder().write(target.entry(), data);
				left.remove(target);
			} catch (IOException | RuntimeException e) {
				CreateAssets.LOGGER.warn("Couldn't write asset {}: {}", target.entry().output(), e.toString());
				failed(target.folder().refused(target.entry()) && e instanceof IOException disk ? AssetError.disk(target.entry().output(), disk)
					: new AssetError(target.entry().sourcePath(), Reason.WRONG_FILE, ""));
			}
		}
	}

	private static HttpRequest.Builder request(URI uri) {
		return HttpRequest.newBuilder(uri)
			.header("User-Agent", "CreateBeta")
			.GET();
	}

	private static byte[] readCapped(InputStream in) throws IOException {
		byte[] data = in.readNBytes(MAX_FILE_BYTES + 1);
		if (data.length > MAX_FILE_BYTES) {
			throw new IOException("An asset file is larger than " + MAX_FILE_BYTES + " bytes");
		}
		return data;
	}

	private static void awaitAll(List<Future<?>> futures) {
		for (Future<?> future : futures) {
			try {
				future.get();
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				return;
			} catch (Exception ignored) {
			}
		}
	}

	private static ThreadFactory named(String name) {
		return runnable -> {
			Thread thread = new Thread(runnable, name);
			thread.setDaemon(true);
			return thread;
		};
	}

	@Override
	public void close() {
		stop();
	}

	private static void closeQuietly(InputStream in) {
		try {
			in.close();
		} catch (IOException ignored) {
		}
	}

	private final class WatchedStream extends FilterInputStream {
		private volatile long total;
		private long totalAtLastCheck;

		WatchedStream(InputStream in) {
			super(in);
		}

		@Override
		public int read() throws IOException {
			int b = super.read();
			count(b < 0 ? 0 : 1);
			return b;
		}

		@Override
		public int read(byte[] buffer, int offset, int length) throws IOException {
			int n = super.read(buffer, offset, length);
			count(Math.max(n, 0));
			return n;
		}

		private void count(int bytes) throws IOException {
			total += bytes;
			received.addAndGet(bytes);
			if (total > MAX_ARCHIVE_BYTES) {
				throw new IOException("The download is larger than expected");
			}
		}

		boolean tooSlow(long leastBytes) {
			long now = total;
			boolean slow = now - totalAtLastCheck < leastBytes;
			totalAtLastCheck = now;
			return slow;
		}
	}
}
