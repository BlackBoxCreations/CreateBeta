package com.simibubi.create.content.redstone.deskBell;

import org.jetbrains.annotations.UnknownNullability;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.Radians;
import com.simibubi.create.content.redstone.deskBell.DeskBellBlock;
import com.simibubi.create.content.redstone.deskBell.DeskBellBlockEntity;
import com.simibubi.create.content.redstone.deskBell.DeskBellRenderer.DeskBellRenderState;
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
import net.minecraft.util.Mth;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class DeskBellRenderer implements BlockEntityRenderer<DeskBellBlockEntity, DeskBellRenderState> {
	public DeskBellRenderer(Context context) {
	}

	@Override
	public DeskBellRenderState createRenderState() {
		return new DeskBellRenderState();
	}

	@Override
	public void extractRenderState(
		DeskBellBlockEntity be,
		DeskBellRenderState state,
		float tickProgress,
		Vec3 cameraPos,
		@Nullable CrumblingOverlay crumblingOverlay
	) {
		float p = be.animation.getValue(tickProgress);
		BlockState blockState = be.getBlockState();
		Level level = SmartBlockEntityRenderer.extractBase(be, state, crumblingOverlay);
		CardinalLighting cardinalLighting = SmartBlockEntityRenderer.getCardinalLighting(level);
		float f = (float) (1 - 4 * Math.pow(Math.max(p - 0.5, 0) - 0.5, 2));
		float f2 = (float) Math.pow(p, 1.25f);
		Direction facing = blockState.getValue(DeskBellBlock.FACING);
		state.yRadians = Radians.horizontal(facing);
		state.xRadians = Radians.verticalPlus90(facing);
		state.plunger = CachedBuffers.partial(AllPartialModels.DESK_BELL_PLUNGER, blockState)
			.cardinalLighting(cardinalLighting).light(state.lightCoords).extractRenderState();
		state.plungerOffset = f * -0.046875f;
		state.bell = CachedBuffers.partial(AllPartialModels.DESK_BELL_BELL, blockState)
			.cardinalLighting(cardinalLighting).light(state.lightCoords).extractRenderState();
		state.bellOffset = -1 / 16;
		float offset = p * Mth.PI * 4 + be.animationOffset;
		state.bellXRadians = Mth.DEG_TO_RAD * (f2 * 8 * Mth.sin(offset));
		state.bellZRadians = Mth.DEG_TO_RAD * (f2 * 8 * Mth.cos(offset));
	}

	@Override
	public void submit(
		DeskBellRenderState state,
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
		matrices.pushPose();
		matrices.translate(-0.5f, state.plungerOffset - 0.5f, -0.5f);
		state.plunger.submit(matrices, queue);
		matrices.popPose();
		pose.translate(0, state.bellOffset, 0);
		pose.rotate(Axis.XP, state.bellXRadians);
		pose.rotate(Axis.ZP, state.bellZRadians);
		pose.translate(-0.5f, -state.bellOffset - 0.5f, -0.5f);
		state.bell.submit(matrices, queue);
	}

	public static class DeskBellRenderState extends BlockEntityRenderState {
		public @UnknownNullability SuperByteBufferRenderState plunger;
		public @UnknownNullability SuperByteBufferRenderState bell;
		public float yRadians;
		public float xRadians;
		public float bellXRadians;
		public float bellZRadians;
		public float plungerOffset;
		public int bellOffset;
	}
}
