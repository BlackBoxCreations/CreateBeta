package dev.engine_room.flywheel.impl.task;

import java.util.concurrent.atomic.AtomicInteger;

import com.google.common.base.Preconditions;

public class WaitGroup {
	private final AtomicInteger counter = new AtomicInteger(0);

	public void add() {
		add(1);
	}

	public void add(int i) {
		Preconditions.checkArgument(i >= 0, "Cannot add a negative number of tasks to a WaitGroup!");
		if (i == 0) {
			return;
		}

		counter.addAndGet(i);
	}

	public void done() {
		if (counter.decrementAndGet() < 0) {
			throw new IllegalStateException("WaitGroup counter is negative!");
		}
	}

	public boolean await(int nsTimeout) {
		long startTime = System.nanoTime();
		while (counter.get() > 0) {
			if (System.nanoTime() - startTime > nsTimeout) {
				return false;
			}
			Thread.onSpinWait();
		}
		return true;
	}

	public void _reset() {
		counter.set(0);
	}
}
