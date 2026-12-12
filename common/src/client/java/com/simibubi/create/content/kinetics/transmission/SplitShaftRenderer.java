package com.simibubi.create.content.kinetics.transmission;

import static com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer.*;
import static com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual.rotationOffset;

import org.jetbrains.annotations.UnknownNullability;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.transmission.SplitShaftBlockEntity;
import com.simibubi.create.content.kinetics.transmission.SplitShaftRenderer.SplitShaftRenderState;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;

import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBufferRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class SplitShaftRenderer implements BlockEntityRenderer<SplitShaftBlockEntity, SplitShaftRenderState> {
	public SplitShaftRenderer(Context context) {
	}

	@Override
	public SplitShaftRenderState createRenderState() {
		return new SplitShaftRenderState();
	}

	@Override
	public void extractRenderState(
		SplitShaftBlockEntity be,
		SplitShaftRenderState state,
		float tickProgress,
		Vec3 cameraPos,
		@Nullable CrumblingOverlay crumblingOverlay
	) {
		Level level = SmartBlockEntityRenderer.extractBase(be, state, crumblingOverlay);
		CardinalLighting cardinalLighting = SmartBlockEntityRenderer.getCardinalLighting(level);
		int color = getTintColor(be);
		Axis axis = getRotationAxisOf(state.blockState);
		Direction direction1 = axis.getPositive();
		float offset = rotationOffset(state.blockState, axis, state.blockPos);
		float progress = getProgress(be, level);
		state.axis = axis;
		state.topAngle = (progress * be.getRotationSpeedModifier(direction1) + offset) % 360;
		state.top = CachedBuffers.partialFacing(AllPartialModels.ENCASED_SHAFT_HALF, state.blockState, direction1)
			.cardinalLighting(cardinalLighting).light(state.lightCoords).color(color).extractRenderState();
		Direction direction2 = axis.getNegative();
		state.bottomAngle = (progress * be.getRotationSpeedModifier(direction2) + offset) % 360;
		state.bottom = CachedBuffers.partialFacing(AllPartialModels.ENCASED_SHAFT_HALF, state.blockState, direction2)
			.cardinalLighting(cardinalLighting).light(state.lightCoords).color(color).extractRenderState();
	}

	@Override
	public void submit(
		SplitShaftRenderState state,
		PoseStack matrices,
		SubmitNodeCollector queue,
		CameraRenderState cameraState
	) {
		if (state.topAngle != 0) {
			matrices.pushPose();
			matrices.rotateCentered(state.axis, Mth.DEG_TO_RAD * state.topAngle);
			state.top.submit(matrices, queue);
			matrices.popPose();
		} else {
			state.top.submit(matrices, queue);
		}
		if (state.bottomAngle != 0) {
			matrices.rotateCentered(state.axis, Mth.DEG_TO_RAD * state.bottomAngle);
		}
		state.bottom.submit(matrices, queue);
	}

	public static class SplitShaftRenderState extends BlockEntityRenderState {
		public @UnknownNullability SuperByteBufferRenderState top;
		public @UnknownNullability SuperByteBufferRenderState bottom;
		public @UnknownNullability Axis axis;
		public float topAngle;
		public float bottomAngle;
	}
}
