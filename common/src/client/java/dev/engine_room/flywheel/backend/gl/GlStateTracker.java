package dev.engine_room.flywheel.backend.gl;

import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL13C;
import org.lwjgl.opengl.GL20C;
import org.lwjgl.opengl.GL30C;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.backend.opengl.GlDevice;
import com.mojang.renderpearl.backend.opengl.GlStateManager;
import com.mojang.renderpearl.frontend.FrontendGpuDevice;

import dev.engine_room.flywheel.backend.gl.buffer.GlBufferType;

/**
 * Remembers bound buffers, vertex arrays and programs. Vanilla binds those with raw GL calls now, so
 * binds always go through to GL and the restore state reads the real bindings back from GL.
 */
public class GlStateTracker {
	private static final GlBufferType[] RESTORED_BUFFERS = {
		GlBufferType.ARRAY_BUFFER,
		GlBufferType.ELEMENT_ARRAY_BUFFER,
		GlBufferType.DRAW_INDIRECT_BUFFER,
		GlBufferType.UNIFORM_BUFFER,
		GlBufferType.SHADER_STORAGE_BUFFER,
		GlBufferType.DISPATCH_INDIRECT_BUFFER
	};
	private static final int[] BUFFERS = new int[GlBufferType.values().length];
	private static int vao;
	private static int program;

	public static GlStateManager stateManager() {
		return ((GlDevice) ((FrontendGpuDevice) RenderSystem.getDevice()).backend).stateManager();
	}

	public static int getBuffer(GlBufferType type) {
		return BUFFERS[type.ordinal()];
	}

	public static int getVertexArray() {
		return vao;
	}

	public static int getProgram() {
		return program;
	}

	public static State getRestoreState() {
		sync();
		return new State(BUFFERS.clone(), vao, program, stateManager().activeTexture + GL13C.GL_TEXTURE0);
	}

	public static void bindVao(int vao) {
		GL30C.glBindVertexArray(vao);
		GlStateTracker.vao = vao;
	}

	public static void bindBuffer(GlBufferType type, int buffer) {
		GL20C.glBindBuffer(type.glEnum, buffer);
		BUFFERS[type.ordinal()] = buffer;
	}

	public static void useProgram(int program) {
		GL20C.glUseProgram(program);
		GlStateTracker.program = program;
	}

	private static void sync() {
		vao = GL11C.glGetInteger(GL30C.GL_VERTEX_ARRAY_BINDING);
		program = GL11C.glGetInteger(GL20C.GL_CURRENT_PROGRAM);
		for (GlBufferType type : GlBufferType.values()) {
			BUFFERS[type.ordinal()] = -1;
		}
		for (GlBufferType type : RESTORED_BUFFERS) {
			if (isSupported(type)) {
				BUFFERS[type.ordinal()] = GL11C.glGetInteger(type.glBindingEnum);
			}
		}
	}

	private static boolean isSupported(GlBufferType type) {
		return switch (type) {
			case SHADER_STORAGE_BUFFER, DISPATCH_INDIRECT_BUFFER -> GlCompat.CAPABILITIES.OpenGL43;
			case DRAW_INDIRECT_BUFFER -> GlCompat.CAPABILITIES.OpenGL40;
			default -> true;
		};
	}

	public record State(int[] buffers, int vao, int program, int activeTexture) implements AutoCloseable {
		public void restore() {
			GL30C.glBindVertexArray(vao);
			GlStateTracker.vao = vao;

			for (GlBufferType type : RESTORED_BUFFERS) {
				int buffer = buffers[type.ordinal()];
				if (buffer >= 0 && type != GlBufferType.ELEMENT_ARRAY_BUFFER) {
					GL20C.glBindBuffer(type.glEnum, buffer);
					BUFFERS[type.ordinal()] = buffer;
				}
			}

			GL20C.glUseProgram(program);
			GlStateTracker.program = program;

			stateManager()._activeTexture(activeTexture);
		}

		@Override
		public void close() {
			restore();
		}
	}
}
