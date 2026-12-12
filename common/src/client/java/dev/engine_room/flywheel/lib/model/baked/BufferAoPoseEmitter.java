package dev.engine_room.flywheel.lib.model.baked;

import com.mojang.blaze3d.vertex.PoseStack;

public interface BufferAoPoseEmitter extends BufferAoEmitter {
	PoseStack.Pose getPose();
}
