package dev.engine_room.flywheel.backend.compile.core;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileTime;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.stream.Stream;

import org.jspecify.annotations.Nullable;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL41;
import org.lwjgl.system.MemoryUtil;

import dev.engine_room.flywheel.backend.compile.FlwPrograms;
import dev.engine_room.flywheel.backend.gl.GlCompat;
import dev.engine_room.flywheel.backend.gl.shader.GlProgram;
import dev.engine_room.flywheel.backend.gl.shader.GlShader;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Util;

/**
 * Keeps linked programs on disk so a program is linked once per driver, not once per session. Linking is what makes
 * the first frame with a new kind of visual stall for up to a second; loading a stored binary takes a few milliseconds.
 * Entries are keyed by the driver and the exact shader sources, so any change to either just links again.
 */
public final class ProgramBinaryCache {
	private static final int MAX_ENTRIES = 512;
	private static final boolean SUPPORTED = isSupported();
	private static final String DRIVER = GlCompat.GL_VENDOR_STRING + '|' + GlCompat.GL_RENDERER_STRING + '|' + GlCompat.GL_VERSION_STRING;
	private static boolean pruned;

	private ProgramBinaryCache() {
	}

	/**
	 * A hex digest of the given shader source.
	 */
	public static String hash(String source) {
		return HexFormat.of().formatHex(sha256().digest(source.getBytes(StandardCharsets.UTF_8)));
	}

	/**
	 * The cache key for a program built from these shaders, or null when binaries can't be cached.
	 */
	public static @Nullable String key(List<GlShader> shaders) {
		if (!SUPPORTED) {
			return null;
		}
		MessageDigest digest = sha256();
		digest.update(DRIVER.getBytes(StandardCharsets.UTF_8));
		for (GlShader shader : shaders) {
			if (shader.sourceHash() == null) {
				return null;
			}
			digest.update((byte) '|');
			digest.update(shader.type.name.getBytes(StandardCharsets.UTF_8));
			digest.update(shader.sourceHash().getBytes(StandardCharsets.UTF_8));
		}
		return HexFormat.of().formatHex(digest.digest());
	}

	/**
	 * A program loaded from the stored binary for this key, or null when there is none or the driver rejects it.
	 */
	public static @Nullable GlProgram load(String key) {
		Path file = file(key);
		byte[] bytes;
		try {
			if (!Files.isRegularFile(file)) {
				return null;
			}
			bytes = Files.readAllBytes(file);
		} catch (IOException e) {
			return null;
		}
		if (bytes.length <= Integer.BYTES) {
			forget(file);
			return null;
		}
		ByteBuffer buffer = MemoryUtil.memAlloc(bytes.length - Integer.BYTES);
		try {
			buffer.put(bytes, Integer.BYTES, bytes.length - Integer.BYTES).flip();
			int format = ByteBuffer.wrap(bytes, 0, Integer.BYTES).getInt();
			int handle = GL20.glCreateProgram();
			GL41.glProgramBinary(handle, format, buffer);
			if (GL20.glGetProgrami(handle, GL20.GL_LINK_STATUS) != GL11.GL_TRUE) {
				GL20.glDeleteProgram(handle);
				forget(file);
				return null;
			}
			touch(file);
			return new GlProgram(handle);
		} finally {
			MemoryUtil.memFree(buffer);
		}
	}

	/**
	 * Asks the driver to keep the binary of a program that is about to be linked.
	 */
	public static void prepare(int handle) {
		GL41.glProgramParameteri(handle, GL41.GL_PROGRAM_BINARY_RETRIEVABLE_HINT, GL11.GL_TRUE);
	}

	/**
	 * Stores a freshly linked program. The binary is read here; the file is written off the render thread.
	 */
	public static void save(String key, int handle) {
		int length = GL20.glGetProgrami(handle, GL41.GL_PROGRAM_BINARY_LENGTH);
		if (length <= 0) {
			return;
		}
		ByteBuffer buffer = MemoryUtil.memAlloc(length);
		byte[] bytes;
		try {
			int[] written = new int[1];
			int[] format = new int[1];
			GL41.glGetProgramBinary(handle, written, format, buffer);
			if (written[0] <= 0) {
				return;
			}
			bytes = new byte[Integer.BYTES + written[0]];
			ByteBuffer.wrap(bytes).putInt(format[0]);
			buffer.get(0, bytes, Integer.BYTES, written[0]);
		} finally {
			MemoryUtil.memFree(buffer);
		}
		Path file = file(key);
		Util.ioPool().execute(() -> write(file, bytes));
	}

	private static void write(Path file, byte[] bytes) {
		try {
			Files.createDirectories(file.getParent());
			Path temp = file.resolveSibling(file.getFileName() + ".tmp");
			Files.write(temp, bytes);
			Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
			prune(file.getParent());
		} catch (IOException e) {
			FlwPrograms.LOGGER.debug("Could not store program binary {}", file, e);
		}
	}

	private static synchronized void prune(Path dir) throws IOException {
		if (pruned) {
			return;
		}
		pruned = true;
		List<Path> entries;
		try (Stream<Path> files = Files.list(dir)) {
			entries = files.filter(p -> p.toString().endsWith(".bin")).sorted(Comparator.comparing(ProgramBinaryCache::modified).reversed()).toList();
		}
		for (Path old : entries.subList(Math.min(MAX_ENTRIES, entries.size()), entries.size())) {
			Files.deleteIfExists(old);
		}
	}

	private static FileTime modified(Path file) {
		try {
			return Files.getLastModifiedTime(file);
		} catch (IOException e) {
			return FileTime.fromMillis(0);
		}
	}

	private static void touch(Path file) {
		try {
			Files.setLastModifiedTime(file, FileTime.fromMillis(System.currentTimeMillis()));
		} catch (IOException ignored) {
		}
	}

	private static void forget(Path file) {
		try {
			Files.deleteIfExists(file);
		} catch (IOException ignored) {
		}
	}

	private static Path file(String key) {
		return Minecraft.getInstance().gameDirectory.toPath().resolve("flywheel").resolve("program_cache").resolve(key + ".bin");
	}

	private static MessageDigest sha256() {
		try {
			return MessageDigest.getInstance("SHA-256");
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}

	private static boolean isSupported() {
		if (GlCompat.CAPABILITIES == null || System.getProperty("flw.noProgramCache") != null) {
			return false;
		}
		if (!GlCompat.CAPABILITIES.OpenGL41 && !GlCompat.CAPABILITIES.GL_ARB_get_program_binary) {
			return false;
		}
		return GL11.glGetInteger(GL41.GL_NUM_PROGRAM_BINARY_FORMATS) > 0;
	}
}
