package com.simibubi.create.foundation.render;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.simibubi.create.Create;

import net.createmod.catnip.render.OitPipelines;
import net.createmod.catnip.render.PonderRenderPipelines;
import net.createmod.ponder.Ponder;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.resources.Identifier;

public class AllRenderPipelines {
	public static final Identifier GLOWING_ID = Identifier.fromNamespaceAndPath(Create.ID, "core/glowing_shader");
	public static final RenderPipeline.Snippet GLOWING_SNIPPET = RenderPipeline.builder(PonderRenderPipelines.MATRICES_FOG_SNIPPET)
		.withVertexShader(GLOWING_ID).withFragmentShader(GLOWING_ID)
		.withBindGroupLayout(BindGroupLayouts.SAMPLER0_SAMPLER2).withVertexBinding(0, DefaultVertexFormat.BLOCK)
		.withPrimitiveTopology(PrimitiveTopology.QUADS).withDepthStencilState(DepthStencilState.DEFAULT).buildSnippet();
	public static final RenderPipeline.Snippet ADDITIVE_SNIPPET = RenderPipeline.builder(PonderRenderPipelines.MATRICES_FOG_SNIPPET)
		.withVertexShader("core/entity").withFragmentShader("core/entity").withShaderDefine("ALPHA_CUTOUT", 0.1F)
		.withShaderDefine("EMISSIVE").withShaderDefine("NO_OVERLAY").withShaderDefine("NO_CARDINAL_LIGHTING")
		.withBindGroupLayout(BindGroupLayouts.SAMPLER0).withCull(false).withVertexBinding(0, DefaultVertexFormat.ENTITY)
		.withPrimitiveTopology(PrimitiveTopology.QUADS).buildSnippet();
	public static final RenderPipeline ADDITIVE = RenderPipeline.builder(ADDITIVE_SNIPPET)
		.withLocation(Identifier.fromNamespaceAndPath(Create.ID, "pipeline/additive"))
		.withColorTargetState(new ColorTargetState(BlendFunction.ADDITIVE))
		.withDepthStencilState(DepthStencilState.DEFAULT).build();
	public static final OitPipelines OIT_ADDITIVE = OitPipelines.builder(
		Ponder.MOD_ID + "/oit_additive",
		RenderPipeline.builder(ADDITIVE_SNIPPET).withShaderDefine("OIT_ADDITIVE")
	).build();
	public static final RenderPipeline GLOWING = RenderPipeline.builder(GLOWING_SNIPPET)
		.withLocation(Identifier.fromNamespaceAndPath(Create.ID, "pipeline/glowing"))
		.withColorTargetState(ColorTargetState.DEFAULT).build();
	public static final RenderPipeline GLOWING_TRANSLUCENT = RenderPipeline.builder(GLOWING_SNIPPET)
		.withLocation(Identifier.fromNamespaceAndPath(Create.ID, "pipeline/glowing_translucent"))
		.withShaderDefine("ALPHA_CUTOUT", 0.1F).withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
		.build();
	public static final OitPipelines OIT_GLOWING = OitPipelines.builder(
		Create.ID + "/oit_glowing",
		RenderPipeline.builder().withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
			.withBindGroupLayout(BindGroupLayouts.FOG).withBindGroupLayout(BindGroupLayouts.SAMPLER0)
			.withVertexShader(GLOWING_ID).withFragmentShader(GLOWING_ID).withVertexBinding(0, DefaultVertexFormat.BLOCK)
			.withPrimitiveTopology(PrimitiveTopology.QUADS)
			.withDepthStencilState(PonderRenderPipelines.DEFAULT_TEST_NOT_WRITE).withShaderDefine("ALPHA_CUTOUT", 0.1F)
	).withAccumulateModifier(accumulate -> accumulate.withBindGroupLayout(BindGroupLayouts.SAMPLER2)).build();
	public static final RenderPipeline CUBE = RenderPipeline.builder(PonderRenderPipelines.MATRICES_FOG_SNIPPET)
		.withVertexShader("core/particle").withFragmentShader("core/particle")
		.withBindGroupLayout(BindGroupLayouts.SAMPLER0).withBindGroupLayout(BindGroupLayouts.SAMPLER2)
		.withVertexBinding(0, DefaultVertexFormat.PARTICLE).withPrimitiveTopology(PrimitiveTopology.QUADS)
		.withLocation(Identifier.fromNamespaceAndPath(Create.ID, "pipeline/cube"))
		.withColorTargetState(new ColorTargetState(new BlendFunction(
			BlendFactor.SRC_ALPHA,
			BlendFactor.ONE_MINUS_SRC_ALPHA,
			BlendFactor.SRC_ALPHA,
			BlendFactor.ONE_MINUS_SRC_ALPHA
		))).withDepthStencilState(PonderRenderPipelines.DEFAULT_TEST_NOT_WRITE).build();
}
