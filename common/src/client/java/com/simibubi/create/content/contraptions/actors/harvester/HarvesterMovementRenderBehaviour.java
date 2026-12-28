package com.simibubi.create.content.contraptions.actors.harvester;

import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.api.behaviour.movement.MovementRenderBehaviour;
import com.simibubi.create.api.behaviour.movement.MovementRenderState;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.ActorVisual;
import com.simibubi.create.content.kinetics.base.Radians;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.math.VecHelper;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBufferRenderState;
import net.minecraft.client.gui.Font;
import net.minecraft.core.Direction;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

public class HarvesterMovementRenderBehaviour implements MovementRenderBehaviour {
	@Nullable
	@Override
	public ActorVisual createVisual(
		VisualizationContext visualizationContext,
		VirtualRenderWorld simulationWorld,
		MovementContext movementContext
	) {
		return new HarvesterActorVisual(visualizationContext, simulationWorld, movementContext);
	}

	@Override
	@Nullable
	public MovementRenderState getRenderState(
		Vec3 camera,
		Font textRenderer,
		MovementContext context,
		VirtualRenderWorld renderWorld,
		Pose transform,
		Matrix4f worldMatrix4f
	) {
		if (VisualizationManager.supportsVisualization(context.world)) {
			return null;
		}
		BlockState blockState = context.state;
		Direction facing = blockState.getValue(BlockStateProperties.HORIZONTAL_FACING);
		int light = LightCoordsUtil.getLightCoords(renderWorld, context.localPos);
		float time = AnimationTickHolder.getRenderTime(context.world) / 20;
		float speed = !VecHelper.isVecPointingTowards(context.relativeMotion, facing.getOpposite()) ?
			context.getAnimationSpeed() : 0;
		if (context.contraption.stalled) {
			speed = 0;
		}
		float yRadians = Radians.horizontal(facing);
		float xRadians = Mth.DEG_TO_RAD * -(time * speed % 360);
		SuperByteBufferRenderState renderState = CachedBuffers.partial(AllPartialModels.HARVESTER_BLADE, blockState)
			.transform(transform).translate(context.localPos).rotateYCentered(yRadians)
			.rotateXAround(xRadians, 0, 0.375f, 0.5625f).light(light).useLevelLight(context.world, worldMatrix4f)
			.extractRenderState();
		return renderState::submit;
	}
}
