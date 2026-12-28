package com.simibubi.create.foundation.assets;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import org.jetbrains.annotations.Nullable;

public record AssetManifest(String folder, List<Entry> entries, String digest) {
	private static final Pattern SAFE_PATH = Pattern.compile("[A-Za-z0-9_\\-]+(/(?!\\.+(/|$))[A-Za-z0-9_\\-.]+)*");
	private static final Pattern REPOSITORY = Pattern.compile("[A-Za-z0-9_\\-]+/[A-Za-z0-9_\\-.]+");
	private static final Pattern COMMIT = Pattern.compile("[0-9a-f]{40}");
	private static final Pattern JAR = Pattern.compile("[A-Za-z0-9]+/versions/[A-Za-z0-9]+/[A-Za-z0-9_\\-.+%]+\\.jar");
	private static final Pattern SHA256 = Pattern.compile("[0-9a-f]{64}");

	public record Source(String repository, String commit, String jar) {
		public String jarName() {
			return URLDecoder.decode(jar.substring(jar.lastIndexOf('/') + 1).replace("+", "%2B"), StandardCharsets.UTF_8);
		}
	}

	public record Entry(String output, Source source, String sourcePath, List<String> hashes, @Nullable String transform) {
		boolean accepts(String sha256) {
			return hashes.contains(sha256);
		}
	}

	public static AssetManifest read(InputStream in) throws IOException {
		byte[] bytes = in.readAllBytes();
		BufferedReader reader = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(bytes), StandardCharsets.UTF_8));
		String folder = null;
		Map<String, Source> sources = new HashMap<>();
		Set<String> outputs = new HashSet<>();
		List<Entry> entries = new ArrayList<>();
		String line;
		while ((line = reader.readLine()) != null) {
			if (line.isEmpty()) {
				continue;
			}
			String[] parts = line.split("\t");
			if (parts.length == 5) {
				entries.add(entry(line, parts, sources));
				if (!outputs.add(parts[0])) {
					throw bad(line);
				}
				continue;
			}
			String[] words = line.split(" ");
			if (words.length == 2 && words[0].equals("folder") && folder == null && safe(words[1])) {
				folder = words[1];
			} else if (words.length == 5 && words[0].equals("source") && safe(words[2]) && REPOSITORY.matcher(words[2]).matches()
				&& COMMIT.matcher(words[3]).matches() && JAR.matcher(words[4]).matches() && !words[4].contains("..")) {
				sources.put(words[1], new Source(words[2], words[3], words[4]));
			} else {
				throw bad(line);
			}
		}
		if (folder == null) {
			throw new IOException("The asset manifest doesn't name its folder");
		}
		return new AssetManifest(folder, List.copyOf(entries), sha256(bytes));
	}

	private static Entry entry(String line, String[] parts, Map<String, Source> sources) throws IOException {
		Source source = sources.get(parts[1]);
		List<String> hashes = List.of(parts[3].split(","));
		if (source == null || !safe(parts[0]) || !safe(parts[2]) || hashes.isEmpty()
			|| !hashes.stream().allMatch(hash -> SHA256.matcher(hash).matches())) {
			throw bad(line);
		}
		return new Entry(parts[0], source, parts[2], hashes, parts[4].equals("-") ? null : parts[4]);
	}

	private static IOException bad(String line) {
		return new IOException("Bad asset manifest line: " + line);
	}

	static boolean safe(String path) {
		return SAFE_PATH.matcher(path).matches();
	}

	static String sha256(byte[] bytes) {
		try {
			return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}
}
