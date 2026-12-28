package com.simibubi.create.content.contraptions.bearing;

import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.api.behaviour.movement.MovementRenderBehaviour;
import com.simibubi.create.api.behaviour.movement.MovementRenderState;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.ControlledContraptionEntity;
import com.simibubi.create.content.contraptions.OrientedContraptionEntity;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.ActorVisual;
import com.simibubi.create.content.kinetics.base.Radians;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.createmod.catnip.render.SuperByteBufferRenderState;
import net.minecraft.client.gui.Font;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

public class StabilizedBearingMovementRenderBehaviour implements MovementRenderBehaviour {
	@Nullable
	@Override
	public ActorVisual createVisual(
		VisualizationContext visualizationContext,
		VirtualRenderWorld simulationWorld,
		MovementContext movementContext
	) {
		return new StabilizedBearingVisual(visualizationContext, simulationWorld, movementContext);
	}

	@Override
	@Nullable
	public MovementRenderState getRenderState(
		Vec3 camera,
		Font textRenderer,
		MovementContext context,
		VirtualRenderWorld renderWorld,
		PoseStack.Pose transform,
		Matrix4f worldMatrix4f
	) {
		if (VisualizationManager.supportsVisualization(context.world)) {
			return null;
		}
		Direction facing = context.state.getValue(BlockStateProperties.FACING);
		float angle = getCounterRotationAngle(context, facing, AnimationTickHolder.getPartialTicks());
		BlockPos pos = context.localPos;
		int light = LightCoordsUtil.getLightCoords(renderWorld, pos);
		Axis axis = facing.getAxis();
		SuperByteBuffer top = CachedBuffers.partial(AllPartialModels.BEARING_TOP, context.state).transform(transform)
			.translate(pos).center().rotateDegrees(angle, axis);
		if (axis.isHorizontal()) {
			top.rotateY(Radians.horizontalPlus180(facing));
		}
		SuperByteBufferRenderState renderState = top.rotateX(Radians.negatedVerticalPlus90(facing)).uncenter()
			.light(light).useLevelLight(context.world, worldMatrix4f).extractRenderState();
		return renderState::submit;
	}

	static float getCounterRotationAngle(MovementContext context, Direction facing, float renderPartialTicks) {
		if (!context.contraption.canBeStabilized(facing, context.localPos)) {
			return 0;
		}

		float offset = 0;
		Axis axis = facing.getAxis();
		AbstractContraptionEntity entity = context.contraption.entity;

		if (entity instanceof ControlledContraptionEntity controlledCE) {
			if (context.contraption.canBeStabilized(facing, context.localPos)) {
				offset = -controlledCE.getAngle(renderPartialTicks);
			}

		} else if (entity instanceof OrientedContraptionEntity orientedCE) {
			if (axis.isVertical()) {
				offset = -orientedCE.getViewYRot(renderPartialTicks);
			} else {
				if (orientedCE.isInitialOrientationPresent() && orientedCE.getInitialOrientation().getAxis() == axis) {
					offset = -orientedCE.getViewXRot(renderPartialTicks);
				}
			}
		}
		return offset;
	}
}
