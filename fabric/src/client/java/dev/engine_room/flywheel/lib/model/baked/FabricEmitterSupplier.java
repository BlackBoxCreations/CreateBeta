package dev.engine_room.flywheel.lib.model.baked;

import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;

import com.mojang.blaze3d.vertex.PoseStack;

public interface FabricEmitterSupplier {
	/**
	 * Quads reach the emitter already in model space, so they're buffered without any extra transform.
	 */
	PoseStack.Pose IDENTITY_POSE = new PoseStack().last();

	QuadEmitter quadEmitter();
}
