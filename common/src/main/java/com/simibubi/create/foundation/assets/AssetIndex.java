package com.simibubi.create.foundation.assets;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.foundation.assets.AssetManifest.Entry;

record AssetIndex(Map<String, String> files) {
	static @Nullable AssetIndex read(Path file) {
		try {
			Map<String, String> files = new HashMap<>();
			for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
				int tab = line.indexOf('\t');
				if (tab > 0) {
					files.put(line.substring(0, tab), line.substring(tab + 1));
				}
			}
			return new AssetIndex(files);
		} catch (IOException e) {
			return null;
		}
	}

	static void write(AssetFolder folder, Path file, Set<Entry> missing) throws IOException {
		StringBuilder out = new StringBuilder();
		for (Entry entry : folder.entries()) {
			if (missing.contains(entry)) {
				continue;
			}
			Path written = AssetFolder.resolve(folder.path(), entry.output());
			out.append(entry.output()).append('\t').append(line(folder, entry, written)).append('\n');
		}
		Path part = file.resolveSibling(file.getFileName() + ".part");
		Files.deleteIfExists(part);
		Files.writeString(part, out, StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
		Files.move(part, file, StandardCopyOption.REPLACE_EXISTING);
	}

	static List<Entry> missing(AssetFolder folder, @Nullable AssetIndex index, AtomicBoolean unsaved) throws IOException {
		int threads = Math.max(2, Math.min(8, Runtime.getRuntime().availableProcessors()));
		ExecutorService pool = Executors.newFixedThreadPool(threads, runnable -> {
			Thread thread = new Thread(runnable, "Create Beta asset check");
			thread.setDaemon(true);
			return thread;
		});
		try {
			List<Entry> entries = folder.entries();
			List<Future<Boolean>> checks = new ArrayList<>(entries.size());
			for (Entry entry : entries) {
				Path file = AssetFolder.resolve(folder.path(), entry.output());
				checks.add(pool.submit(() -> isCurrent(folder, entry, file, index, unsaved)));
			}
			List<Entry> missing = new ArrayList<>();
			for (int i = 0; i < entries.size(); i++) {
				if (!checks.get(i).get()) {
					missing.add(entries.get(i));
				}
			}
			return missing;
		} catch (Exception e) {
			throw new IOException("Couldn't check the asset folder " + folder.path(), e);
		} finally {
			pool.shutdownNow();
		}
	}

	private static boolean isCurrent(AssetFolder folder, Entry entry, Path file, @Nullable AssetIndex index, AtomicBoolean unsaved)
		throws IOException {
		if (!Files.isRegularFile(file)) {
			return false;
		}
		if (index != null && line(folder, entry, file).equals(index.files().get(entry.output()))) {
			return true;
		}
		if (entry.transform() != null || !entry.accepts(AssetManifest.sha256(Files.readAllBytes(file)))) {
			return false;
		}
		unsaved.set(true);
		return true;
	}

	private static String line(AssetFolder folder, Entry entry, Path file) throws IOException {
		FileTime time = Files.getLastModifiedTime(file);
		return Files.size(file) + "\t" + time.toMillis() + "\t" + folder.recipe(entry);
	}
}
