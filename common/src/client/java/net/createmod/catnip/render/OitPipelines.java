package net.createmod.catnip.render;

import java.util.function.Consumer;
import java.util.function.Function;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.pipeline.RenderPipeline;

import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.RenderPipelines;

/**
 * One pipeline per OIT stage, all built from the same base. Vanilla dropped its own OitPipelineSet in 26.4,
 * so this does the same job for our custom pipelines.
 */
public record OitPipelines(RenderPipeline depthBounds, RenderPipeline transmittance, RenderPipeline accumulate) {
	public RenderPipeline get(OitStage stage) {
		return switch (stage) {
			case DEPTH_BOUNDS -> depthBounds;
			case TRANSMITTANCE -> transmittance;
			case ACCUMULATE -> accumulate;
		};
	}

	/**
	 * Pipeline provider for a render setup: the given pipeline outside OIT, these ones inside it.
	 */
	public Function<@Nullable OitStage, @Nullable RenderPipeline> withNonOit(RenderPipeline nonOit) {
		return stage -> stage == null ? nonOit : get(stage);
	}

	public static Builder builder(String locationSuffix, RenderPipeline.Builder base) {
		return new Builder(base.buildSnippet(), locationSuffix);
	}

	public static class Builder {
		private final RenderPipeline.Snippet base;
		private final String locationSuffix;
		private Consumer<RenderPipeline.Builder> accumulateModifier = builder -> {
		};

		private Builder(RenderPipeline.Snippet base, String locationSuffix) {
			this.base = base;
			this.locationSuffix = locationSuffix;
		}

		public Builder withAccumulateModifier(Consumer<RenderPipeline.Builder> modifier) {
			accumulateModifier = accumulateModifier.andThen(modifier);
			return this;
		}

		public OitPipelines build() {
			RenderPipeline depthBounds = RenderPipeline.builder(base, RenderPipelines.OIT_DEPTH_BOUNDS_SNIPPET)
				.withLocation("pipeline/oit_depth_bounds_" + locationSuffix)
				.build();
			RenderPipeline transmittance = RenderPipeline.builder(base, RenderPipelines.OIT_TRANSMITTANCE_SNIPPET)
				.withLocation("pipeline/oit_transmittance_" + locationSuffix)
				.build();
			RenderPipeline.Builder accumulate = RenderPipeline.builder(base, RenderPipelines.OIT_ACCUMULATE_SNIPPET)
				.withLocation("pipeline/oit_accumulate_" + locationSuffix);
			accumulateModifier.accept(accumulate);
			return new OitPipelines(depthBounds, transmittance, accumulate.build());
		}
	}
}
