package com.simibubi.create.fabric.mixin;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.mojang.blaze3d.vertex.VertexConsumer;

import dev.engine_room.flywheel.lib.model.baked.BufferEmitter;
import dev.engine_room.flywheel.lib.model.baked.BufferEmitterOutput;
import dev.engine_room.flywheel.lib.model.baked.FabricEmitterSupplier;
import net.fabricmc.fabric.api.client.renderer.v1.Renderer;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;

@Mixin(BufferEmitter.class)
public interface BufferEmitterMixin extends BufferEmitterOutput, FabricEmitterSupplier {
	@Shadow(remap = false)
	VertexConsumer getBuffer(@Nullable Direction shadeDirectionOverride, ChunkSectionLayer layer);

	@Override
	default @NonNull QuadEmitter quadEmitter() {
		return getOrCreateEmitter((BufferEmitter emitter) -> Renderer.get().quadEmitter(quad -> quad.buffer(
			OverlayTexture.NO_OVERLAY,
			IDENTITY_POSE,
			emitter.getBuffer(quad.shadeDirectionOverride(), quad.chunkLayer())
		)));
	}
}
