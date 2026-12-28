package dev.engine_room.flywheel.lib.model.baked;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.core.Direction;

public interface BufferAoEmitter extends BufferEmitterOutput {
	@Nullable VertexConsumer getBuffer(
		ChunkSectionLayer layer,
		@Nullable Direction shadeDirectionOverride,
		boolean ambientOcclusion
	);
}
