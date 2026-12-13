package com.simibubi.create.foundation.gui.render;

import java.util.ArrayDeque;
import java.util.Deque;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.base.Radians;

import net.createmod.catnip.gui.render.GpuTexture;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.FluidRenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.FluidStateModelSet;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.gui.GuiPipeline;

public class DrainRenderer extends GuiBlockRenderer<DrainRenderState> {
	public static int MAX = 6;
	private static int allocate = MAX;
	private static final Deque<GpuTexture> TEXTURES = new ArrayDeque<>(MAX);
	private final PoseStack matrices = new PoseStack();
	/** The GUI scale the shared textures were drawn at; static like them, since NeoForge pools renderer instances. */
	private static int textureScale;

	@Override
	public void prepare(
		DrainRenderState element,
		GuiRenderState state,
		FeatureRenderDispatcher featureRenderDispatcher,
		int windowScaleFactor
	) {
		if (textureScale != windowScaleFactor) {
			textureScale = windowScaleFactor;
			TEXTURES.forEach(GpuTexture::close);
			TEXTURES.clear();
			allocate = MAX;
		}
		int width = 26 * windowScaleFactor;
		int height = 23 * windowScaleFactor;
		GpuTexture texture;
		if (allocate > 0) {
			allocate--;
			texture = GpuTexture.create(width, height);
		} else {
			texture = TEXTURES.poll();
			assert texture != null;
		}
		texture.prepare(projection, projectionMatrixBuffer);
		matrices.pushPose();
		Pose pose = matrices.last();
		pose.translate(width / 2.0F, height, 0.0F);
		float scale = 20 * windowScaleFactor;
		pose.scale(scale, scale, scale);

		pose.rotate(Axis.XP, Radians.DEG_344P5);
		pose.rotate(Axis.YP, Radians.DEG_22P5);
		pose.scale(1, -1, 1);
		pose.translate(-0.5f, 0.2f, -0.5f);

		CachedBuffers.block(AllBlocks.ITEM_DRAIN.getDefaultState()).submit(matrices, submitNodeStorage);

		float from = 2 / 16.0f;
		float to = 1.0f - from;
		FluidStateModelSet fluidStateModelSet = Minecraft.getInstance().getModelManager().getFluidStateModelSet();
		FluidRenderHelper.extractFluidRenderState(
			null,
			null,
			fluidStateModelSet,
			element.fluid(),
			element.components(),
			from,
			from,
			from,
			to,
			3 / 4.0f,
			to,
			0,
			false,
			true
		).submit(matrices, submitNodeStorage);

		matrices.popPose();
		renderAllFeatures(texture, featureRenderDispatcher);
		state.addBlitToCurrentLayer(new BlitRenderState(
			GuiPipeline.TEXTURED_PREMULTIPLIED_ALPHA,
			TextureSetup.singleTexture(
				texture.textureView(),
				RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST)
			),
			element.pose(),
			element.x0(),
			element.y0(),
			element.x1(),
			element.y1(),
			0.0F,
			1.0F,
			1.0F,
			0.0F,
			-1,
			null,
			null
		));
		TEXTURES.add(texture);
	}

	@Override
	protected void renderToTexture(
		DrainRenderState state,
		PoseStack matrices,
		SubmitNodeCollector submitNodeCollector
	) {
	}

	@Override
	protected String getTextureLabel() {
		return "Drain";
	}

	@Override
	public Class<DrainRenderState> getRenderStateClass() {
		return DrainRenderState.class;
	}
}
