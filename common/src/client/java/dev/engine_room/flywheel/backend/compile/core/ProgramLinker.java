package dev.engine_room.flywheel.backend.compile.core;

import static org.lwjgl.opengl.GL11.GL_TRUE;
import static org.lwjgl.opengl.GL20.*;

import java.util.List;
import java.util.function.Consumer;

import dev.engine_room.flywheel.backend.compile.FlwPrograms;
import dev.engine_room.flywheel.backend.gl.shader.GlProgram;
import dev.engine_room.flywheel.backend.gl.shader.GlShader;

public class ProgramLinker {

	public ProgramLinker() {
	}

	public GlProgram link(List<GlShader> shaders, Consumer<GlProgram> preLink) {
		return linkInternal(shaders, preLink).unwrap();
	}

	private LinkResult linkInternal(List<GlShader> shaders, Consumer<GlProgram> preLink) {
		String cacheKey = ProgramBinaryCache.key(shaders);
		if (cacheKey != null) {
			GlProgram cached = ProgramBinaryCache.load(cacheKey);
			if (cached != null) {
				FlwPrograms.LOGGER.debug("Loaded program {} from the binary cache", cacheKey);
				return LinkResult.success(cached, "");
			}
		}

		int handle = glCreateProgram();
		var out = new GlProgram(handle);

		for (GlShader shader : shaders) {
			glAttachShader(handle, shader.handle());
		}

		preLink.accept(out);

		if (cacheKey != null) {
			ProgramBinaryCache.prepare(handle);
		}
		glLinkProgram(handle);
		String log = glGetProgramInfoLog(handle);

		if (linkSuccessful(handle)) {
			if (cacheKey != null) {
				ProgramBinaryCache.save(cacheKey, handle);
			}
			return LinkResult.success(out, log);
		}
		out.delete();
		return LinkResult.failure(log);
	}

	private static boolean linkSuccessful(int handle) {
		return glGetProgrami(handle, GL_LINK_STATUS) == GL_TRUE;
	}

}
