package dev.engine_room.flywheel.backend.compile;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.device.DeviceInfo;

import dev.engine_room.flywheel.api.instance.InstanceType;
import dev.engine_room.flywheel.api.material.LightShader;
import dev.engine_room.flywheel.api.material.Material;
import dev.engine_room.flywheel.api.material.MaterialShaders;
import dev.engine_room.flywheel.backend.BackendConfig;
import dev.engine_room.flywheel.backend.InternalVertex;
import dev.engine_room.flywheel.backend.MaterialShaderIndices;
import dev.engine_room.flywheel.backend.Samplers;
import dev.engine_room.flywheel.backend.compile.component.InstanceStructComponent;
import dev.engine_room.flywheel.backend.compile.component.UberShaderComponent;
import dev.engine_room.flywheel.backend.compile.core.Compilation;
import dev.engine_room.flywheel.backend.compile.core.CompilationHarness;
import dev.engine_room.flywheel.backend.compile.core.Compile;
import dev.engine_room.flywheel.backend.engine.uniform.FrameUniforms;
import dev.engine_room.flywheel.backend.engine.uniform.Uniforms;
import dev.engine_room.flywheel.backend.gl.GlCompat;
import dev.engine_room.flywheel.backend.gl.shader.GlProgram;
import dev.engine_room.flywheel.backend.gl.shader.ShaderType;
import dev.engine_room.flywheel.backend.glsl.GlslVersion;
import dev.engine_room.flywheel.backend.glsl.ShaderSources;
import dev.engine_room.flywheel.backend.glsl.SourceComponent;
import dev.engine_room.flywheel.backend.glsl.generate.FnSignature;
import dev.engine_room.flywheel.backend.glsl.generate.GlslExpr;
import dev.engine_room.flywheel.lib.material.CutoutShaders;
import dev.engine_room.flywheel.lib.util.ResourceUtil;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.resources.Identifier;

public final class PipelineCompiler {
	private static final Set<PipelineCompiler> ALL = Collections.newSetFromMap(new WeakHashMap<>());

	private static final Compile<PipelineProgramKey> PIPELINE = new Compile<>();

	private static UberShaderComponent FOG;
	private static UberShaderComponent CUTOUT;

	private static final Identifier API_IMPL_VERT = ResourceUtil.rl("internal/api_impl.vert");
	private static final Identifier API_IMPL_FRAG = ResourceUtil.rl("internal/api_impl.frag");

	private final CompilationHarness<PipelineProgramKey> harness;

	public PipelineCompiler(CompilationHarness<PipelineProgramKey> harness) {
		this.harness = harness;
		ALL.add(this);
	}

	public GlProgram get(InstanceType<?> instanceType, ContextShader contextShader, Material material, OitMode oit) {
		var light = material.light();
		var cutout = material.cutout();
		var shaders = material.shaders();
		var fog = material.fog();

		MaterialShaderIndices.fogSources().index(fog.source());

		MaterialShaderIndices.cutoutSources().index(cutout.source());

		return harness.get(new PipelineProgramKey(
			instanceType,
			contextShader,
			light,
			shaders,
			cutout != CutoutShaders.OFF,
			FrameUniforms.debugOn(),
			oit
		));
	}

	public void delete() {
		harness.delete();
	}

	public static void deleteAll() {
		createFogComponent();
		createCutoutComponent();
		ALL.forEach(PipelineCompiler::delete);
	}

	static PipelineCompiler create(
		ShaderSources sources,
		Pipeline pipeline,
		List<SourceComponent> vertexComponents,
		List<SourceComponent> fragmentComponents,
		Collection<String> extensions
	) {
		var harness = PIPELINE.program()
			.link(PIPELINE.shader(GlCompat.MAX_GLSL_VERSION, ShaderType.VERTEX).nameMapper(key -> {
					var instance = ResourceUtil.toDebugFileNameNoExtension(key.instanceType().vertexShader());

					var material = ResourceUtil.toDebugFileNameNoExtension(key.materialShaders().vertexSource());
					var context = key.contextShader().nameLowerCase();
					var debug = key.debugEnabled() ? "_debug" : "";
					return "pipeline/" + pipeline.compilerMarker() + "/" + instance + "/" + material + "_" + context + debug;
				}).requireExtensions(extensions).onCompile((rl, compilation) -> {
					if (GlCompat.MAX_GLSL_VERSION.compareTo(GlslVersion.V400) < 0 && !extensions.contains(
						"GL_ARB_gpu_shader5")) {
						compilation.define("fma(a, b, c) ((a) * (b) + (c))");
					}
				}).onCompile((key, comp) -> key.contextShader().onCompile(comp))
				.onCompile((key, comp) -> BackendConfig.INSTANCE.lightSmoothness().onCompile(comp))
				.onCompile((key, comp) -> {
					if (key.debugEnabled()) {
						comp.define("_FLW_DEBUG");
					}
				}).withResource(API_IMPL_VERT).withComponent(key -> new InstanceStructComponent(key.instanceType()))
				.withResource(key -> key.instanceType().vertexShader())
				.withResource(key -> key.materialShaders().vertexSource()).withComponents(vertexComponents)
				.withResource(InternalVertex.LAYOUT_SHADER)
				.withComponent(key -> pipeline.assembler().assemble(key.instanceType()))
				.withResource(pipeline.vertexMain()))
			.link(PIPELINE.shader(GlCompat.MAX_GLSL_VERSION, ShaderType.FRAGMENT).nameMapper(key -> {
					var context = key.contextShader().nameLowerCase();

					var material = ResourceUtil.toDebugFileNameNoExtension(key.materialShaders().fragmentSource());

					var light = ResourceUtil.toDebugFileNameNoExtension(key.light().source());
					var debug = key.debugEnabled() ? "_debug" : "";
					var cutout = key.useCutout() ? "_cutout" : "";
					var oit = key.oit().name;
					return "pipeline/" + pipeline.compilerMarker() + "/frag/" + material + "/" + light + "_" + context + cutout + debug + oit;
				}).requireExtensions(extensions).enableExtension("GL_ARB_conservative_depth")
				.onCompile((rl, compilation) -> {
					if (GlCompat.MAX_GLSL_VERSION.compareTo(GlslVersion.V400) < 0 && !extensions.contains(
						"GL_ARB_gpu_shader5")) {
						compilation.define("fma(a, b, c) ((a) * (b) + (c))");
					}
				}).onCompile((key, comp) -> key.contextShader().onCompile(comp))
				.onCompile((key, comp) -> BackendConfig.INSTANCE.lightSmoothness().onCompile(comp))
				.onCompile((key, comp) -> {
					if (key.debugEnabled()) {
						comp.define("_FLW_DEBUG");
					}
				}).onCompile((key, comp) -> {
					if (key.useCutout()) {
						comp.define("_FLW_USE_DISCARD");
					}
				}).onCompile((key, comp) -> {
					key.oit().onCompile(comp);
				}).withResource(API_IMPL_FRAG).withResource(key -> key.materialShaders().fragmentSource())
				.withComponents(fragmentComponents).withComponent(key -> FOG).withResource(key -> key.light().source())
				.with((key, fetcher) -> key.useCutout() ? CUTOUT : fetcher.get(CutoutShaders.OFF.source()))
				.withResource(pipeline.fragmentMain())).preLink((key, program) -> {
				program.bindAttribLocation("_flw_aPos", 0);
				program.bindAttribLocation("_flw_aColor", 1);
				program.bindAttribLocation("_flw_aTexCoord", 2);
				program.bindAttribLocation("_flw_aOverlay", 3);
				program.bindAttribLocation("_flw_aLight", 4);
				program.bindAttribLocation("_flw_aNormal", 5);
			}).postLink((key, program) -> {
				Uniforms.setUniformBlockBindings(program);

				program.bind();

				program.setSamplerBinding("flw_diffuseTex", Samplers.DIFFUSE);
				program.setSamplerBinding("flw_overlayTex", Samplers.OVERLAY);
				program.setSamplerBinding("flw_lightTex", Samplers.LIGHT);
				key.oit().onBinding(program);
				pipeline.onLink().accept(program);
				key.contextShader().onLink(program);

				GlProgram.unbind();
			}).harness(pipeline.compilerMarker(), sources);

		return new PipelineCompiler(harness);
	}

	public static void createFogComponent() {
		FOG = UberShaderComponent.builder(ResourceUtil.rl("fog"))
			.materialSources(MaterialShaderIndices.fogSources().all())
			.adapt(
				FnSignature.create().returnType("vec4").name("flw_fogFilter").arg("vec4", "color").build(),
				GlslExpr.variable("color")
			).switchOn(GlslExpr.variable("_flw_uberFogIndex")).build(FlwPrograms.SOURCES);
	}

	private static void createCutoutComponent() {
		CUTOUT = UberShaderComponent.builder(ResourceUtil.rl("cutout"))
			.materialSources(MaterialShaderIndices.cutoutSources().all()).adapt(
				FnSignature.create().returnType("bool").name("flw_discardPredicate").arg("vec4", "color").build(),
				GlslExpr.boolLiteral(false)
			).switchOn(GlslExpr.variable("_flw_uberCutoutIndex")).build(FlwPrograms.SOURCES);
	}

	/**
	 * Represents the entire context of a program's usage.
	 *
	 * @param instanceType  The instance shader to use.
	 * @param contextShader The context shader to use.
	 * @param light         The light shader to use.
	 */
	public record PipelineProgramKey(InstanceType<?> instanceType, ContextShader contextShader, LightShader light,
									 MaterialShaders materialShaders, boolean useCutout, boolean debugEnabled,
									 OitMode oit) {
	}

	public enum OitMode {
		OFF("", "", OitMode::none, OitMode::none),
		DEPTH_RANGE("_FLW_DEPTH_RANGE", "_depth_range", OitMode::flwDefine, OitMode::flwSampler),
		GENERATE_COEFFICIENTS("_FLW_COLLECT_COEFFS", "_generate_coefficients", OitMode::flwDefine, OitMode::flwSampler),
		EVALUATE("_FLW_EVALUATE", "_resolve", OitMode::flwDefine, OitMode::flwSampler),
		VANILLA_DEPTH_BOUNDS("OIT_DEPTH_BOUNDS", "_vanilla_depth_bounds", OitMode::vanillaDefine, OitMode::none),
		VANILLA_TRANSMITTANCE(
			"OIT_TRANSMITTANCE",
			"_vanilla_transmittance",
			OitMode::vanillaDefine,
			OitMode::vanillaTransmittanceSampler
		),
		VANILLA_ACCUMULATE(
			"OIT_ACCUMULATE",
			"_vanilla_accumulate",
			OitMode::vanillaDefine,
			OitMode::vanillaAccumulateSampler
		),
		;

		public final String define;
		public final String name;
		private final BiConsumer<Compilation, OitMode> onCompile;
		private final Consumer<GlProgram> onBinding;

		OitMode(String define, String name, BiConsumer<Compilation, OitMode> onCompile, Consumer<GlProgram> onBinding) {
			this.define = define;
			this.name = name;
			this.onCompile = onCompile;
			this.onBinding = onBinding;
		}

		private void onCompile(Compilation comp) {
			onCompile.accept(comp, this);
		}

		private void onBinding(GlProgram program) {
			onBinding.accept(program);
		}

		private static void none(Compilation comp, OitMode oit) {
		}

		private static void none(GlProgram program) {
		}

		private static void vanillaDefine(Compilation comp, OitMode oit) {
			comp.define("OIT");
			comp.define("OIT_WAVELET_RANK", Integer.toString(LevelRenderer.OIT_WAVELET_RANK));
			comp.define("OIT_COEFF_COUNT", Integer.toString(LevelRenderer.OIT_COEFFICIENT_COUNT));
			comp.define("OIT_COEFF_ATTACHMENT_COUNT", Integer.toString(LevelRenderer.OIT_TRANSMITTANCE_TARGET_COUNT));
			String define = oit.define;
			if (!define.equals("OIT_ACCUMULATE")) {
				comp.define("OIT_ALPHA_ONLY");
			}
			DeviceInfo deviceInfo = RenderSystem.getDevice().getDeviceInfo();
			if (deviceInfo.isZZeroToOne()) {
				comp.define("RENDERPEARL_DEPTH_IS_ZERO_TO_ONE");
			}
			if (deviceInfo.hintsAndWorkarounds().isExplicitDepthRequired()) {
				comp.define("RENDERPEARL_EXPLICIT_DEPTH_INVARIANCE");
			}
			comp.define(define);
		}

		private static void vanillaTransmittanceSampler(GlProgram program) {
			program.setSamplerBinding("_flw_depthRange", Samplers.DEPTH_RANGE);
		}

		private static void vanillaAccumulateSampler(GlProgram program) {
			program.setSamplerBinding("_flw_depthRange", Samplers.DEPTH_RANGE);
			program.setSamplerBinding("_flw_coeffs0", Samplers.COEFF0);
			int oitCoefficientCount = LevelRenderer.OIT_COEFFICIENT_COUNT;
			if (oitCoefficientCount > 4) {
				program.setSamplerBinding("_flw_coeffs1", Samplers.COEFF1);
			}
			if (oitCoefficientCount > 8) {
				program.setSamplerBinding("_flw_coeffs2", Samplers.COEFF2);
				program.setSamplerBinding("_flw_coeffs3", Samplers.COEFF3);
			}
		}

		private static void flwDefine(Compilation comp, OitMode oit) {
			comp.define("_FLW_OIT");
			comp.define(oit.define);
		}

		private static void flwSampler(GlProgram program) {
			program.setSamplerBinding("_flw_depthRange", Samplers.DEPTH_RANGE);
			program.setSamplerBinding("_flw_coefficients", Samplers.COEFFICIENTS);
			program.setSamplerBinding("_flw_blueNoise", Samplers.NOISE);
		}
	}
}
