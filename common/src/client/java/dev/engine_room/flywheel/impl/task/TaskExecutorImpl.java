package dev.engine_room.flywheel.impl.task;

import java.util.function.BooleanSupplier;

import dev.engine_room.flywheel.api.task.TaskExecutor;

public interface TaskExecutorImpl extends TaskExecutor {
	boolean syncUntil(BooleanSupplier cond);

	boolean syncWhile(BooleanSupplier cond);

	void syncPoint();

	void shutdown();
}
