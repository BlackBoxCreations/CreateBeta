package com.simibubi.create.content.kinetics.drill;

import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.api.behaviour.movement.MovementRenderBehaviour;
import com.simibubi.create.api.behaviour.movement.MovementRenderState;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.ActorVisual;
import com.simibubi.create.content.kinetics.base.Radians;
import com.simibubi.create.content.kinetics.drill.DrillBlock;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.math.VecHelper;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBufferRenderState;
import net.minecraft.client.gui.Font;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class DrillMovementRenderBehaviour implements MovementRenderBehaviour {
	@Nullable
	@Override
	public ActorVisual createVisual(
		VisualizationContext visualizationContext,
		VirtualRenderWorld simulationWorld,
		MovementContext movementContext
	) {
		return new DrillActorVisual(visualizationContext, simulationWorld, movementContext);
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
		BlockPos pos = context.localPos;
		BlockState blockState = context.state;
		Direction facing = blockState.getValue(DrillBlock.FACING);
		float speed = context.contraption.stalled || !VecHelper.isVecPointingTowards(
			context.relativeMotion,
			facing.getOpposite()
		) ? context.getAnimationSpeed() : 0;
		float time = AnimationTickHolder.getRenderTime() / 20;
		float yRadians = Radians.horizontal(facing);
		float xRadians = Radians.vertical(facing);
		float zRadians = Mth.DEG_TO_RAD * (time * speed % 360);
		int light = LightCoordsUtil.getLightCoords(renderWorld, pos);
		SuperByteBufferRenderState head = CachedBuffers.partial(AllPartialModels.DRILL_HEAD, blockState)
			.transform(transform).translate(pos).center().rotateY(yRadians).rotateX(xRadians).rotateZ(zRadians)
			.uncenter().light(light).useLevelLight(context.world, worldMatrix4f).extractRenderState();
		return head::submit;
	}
}
