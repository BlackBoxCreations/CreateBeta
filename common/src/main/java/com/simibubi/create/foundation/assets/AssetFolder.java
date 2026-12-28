package com.simibubi.create.foundation.assets;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.jetbrains.annotations.Nullable;

import com.google.gson.JsonObject;
import com.simibubi.create.foundation.assets.AssetManifest.Entry;
import com.simibubi.create.platform.Services;
import com.simibubi.create.platform.services.IPlatformHelper.ModInfo;

public final class AssetFolder {
	private final ModInfo mod;
	private final Path path;
	private final String digest;
	private final List<Entry> entries;
	private final Map<String, String> langAdditions = new LinkedHashMap<>();
	private final JsonObject edits;
	private final Set<Entry> refused = ConcurrentHashMap.newKeySet();
	private final Set<Path> checkedFolders = ConcurrentHashMap.newKeySet();

	AssetFolder(ModInfo mod, Path path, String digest, List<Entry> entries, JsonObject langAdditions, JsonObject edits) {
		this.mod = mod;
		this.path = path;
		this.digest = digest;
		this.entries = entries;
		this.edits = edits;
		langAdditions.entrySet().forEach(line -> this.langAdditions.put(line.getKey(), line.getValue().getAsString()));
	}

	public ModInfo mod() {
		return mod;
	}

	public Path path() {
		return path;
	}

	public String[] namespaces() {
		return entries.stream().map(entry -> entry.output().split("/")).filter(parts -> parts[0].equals("assets"))
			.map(parts -> parts[1]).distinct().toArray(String[]::new);
	}

	String digest() {
		return digest;
	}

	List<Entry> entries() {
		return entries;
	}

	static @Nullable Path locate(String name) throws IOException {
		Path game = Services.PLATFORM.getGameDir().toRealPath();
		Path config = Services.PLATFORM.getConfigDir().toAbsolutePath().normalize();
		Files.createDirectories(config);
		Path target = config.toRealPath().resolve(name);
		if (Files.exists(target, LinkOption.NOFOLLOW_LINKS)) {
			target = target.toRealPath();
		}
		if (!target.startsWith(game) || target.equals(game)) {
			CreateAssets.LOGGER.error("The config folder {} is outside the game folder {}, so assets can't be fetched into it", target, game);
			return null;
		}
		return target;
	}

	void createFolders() throws IOException {
		Set<Path> dirs = new LinkedHashSet<>(Set.of(path));
		for (Entry entry : entries) {
			String[] parts = entry.output().split("/");
			int depth = parts[0].equals("assets") ? 2 : 1;
			dirs.add(path.resolve(String.join("/", List.of(parts).subList(0, Math.min(depth, parts.length - 1)))));
		}
		for (Path dir : dirs) {
			Files.createDirectories(dir);
		}
	}

	String recipe(Entry entry) {
		String transform = entry.transform();
		if (transform == null) {
			return String.join(",", entry.hashes());
		}
		Object extra = transform.equals("lang-additions") ? langAdditions : edits.get(entry.output());
		String parts = AssetTransforms.VERSION + " " + transform + " " + entry.hashes() + " " + extra;
		return AssetManifest.sha256(parts.getBytes(StandardCharsets.UTF_8));
	}

	void write(Entry entry, byte[] source) throws IOException {
		if (!entry.accepts(AssetManifest.sha256(source))) {
			throw new IOException("Downloaded " + entry.sourcePath() + " doesn't match its pinned hash");
		}
		byte[] output = entry.transform() == null ? source
			: AssetTransforms.apply(entry.transform(), source, langAdditions, edits.getAsJsonArray(entry.output()));
		Path file = resolve(path, entry.output());
		try {
			Path folder = file.getParent();
			Files.createDirectories(folder);
			if (!checkedFolders.contains(folder)) {
				if (!folder.toRealPath().startsWith(path)) {
					throw new IOException("Asset folder " + folder + " leads outside the asset folder");
				}
				checkedFolders.add(folder);
			}
			Path part = file.resolveSibling(file.getFileName() + ".part");
			Files.deleteIfExists(part);
			Files.write(part, output, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
			try {
				Files.move(part, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
			} catch (AtomicMoveNotSupportedException e) {
				Files.move(part, file, StandardCopyOption.REPLACE_EXISTING);
			}
		} catch (IOException e) {
			refused.add(entry);
			throw e;
		}
	}

	boolean refused(Entry entry) {
		return refused.contains(entry);
	}

	void forgetRefused() {
		refused.clear();
	}

	static Path resolve(Path target, String output) throws IOException {
		Path file = target.resolve(output).normalize();
		if (!file.startsWith(target) || file.equals(target)) {
			throw new IOException("Asset path " + output + " leaves the asset folder");
		}
		return file;
	}
}
