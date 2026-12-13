package com.simibubi.create.content.kinetics.crank;

import static com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer.getProgress;
import static com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer.getTintColor;
import static com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual.rotationOffset;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.SingleKineticRenderState;
import com.simibubi.create.content.kinetics.crank.ValveHandleBlock;
import com.simibubi.create.content.kinetics.crank.ValveHandleBlockEntity;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

public class ValveHandleRenderer implements BlockEntityRenderer<ValveHandleBlockEntity, SingleKineticRenderState> {
	public ValveHandleRenderer(Context context) {
	}

	@Override
	public SingleKineticRenderState createRenderState() {
		return new SingleKineticRenderState();
	}

	@Override
	public void extractRenderState(
		ValveHandleBlockEntity be,
		SingleKineticRenderState state,
		float tickProgress,
		Vec3 cameraPos,
		@Nullable CrumblingOverlay crumblingOverlay
	) {
		Level level = SmartBlockEntityRenderer.extractBase(be, state, crumblingOverlay);
		Direction facing = state.blockState.getValue(BlockStateProperties.FACING);
		Axis axis = facing.getAxis();
		state.axis = axis;
		if (be.inUse == 0 && be.source != null) {
			float speed = be.getSpeed();
			if (speed != 0) {
				state.angle = (getProgress(speed, level) + rotationOffset(
					state.blockState,
					axis,
					state.blockPos
				)) % 360;
			} else {
				state.angle = getValveHandleIndependentAngle(be, facing, tickProgress);
			}
		} else {
			state.angle = getValveHandleIndependentAngle(be, facing, tickProgress);
		}
		PartialModel model;
		if (state.blockState.getBlock() instanceof ValveHandleBlock vhb && vhb.color != null) {
			model = AllPartialModels.DYED_VALVE_HANDLES.get(vhb.color);
		} else {
			model = AllPartialModels.VALVE_HANDLE;
		}
		state.model = CachedBuffers.partialFacingVertical(model, state.blockState, facing).cardinalLighting(level)
			.light(state.lightCoords).color(getTintColor(be)).extractRenderState();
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

	public static float getValveHandleIndependentAngle(
		ValveHandleBlockEntity be,
		Direction facing,
		float partialTicks
	) {
		return (be.inUse > 0 && be.totalUseTicks > 0 ?
			Mth.lerp(
				Math.min(be.totalUseTicks, be.totalUseTicks - be.inUse + partialTicks) / be.totalUseTicks,
				be.startAngle,
				be.targetAngle
			) : be.targetAngle) * (be.backwards ? -1 : 1) * facing.getAxisDirection().getStep();
	}
}
