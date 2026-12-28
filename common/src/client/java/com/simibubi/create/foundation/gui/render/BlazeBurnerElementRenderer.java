package com.simibubi.create.foundation.gui.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.Radians;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.burner.BlazeBurnerRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.LightCoordsUtil;

public class BlazeBurnerElementRenderer extends GuiBlockRenderer<BlazeBurnerRenderState> {
	@Override
	protected void renderToTexture(BlazeBurnerRenderState state, PoseStack matrices, SubmitNodeCollector queue) {
		Pose pose = matrices.last();
		pose.scale(1, 1, -1);
		pose.rotate(Axis.XP, Radians.DEG_337P5);
		pose.rotate(Axis.YP, Radians.DEG_315);
		pose.scale(1, -1, 1);
		boolean canDrawFlame = state.heatLevel().isAtLeast(HeatLevel.FADING);
		PartialModel drawHat = AllPartialModels.LOGISTICS_HAT;

		matrices.pushPose();
		matrices.rotateYCentered(Radians.DEG_90);
		CachedBuffers.partial(AllPartialModels.BLAZE_CAGE, state.block()).light(LightCoordsUtil.FULL_BRIGHT)
			.submit(matrices, queue);
		matrices.popPose();
		BlazeBurnerRenderer.getBlazeBurnerRenderData(
			null,
			state.block(),
			state.heatLevel(),
			state.animation(),
			Radians.DEG_270,
			canDrawFlame,
			state.drawGoggles(),
			drawHat,
			state.hash()
		).submit(matrices, queue);
	}

	@Override
	protected float getTranslateY(int height, int windowScaleFactor) {
		return height / 1.6f;
	}

	@Override
	protected String getTextureLabel() {
		return "Blaze Burner";
	}

	@Override
	public Class<BlazeBurnerRenderState> getRenderStateClass() {
		return BlazeBurnerRenderState.class;
	}
}
