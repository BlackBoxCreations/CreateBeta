package com.simibubi.create.foundation.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.simibubi.create.foundation.render.AllRenderPipelines;

import it.unimi.dsi.fastutil.Function;
import net.createmod.catnip.render.PonderRenderPipelines;
import net.irisshaders.iris.pipeline.IrisPipelines;
import net.irisshaders.iris.pipeline.IrisRenderingPipeline;
import net.irisshaders.iris.pipeline.programs.ShaderKey;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.RenderPipelines.BlockParameters;
import net.minecraft.client.renderer.pipeline.RenderPipelines.EntityParameters;
import net.minecraft.client.renderer.pipeline.RenderPipelines.ParticleParameters;
import net.minecraft.client.renderer.pipeline.variant.BlockRenderPipelineVariant;
import net.minecraft.client.renderer.pipeline.variant.EntityRenderPipelineVariant;
import net.minecraft.client.renderer.pipeline.variant.ParticleRenderPipelineVariant;

@Mixin(IrisPipelines.class)
public abstract class IrisPipelinesMixin {
	@Shadow(remap = false)
	private static void assignToShadow(RenderPipeline pipeline, Function<IrisRenderingPipeline, ShaderKey> o) {
	}

	@Inject(method = "<clinit>", at = @At("TAIL"))
	private static void add(CallbackInfo ci) {
		RenderPipeline entityCutoutCull = create$entity(EntityRenderPipelineVariant.CUTOUT_CULL);
		RenderPipeline entityTranslucentCull = create$entity(EntityRenderPipelineVariant.TRANSLUCENT_CULL);
		RenderPipeline entityTranslucent = create$entity(EntityRenderPipelineVariant.TRANSLUCENT);
		RenderPipeline solidBlock = create$block(BlockRenderPipelineVariant.SOLID);
		RenderPipeline cutoutBlock = create$block(BlockRenderPipelineVariant.CUTOUT);
		RenderPipeline translucentBlock = create$block(BlockRenderPipelineVariant.TRANSLUCENT);
		RenderPipeline translucentParticle = RenderPipelines.particle(
			new ParticleParameters(ParticleRenderPipelineVariant.TRANSLUCENT, null)
		);

		IrisPipelines.copyPipeline(entityCutoutCull, PonderRenderPipelines.ENTITY_BLOCK_SOLID);
		IrisPipelines.copyPipeline(entityCutoutCull, PonderRenderPipelines.ENTITY_BLOCK_CUTOUT);
		IrisPipelines.copyPipeline(entityTranslucentCull, PonderRenderPipelines.ENTITY_BLOCK_TRANSLUCENT);
		IrisPipelines.copyPipeline(solidBlock, PonderRenderPipelines.ENTITY_BLOCK_LIGHT_SOLID);
		IrisPipelines.copyPipeline(cutoutBlock, PonderRenderPipelines.ENTITY_BLOCK_LIGHT_CUTOUT);
		IrisPipelines.copyPipeline(translucentBlock, PonderRenderPipelines.ENTITY_BLOCK_LIGHT_TRANSLUCENT);
		IrisPipelines.copyPipeline(entityCutoutCull, PonderRenderPipelines.NETHER_ENTITY_BLOCK_SOLID);
		IrisPipelines.copyPipeline(entityCutoutCull, PonderRenderPipelines.NETHER_ENTITY_BLOCK_CUTOUT);
		IrisPipelines.copyPipeline(entityTranslucentCull, PonderRenderPipelines.NETHER_ENTITY_BLOCK_TRANSLUCENT);
		IrisPipelines.copyPipeline(solidBlock, PonderRenderPipelines.NETHER_ENTITY_BLOCK_LIGHT_SOLID);
		IrisPipelines.copyPipeline(cutoutBlock, PonderRenderPipelines.NETHER_ENTITY_BLOCK_LIGHT_CUTOUT);
		IrisPipelines.copyPipeline(translucentBlock, PonderRenderPipelines.NETHER_ENTITY_BLOCK_LIGHT_TRANSLUCENT);
		IrisPipelines.copyPipeline(entityTranslucentCull, PonderRenderPipelines.ENTITY_TRANSLUCENT_CULL);
		IrisPipelines.copyPipeline(entityTranslucent, PonderRenderPipelines.ENTITY_TRANSLUCENT);
		IrisPipelines.copyPipeline(translucentParticle, AllRenderPipelines.CUBE);
		IrisPipelines.assignPipeline(AllRenderPipelines.GLOWING, ShaderKey.BLOCK_ENTITY_BRIGHT);
		IrisPipelines.assignPipeline(AllRenderPipelines.GLOWING_TRANSLUCENT, ShaderKey.BE_TRANSLUCENT);
		IrisPipelines.assignPipeline(AllRenderPipelines.ADDITIVE, ShaderKey.BE_TRANSLUCENT);
		assignToShadow(AllRenderPipelines.ADDITIVE, p -> ShaderKey.SHADOW_TRANSLUCENT);
		assignToShadow(AllRenderPipelines.GLOWING, p -> ShaderKey.SHADOW_LIGHTNING);
		assignToShadow(AllRenderPipelines.GLOWING_TRANSLUCENT, p -> ShaderKey.SHADOW_LIGHTNING);
	}

	@Unique
	private static RenderPipeline create$entity(EntityRenderPipelineVariant variant) {
		return RenderPipelines.entity(new EntityParameters(variant, null));
	}

	@Unique
	private static RenderPipeline create$block(BlockRenderPipelineVariant variant) {
		return RenderPipelines.block(new BlockParameters(variant, null));
	}
}
