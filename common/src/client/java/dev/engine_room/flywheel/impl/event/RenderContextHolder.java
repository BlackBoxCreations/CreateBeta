package dev.engine_room.flywheel.impl.event;

import org.joml.Matrix4fc;
import org.jspecify.annotations.Nullable;

import net.minecraft.client.multiplayer.ClientLevel;

public interface RenderContextHolder {
	void flywheel$updateRenderContext(@Nullable ClientLevel level, float partialTick);

	void flywheel$updateProjection(Matrix4fc projection);
}
