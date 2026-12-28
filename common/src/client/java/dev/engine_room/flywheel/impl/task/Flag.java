package dev.engine_room.flywheel.impl.task;

import java.util.concurrent.atomic.AtomicBoolean;

import org.jspecify.annotations.Nullable;

public final class Flag {
	private final AtomicBoolean raised = new AtomicBoolean(false);
	@Nullable
	private final String name;

	public Flag(@Nullable String name) {
		this.name = name;
	}

	public Flag() {
		this(null);
	}

	public void raise() {
		raised.set(true);
	}

	public void lower() {
		raised.set(false);
	}

	public boolean isRaised() {
		return raised.get();
	}

	public boolean isLowered() {
		return !isRaised();
	}

	@Nullable
	public String name() {
		return name;
	}

	@Override
	public String toString() {
		return "Flag[" + "name=" + name + ']';
	}
}
