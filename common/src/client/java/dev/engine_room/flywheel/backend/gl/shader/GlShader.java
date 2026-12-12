package dev.engine_room.flywheel.backend.gl.shader;

import org.lwjgl.opengl.GL20;

import dev.engine_room.flywheel.backend.gl.GlObject;

public class GlShader extends GlObject {

	public final ShaderType type;
	private final String name;
	private final String sourceHash;

	public GlShader(int handle, ShaderType type, String name) {
		this(handle, type, name, null);
	}

	public GlShader(int handle, ShaderType type, String name, String sourceHash) {
		this.type = type;
		this.name = name;
		this.sourceHash = sourceHash;

		handle(handle);
	}

	/**
	 * A digest of the full source this shader was compiled from, or null when unknown.
	 */
	public String sourceHash() {
		return sourceHash;
	}

	@Override
	protected void deleteInternal(int handle) {
		GL20.glDeleteShader(handle);
	}

	@Override
	public String toString() {
		return "GlShader{" + type.name + handle() + " " + name + "}";
	}

}