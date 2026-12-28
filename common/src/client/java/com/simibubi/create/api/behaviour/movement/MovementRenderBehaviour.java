package com.simibubi.create.api.behaviour.movement;

import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.ActorVisual;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import net.minecraft.client.gui.Font;
import net.minecraft.world.phys.Vec3;

public interface MovementRenderBehaviour {
	@Nullable
	default MovementRenderState getRenderState(
		Vec3 camera,
		Font textRenderer,
		MovementContext context,
		VirtualRenderWorld renderWorld,
		PoseStack.Pose transform,
		Matrix4f worldMatrix4f
	) {
		return null;
	}

	@Nullable
	default ActorVisual createVisual(
		VisualizationContext visualizationContext,
		VirtualRenderWorld simulationWorld,
		MovementContext movementContext
	) {
		return null;
	}
}
