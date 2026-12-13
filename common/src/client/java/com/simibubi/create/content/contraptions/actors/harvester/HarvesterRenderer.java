package com.simibubi.create.content.contraptions.actors.harvester;

import org.jetbrains.annotations.UnknownNullability;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.contraptions.actors.harvester.HarvesterBlock;
import com.simibubi.create.content.contraptions.actors.harvester.HarvesterBlockEntity;
import com.simibubi.create.content.contraptions.actors.harvester.HarvesterRenderer.HarvesterRenderState;
import com.simibubi.create.content.kinetics.base.Radians;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;

import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBufferRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class HarvesterRenderer implements BlockEntityRenderer<HarvesterBlockEntity, HarvesterRenderState> {
	public HarvesterRenderer(Context context) {
	}

	@Override
	public HarvesterRenderState createRenderState() {
		return new HarvesterRenderState();
	}

	@Override
	public void extractRenderState(
		HarvesterBlockEntity be,
		HarvesterRenderState state,
		float tickProgress,
		Vec3 cameraPos,
		@Nullable CrumblingOverlay crumblingOverlay
	) {
		Level level = SmartBlockEntityRenderer.extractBase(be, state, crumblingOverlay);
		state.model = CachedBuffers.partial(AllPartialModels.HARVESTER_BLADE, state.blockState).cardinalLighting(level)
			.light(state.lightCoords).extractRenderState();
		float animatedSpeed = be.getAnimatedSpeed();
		if (animatedSpeed != 0) {
			state.xRadians = Mth.DEG_TO_RAD * -(AnimationTickHolder.getRenderTime(level) / 20 * animatedSpeed % 360);
		}
		state.yRadians = Radians.horizontal(state.blockState.getValue(HarvesterBlock.FACING));
	}

	@Override
	public void submit(
		HarvesterRenderState state,
		PoseStack matrices,
		SubmitNodeCollector queue,
		CameraRenderState cameraState
	) {
		Pose pose = matrices.last();
		if (state.yRadians != 0) {
			pose.rotateYCentered(state.yRadians);
		}
		if (state.xRadians != 0) {
			pose.rotateXAround(state.xRadians, 0, 0.375f, 0.5625f);
		}
		state.model.submit(matrices, queue);
	}

	public static class HarvesterRenderState extends BlockEntityRenderState {
		public @UnknownNullability SuperByteBufferRenderState model;
		public float xRadians;
		public float yRadians;
	}
}
