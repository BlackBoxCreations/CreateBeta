package dev.engine_room.flywheel.lib.model.baked;

import java.util.function.Function;

import net.minecraft.client.renderer.block.BlockQuadOutput;

/**
 * Implemented via Mixin
 * The output needs to implement FabricEmitterSupplier.
 */
public interface BufferEmitterOutput extends BlockQuadOutput {
	<T extends BufferEmitterOutput, Emitter> Emitter getOrCreateEmitter(Function<T, Emitter> func);
}
