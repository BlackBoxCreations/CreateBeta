package com.simibubi.create.foundation.gui.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.Radians;

import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;

public class CrafterRenderer extends GuiBlockRenderer<CrafterRenderState> {
	@Override
	protected void renderToTexture(CrafterRenderState state, PoseStack matrices, SubmitNodeCollector queue) {
		Pose pose = matrices.last();
		pose.scale(1, 1, -1);
		pose.rotate(Axis.XP, Radians.DEG_344P5);
		pose.rotate(Axis.YP, Radians.DEG_337P5);
		pose.translate(-0.5f, -0.16f, -0.5f);
		pose.scale(1, -1, 1);
		matrices.pushPose();
		pose = matrices.last();
		pose.translate(0.5f, 0.5f, 0.5f);
		pose.rotate(Axis.ZP, Mth.DEG_TO_RAD * getCurrentAngle());
		pose.rotate(Axis.XP, Radians.DEG_90);
		pose.translate(-0.5f, -0.5f, -0.5f);
		CachedBuffers.partial(AllPartialModels.SHAFTLESS_COGWHEEL, Blocks.AIR.defaultBlockState())
			.submit(matrices, queue);
		matrices.popPose();

		matrices.pushPose();
		pose.rotateYCentered(Radians.DEG_180);
		CachedBuffers.block(AllBlocks.MECHANICAL_CRAFTER.getDefaultState()).submit(matrices, queue);
		matrices.popPose();
	}

	public static float getCurrentAngle() {
		return AnimationTickHolder.getRenderTime() * 4.0f % 360;
	}

	@Override
	protected String getTextureLabel() {
		return "Crafter";
	}

	@Override
	public Class<CrafterRenderState> getRenderStateClass() {
		return CrafterRenderState.class;
	}
}
