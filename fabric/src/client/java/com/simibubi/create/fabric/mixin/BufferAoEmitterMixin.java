package com.simibubi.create.fabric.mixin;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.mojang.blaze3d.vertex.VertexConsumer;

import dev.engine_room.flywheel.lib.model.baked.BufferAoEmitter;
import dev.engine_room.flywheel.lib.model.baked.BufferEmitterOutput;
import dev.engine_room.flywheel.lib.model.baked.FabricEmitterSupplier;
import net.fabricmc.fabric.api.client.renderer.v1.Renderer;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;

@Mixin(BufferAoEmitter.class)
public interface BufferAoEmitterMixin extends BufferEmitterOutput, FabricEmitterSupplier {
	@Shadow(remap = false)
	@Nullable VertexConsumer getBuffer(
		ChunkSectionLayer layer,
		@Nullable Direction shadeDirectionOverride,
		boolean ambientOcclusion
	);

	@Override
	default @NonNull QuadEmitter quadEmitter() {
		return getOrCreateEmitter((BufferAoEmitter emitter) -> Renderer.get().quadEmitter(quad -> {
			VertexConsumer buffer = emitter.getBuffer(
				quad.chunkLayer(),
				quad.shadeDirectionOverride(),
				quad.ambientOcclusion().get()
			);
			if (buffer == null) {
				return;
			}
			quad.buffer(OverlayTexture.NO_OVERLAY, IDENTITY_POSE, buffer);
		}));
	}
}
