package net.createmod.ponder.foundation.render;

import org.jspecify.annotations.Nullable;

import com.mojang.renderpearl.api.buffers.GpuBufferSlice;

public interface DynamicTransformsHolder {
	void ponder$updateTransforms(@Nullable GpuBufferSlice dynamicTransforms);
}
