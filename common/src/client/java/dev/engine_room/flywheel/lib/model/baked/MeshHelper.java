package dev.engine_room.flywheel.lib.model.baked;

import java.nio.ByteBuffer;

import org.jspecify.annotations.Nullable;
import org.lwjgl.system.MemoryUtil;

import com.mojang.blaze3d.vertex.MeshData;

import dev.engine_room.flywheel.lib.memory.MemoryBlock;
import dev.engine_room.flywheel.lib.model.SimpleQuadMesh;
import dev.engine_room.flywheel.lib.vertex.FullVertexView;
import dev.engine_room.flywheel.lib.vertex.VertexView;

public final class MeshHelper {
	private MeshHelper() {
	}

	public static SimpleQuadMesh blockVerticesToMesh(MeshData data, @Nullable String meshDescriptor) {
		MeshData.DrawState drawState = data.drawState();
		int vertexCount = drawState.vertexCount();
		long srcStride = vertexCount == 0 ? 0 : data.vertexBuffer().remaining() / vertexCount;

		VertexView vertexView = new FullVertexView();
		long dstStride = vertexView.stride();

		ByteBuffer src = data.vertexBuffer();
		MemoryBlock dst = MemoryBlock.mallocTracked(vertexCount * dstStride);
		long srcPtr = MemoryUtil.memAddress(src);
		long dstPtr = dst.ptr();
		long bytesToCopy = Math.min(dstStride, 35);

		for (int i = 0; i < vertexCount; i++) {
			MemoryUtil.memCopy(srcPtr + srcStride * i, dstPtr + dstStride * i, bytesToCopy);
		}

		vertexView.ptr(dstPtr);
		vertexView.vertexCount(vertexCount);
		vertexView.nativeMemoryOwner(dst);

		return new SimpleQuadMesh(vertexView, meshDescriptor);
	}
}
