package dev.engine_room.flywheel.backend.engine.indirect;

import java.util.function.LongConsumer;

import org.jspecify.annotations.Nullable;
import org.lwjgl.opengl.GL45;
import org.lwjgl.opengl.GL45C;
import org.lwjgl.system.MemoryUtil;

import dev.engine_room.flywheel.backend.compile.IndirectPrograms;
import dev.engine_room.flywheel.backend.gl.GlFence;
import dev.engine_room.flywheel.backend.gl.buffer.GlBuffer;
import dev.engine_room.flywheel.backend.gl.buffer.GlBufferUsage;
import dev.engine_room.flywheel.lib.memory.FlwMemoryTracker;
import dev.engine_room.flywheel.lib.memory.MemoryBlock;
import it.unimi.dsi.fastutil.PriorityQueue;
import it.unimi.dsi.fastutil.objects.ObjectArrayFIFOQueue;

public class StagingBuffer {
	private static final long DEFAULT_CAPACITY = 1024 * 1024 * 16;
	private static final int STORAGE_FLAGS = GL45C.GL_MAP_PERSISTENT_BIT | GL45C.GL_MAP_WRITE_BIT | GL45C.GL_CLIENT_STORAGE_BIT;
	private static final int MAP_FLAGS = GL45C.GL_MAP_PERSISTENT_BIT | GL45C.GL_MAP_WRITE_BIT | GL45C.GL_MAP_FLUSH_EXPLICIT_BIT | GL45C.GL_MAP_INVALIDATE_BUFFER_BIT;

	private static final int SSBO_ALIGNMENT = GL45.glGetInteger(GL45.GL_SHADER_STORAGE_BUFFER_OFFSET_ALIGNMENT);

	private final int vbo;
	private final long map;
	private final long capacity;
	private final IndirectPrograms programs;

	private final OverflowStagingBuffer overflow = new OverflowStagingBuffer();
	private final TransferList transfers = new TransferList();
	private final PriorityQueue<FencedRegion> fencedRegions = new ObjectArrayFIFOQueue<>();
	private final GlBuffer scatterBuffer = new GlBuffer(GlBufferUsage.STREAM_COPY);
	private final ScatterList scatterList = new ScatterList();

	private long start;
	private long pos;
	private long usedCapacity;

	private long totalAvailable;

	@Nullable
	private MemoryBlock scratch;

	public StagingBuffer(IndirectPrograms programs) {
		this(DEFAULT_CAPACITY, programs);
	}

	public StagingBuffer(long capacity, IndirectPrograms programs) {
		this.capacity = capacity;
		this.programs = programs;
		vbo = GL45C.glCreateBuffers();

		GL45C.glNamedBufferStorage(vbo, capacity, STORAGE_FLAGS);
		map = GL45C.nglMapNamedBufferRange(vbo, 0, capacity, MAP_FLAGS);

		totalAvailable = capacity;

		FlwMemoryTracker._allocCpuMemory(capacity);
	}

	public void enqueueCopy(long size, int dstVbo, long dstOffset, LongConsumer write) {
		var direct = reserveForCopy(size, dstVbo, dstOffset);

		if (direct != MemoryUtil.NULL) {
			write.accept(direct);
			return;
		}

		var block = getScratch(size);
		write.accept(block.ptr());
		enqueueCopy(block.ptr(), size, dstVbo, dstOffset);
	}

	public void enqueueCopy(long ptr, long size, int dstVbo, long dstOffset) {
		assertMultipleOf4(size);

		if (size > totalAvailable) {
			overflow.upload(ptr, size, dstVbo, dstOffset);
			return;
		}

		long remaining = capacity - pos;

		if (size > remaining) {
			long split = size - remaining;

			MemoryUtil.memCopy(ptr, map + pos, remaining);
			pushTransfer(dstVbo, pos, dstOffset, remaining);

			MemoryUtil.memCopy(ptr + remaining, map, split);
			pushTransfer(dstVbo, 0, dstOffset + remaining, split);

			pos = split;
		} else {
			MemoryUtil.memCopy(ptr, map + pos, size);
			pushTransfer(dstVbo, pos, dstOffset, size);

			pos += size;
		}
	}

	/**
	 * Finish all writes before the next {@link #flush}. Fall back to {@link #enqueueCopy} if this returns {@code null}.
	 */
	public long reserveForCopy(long size, int dstVbo, long dstOffset) {
		assertMultipleOf4(size);
		long remaining = capacity - pos;
		if (size > remaining || size > totalAvailable) {
			return MemoryUtil.NULL;
		}

		long out = map + pos;

		pushTransfer(dstVbo, pos, dstOffset, size);

		pos += size;

		return out;
	}

	public void flush() {
		if (transfers.isEmpty()) {
			return;
		}

		flushUsedRegion();

		dispatchComputeCopies();

		transfers.reset();
		fencedRegions.enqueue(new FencedRegion(new GlFence(), usedCapacity));

		usedCapacity = 0;
		start = pos;
	}

	public void reclaim() {
		while (!fencedRegions.isEmpty()) {
			var region = fencedRegions.first();
			if (!region.fence.isSignaled()) {
				break;
			}
			fencedRegions.dequeue();

			region.fence.delete();

			totalAvailable += region.capacity;
		}
	}

	public void delete() {
		GL45C.glUnmapNamedBuffer(vbo);
		GL45C.glDeleteBuffers(vbo);
		overflow.delete();
		scatterBuffer.delete();

		if (scratch != null) {
			scratch.free();
		}

		transfers.delete();
		scatterList.delete();

		FlwMemoryTracker._freeCpuMemory(capacity);
	}

	public MemoryBlock getScratch(long size) {
		if (scratch == null) {
			scratch = MemoryBlock.malloc(size);
		} else if (scratch.size() < size) {
			scratch = scratch.realloc(size);
		}
		return scratch;
	}

	private void pushTransfer(int dstVbo, long srcOffset, long dstOffset, long size) {
		if (totalAvailable < size) {
			throw new IllegalStateException("Not enough available space to transfer");
		}

		transfers.push(dstVbo, srcOffset, dstOffset, size);
		usedCapacity += size;
		totalAvailable -= size;
	}

	private void dispatchComputeCopies() {
		programs.getScatterProgram().bind();

		GL45.glBindBufferBase(GL45C.GL_SHADER_STORAGE_BUFFER, 1, vbo);

		int dstVbo;
		var transferCount = transfers.length();
		for (int i = 0; i < transferCount; i++) {
			dstVbo = transfers.vbo(i);

			scatterList.pushTransfer(transfers, i);

			int nextVbo = i == transferCount - 1 ? -1 : transfers.vbo(i + 1);

			if (dstVbo != nextVbo) {
				dispatchScatter(dstVbo);
			}
		}
	}

	private void dispatchScatter(int dstVbo) {
		var scatterSize = scatterList.usedBytes();

		long alignedPos = pos + SSBO_ALIGNMENT - 1 - (pos + SSBO_ALIGNMENT - 1) % SSBO_ALIGNMENT;

		long remaining = capacity - alignedPos;
		if (scatterSize <= remaining && scatterSize <= totalAvailable) {
			MemoryUtil.memCopy(scatterList.ptr(), map + alignedPos, scatterSize);
			GL45.glFlushMappedNamedBufferRange(vbo, alignedPos, scatterSize);
			GL45.glBindBufferRange(GL45C.GL_SHADER_STORAGE_BUFFER, 0, vbo, alignedPos, scatterSize);

			long alignmentCost = alignedPos - pos;

			usedCapacity += scatterSize + alignmentCost;
			totalAvailable -= scatterSize + alignmentCost;
			pos += scatterSize + alignmentCost;
		} else {
			scatterBuffer.upload(scatterList.ptr(), scatterSize);
			GL45.glBindBufferBase(GL45C.GL_SHADER_STORAGE_BUFFER, 0, scatterBuffer.handle());
		}

		GL45.glBindBufferBase(GL45C.GL_SHADER_STORAGE_BUFFER, 2, dstVbo);

		GL45.glDispatchCompute(scatterList.copyCount(), 1, 1);

		scatterList.reset();
	}

	private void assertMultipleOf4(long size) {
		if (size % 4 != 0) {
			throw new IllegalArgumentException("Size must be a multiple of 4");
		}
	}

	private long sendCopyCommands() {
		long usedCapacity = 0;

		for (int i = 0; i < transfers.length(); i++) {
			var size = transfers.size(i);

			usedCapacity += size;

			GL45C.glCopyNamedBufferSubData(vbo, transfers.vbo(i), transfers.srcOffset(i), transfers.dstOffset(i), size);
		}

		return usedCapacity;
	}

	private void flushUsedRegion() {
		if (pos < start) {
			GL45C.glFlushMappedNamedBufferRange(vbo, start, capacity - start);
			GL45C.glFlushMappedNamedBufferRange(vbo, 0, pos);
		} else {
			GL45C.glFlushMappedNamedBufferRange(vbo, start, pos - start);
		}
	}

	private record FencedRegion(GlFence fence, long capacity) {
	}

	private static class OverflowStagingBuffer {
		private final int vbo;

		public OverflowStagingBuffer() {
			vbo = GL45C.glCreateBuffers();
		}

		public void upload(long ptr, long size, int dstVbo, long dstOffset) {
			GL45C.nglNamedBufferData(vbo, size, ptr, GL45C.GL_STREAM_COPY);
			GL45C.glCopyNamedBufferSubData(vbo, dstVbo, 0, dstOffset, size);
		}

		public void delete() {
			GL45C.glDeleteBuffers(vbo);
		}
	}
}
