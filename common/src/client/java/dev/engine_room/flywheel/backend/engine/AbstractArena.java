package dev.engine_room.flywheel.backend.engine;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;

public abstract class AbstractArena {
	protected final long elementSizeBytes;
	private final IntList freeStack = new IntArrayList();
	private int top;

	public AbstractArena(long elementSizeBytes) {
		this.elementSizeBytes = elementSizeBytes;
	}

	public int alloc() {
		if (!freeStack.isEmpty()) {
			return freeStack.removeInt(freeStack.size() - 1);
		}

		if (top * elementSizeBytes >= byteCapacity()) {
			grow();
		}

		return top++;
	}

	public void free(int i) {
		freeStack.add(i);
	}

	public long byteOffsetOf(int i) {
		return i * elementSizeBytes;
	}

	public int capacity() {
		return top;
	}

	public int occupancy() {
		return top - freeStack.size();
	}

	public abstract long byteCapacity();

	protected abstract void grow();
}
