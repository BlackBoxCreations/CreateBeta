package com.simibubi.create.content.kinetics.steamEngine;

import static com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer.getAngleForBe;
import static com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer.getRotationAxisOf;

import org.jetbrains.annotations.UnknownNullability;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.Radians;
import com.simibubi.create.content.kinetics.steamEngine.PoweredShaftBlockEntity;
import com.simibubi.create.content.kinetics.steamEngine.SteamEngineBlock;
import com.simibubi.create.content.kinetics.steamEngine.SteamEngineBlockEntity;
import com.simibubi.create.content.kinetics.steamEngine.SteamEngineRenderer.SteamEngineRenderState;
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
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.util.Mth;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class SteamEngineRenderer implements BlockEntityRenderer<SteamEngineBlockEntity, SteamEngineRenderState> {
	public SteamEngineRenderer(Context context) {
	}

	@Override
	public boolean shouldRender(SteamEngineBlockEntity blockEntity, Vec3 cameraPosition) {
		return BlockEntityRenderer.super.shouldRender(blockEntity, cameraPosition) && hasTargetAngle(blockEntity);
	}

	@Override
	public SteamEngineRenderState createRenderState() {
		return new SteamEngineRenderState();
	}

	@Override
	public void extractRenderState(
		SteamEngineBlockEntity be,
		SteamEngineRenderState state,
		float tickProgress,
		Vec3 cameraPos,
		@Nullable CrumblingOverlay crumblingOverlay
	) {
		PoweredShaftBlockEntity shaft = be.getShaft();
		if (shaft == null) {
			return;
		}
		Level level = SmartBlockEntityRenderer.extractBase(be, state, crumblingOverlay);
		CardinalLighting cardinalLighting = SmartBlockEntityRenderer.getCardinalLighting(level);
		Direction facing = SteamEngineBlock.getFacing(state.blockState);
		Direction.Axis facingAxis = facing.getAxis();
		Direction.Axis axis = getRotationAxisOf(shaft);
		state.roll = facingAxis.isHorizontal() && axis == Direction.Axis.Y || facingAxis.isVertical() && axis == Direction.Axis.Z;
		float angle = getAngleForBe(shaft, shaft.getBlockPos(), axis);
		if (axis.isHorizontal() && facingAxis == Direction.Axis.X ^ facing.getAxisDirection() == AxisDirection.POSITIVE) {
			angle *= -1;
		}
		if (axis == Direction.Axis.X && facing == Direction.DOWN) {
			angle *= -1;
		}
		float sinAngle = Mth.sin(angle);
		float cosAngle = Mth.cos(angle);
		float piston = 0.375f * sinAngle - Mth.sqrt(Mth.square(0.875f) - Mth.square(0.375f) * Mth.square(cosAngle));
		float distance = Mth.sqrt(Mth.square(piston - 0.375f * sinAngle)) / 0.875f;
		state.piston = CachedBuffers.partial(AllPartialModels.ENGINE_PISTON, state.blockState)
			.cardinalLighting(cardinalLighting).light(state.lightCoords).extractRenderState();
		state.linkage = CachedBuffers.partial(AllPartialModels.ENGINE_LINKAGE, state.blockState)
			.cardinalLighting(cardinalLighting).light(state.lightCoords).extractRenderState();
		state.connector = CachedBuffers.partial(AllPartialModels.ENGINE_CONNECTOR, state.blockState)
			.cardinalLighting(cardinalLighting).light(state.lightCoords).extractRenderState();
		state.yRadians = Radians.horizontal(facing);
		state.xRadians = Radians.verticalPlus90(facing);
		state.linkageRotate = (float) (Math.acos(distance) * (cosAngle >= 0 ? 1 : -1));
		state.pistonTranslate = piston + 0.75f;
		state.connectorRotate = -(angle + Radians.DEG_90);
	}

	@Override
	public void submit(
		SteamEngineRenderState state,
		PoseStack matrices,
		SubmitNodeCollector queue,
		CameraRenderState cameraState
	) {
		Pose pose = matrices.last();
		pose.translate(0.5f, 0.5f, 0.5f);
		if (state.yRadians != 0) {
			pose.rotate(Axis.YP, state.yRadians);
		}
		if (state.xRadians != 0) {
			pose.rotate(Axis.XP, state.xRadians);
		}
		if (state.roll) {
			pose.rotate(Axis.YP, Radians.DEG_270);
		}
		matrices.pushPose();
		pose = matrices.last();
		pose.translate(-0.5f, state.pistonTranslate, -0.5f);
		state.piston.submit(matrices, queue);
		pose.translate(0, 1.0f, 0);
		pose.rotateXAround(state.linkageRotate, 0, 0.25f, 0.5f);
		state.linkage.submit(matrices, queue);
		matrices.popPose();
		pose = matrices.last();
		pose.translate(-0.5f, 1.5f, -0.5f);
		pose.rotateXCentered(state.connectorRotate);
		state.connector.submit(matrices, queue);
	}

	@Override
	public int getViewDistance() {
		return 128;
	}

	public static boolean hasTargetAngle(SteamEngineBlockEntity be) {
		PoweredShaftBlockEntity shaft = be.getShaft();
		if (shaft == null) {
			return false;
		}
		Direction.Axis axis = getRotationAxisOf(shaft);
		return axis != SteamEngineBlock.getFacing(be.getBlockState()).getAxis();
	}

	@Nullable
	public static Float getTargetAngle(SteamEngineBlockEntity be) {
		BlockState blockState = be.getBlockState();
		if (!AllBlocks.STEAM_ENGINE.has(blockState)) {
			return null;
		}
		PoweredShaftBlockEntity shaft = be.getShaft();
		if (shaft == null) {
			return null;
		}
		Direction facing = SteamEngineBlock.getFacing(blockState);
		Direction.Axis facingAxis = facing.getAxis();
		Direction.Axis axis = getRotationAxisOf(shaft);
		if (axis == facingAxis) {
			return null;
		}
		float angle = getAngleForBe(shaft, shaft.getBlockPos(), axis);
		if (axis.isHorizontal() && facingAxis == Direction.Axis.X ^ facing.getAxisDirection() == AxisDirection.POSITIVE) {
			angle *= -1;
		}
		if (axis == Direction.Axis.X && facing == Direction.DOWN) {
			angle *= -1;
		}
		return angle;
	}

	public static class SteamEngineRenderState extends BlockEntityRenderState {
		public @UnknownNullability SuperByteBufferRenderState piston;
		public @UnknownNullability SuperByteBufferRenderState linkage;
		public @UnknownNullability SuperByteBufferRenderState connector;
		public float yRadians;
		public float xRadians;
		public boolean roll;
		public float linkageRotate;
		public float pistonTranslate;
		public float connectorRotate;
	}
}
