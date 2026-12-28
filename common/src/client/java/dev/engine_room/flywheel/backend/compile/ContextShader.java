package dev.engine_room.flywheel.backend.compile;

import java.util.Locale;
import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

import dev.engine_room.flywheel.backend.Samplers;
import dev.engine_room.flywheel.backend.compile.core.Compilation;
import dev.engine_room.flywheel.backend.gl.shader.GlProgram;

public enum ContextShader {
	DEFAULT(
		null, $ -> {
	}
	),
	CRUMBLING("_FLW_CRUMBLING", program -> program.setSamplerBinding("_flw_crumblingTex", Samplers.CRUMBLING)),
	EMBEDDED(
		"FLW_EMBEDDED", $ -> {
	}
	),
	EMBEDDED_CRUMBLING("FLW_EMBEDDED", CRUMBLING);

	@Nullable
	private final String define;
	private final Consumer<GlProgram> onLink;
	@Nullable
	private final ContextShader base;

	ContextShader(@Nullable String define, Consumer<GlProgram> onLink) {
		this.define = define;
		this.onLink = onLink;
		this.base = null;
	}

	ContextShader(String define, ContextShader base) {
		this.define = define;
		this.onLink = base.onLink;
		this.base = base;
	}

	public static ContextShader crumbling(boolean embedded) {
		return embedded ? EMBEDDED_CRUMBLING : CRUMBLING;
	}

	public void onLink(GlProgram program) {
		onLink.accept(program);
	}

	public void onCompile(Compilation comp) {
		if (base != null) {
			base.onCompile(comp);
		}
		if (define != null) {
			comp.define(define);
		}
	}

	public String nameLowerCase() {
		return name().toLowerCase(Locale.ROOT);
	}
}
