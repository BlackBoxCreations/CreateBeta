package com.simibubi.create.content.kinetics.motor;

import static com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer.getDegreesWithoutBeOffset;
import static com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer.getTintColor;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.SingleKineticRenderState;
import com.simibubi.create.content.kinetics.motor.CreativeMotorBlockEntity;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;

import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

public class CreativeMotorRenderer implements BlockEntityRenderer<CreativeMotorBlockEntity, SingleKineticRenderState> {
	public CreativeMotorRenderer(Context context) {
	}

	@Override
	public SingleKineticRenderState createRenderState() {
		return new SingleKineticRenderState();
	}

	@Override
	public void extractRenderState(
		CreativeMotorBlockEntity be,
		SingleKineticRenderState state,
		float partialTicks,
		Vec3 cameraPosition,
		@Nullable CrumblingOverlay breakProgress
	) {
		Level level = SmartBlockEntityRenderer.extractBase(be, state, breakProgress);
		Direction facing = state.blockState.getValue(BlockStateProperties.FACING);
		state.model = CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, state.blockState, facing)
			.cardinalLighting(level).light(state.lightCoords).color(getTintColor(be)).extractRenderState();
		Axis axis = facing.getAxis();
		state.axis = axis;
		state.angle = getDegreesWithoutBeOffset(axis, be, state, level);
	}

	@Override
	public void submit(
		SingleKineticRenderState state,
		PoseStack matrices,
		SubmitNodeCollector queue,
		CameraRenderState camera
	) {
		state.submit(matrices, queue);
	}
}
