package dev.engine_room.flywheel.impl.task;

import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BooleanSupplier;

import dev.engine_room.flywheel.impl.FlwImpl;

public class ParallelTaskExecutor implements TaskExecutorImpl {
	private static final int MAX_ERRORS_LOGGED_PER_THREAD = 10;

	private final String name;
	private final int threadCount;

	/**
	 * If set to false, the executor will shut down.
	 */
	private final AtomicBoolean running = new AtomicBoolean(false);

	private final List<WorkerThread> threads = new ArrayList<>();
	private final Deque<Runnable> taskQueue = new ConcurrentLinkedDeque<>();
	private final ThreadGroupNotifier taskNotifier = new ThreadGroupNotifier();
	private final WaitGroup waitGroup = new WaitGroup();

	private int mainThreadErrorLogLatch = MAX_ERRORS_LOGGED_PER_THREAD;

	public ParallelTaskExecutor(String name, int threadCount) {
		this.name = name;
		this.threadCount = threadCount;
	}

	@Override
	public int threadCount() {
		return threadCount;
	}

	/**
	 * Spawns a number of work-stealing threads to process results in the task queue. If the executor is already
	 * running, this method does nothing and exits.
	 */
	public void startWorkers() {
		if (running.getAndSet(true)) {
			return;
		}

		if (!threads.isEmpty()) {
			throw new IllegalStateException("Threads are still alive while in the STOPPED state");
		}

		for (int i = 0; i < threadCount; i++) {
			WorkerThread thread = new WorkerThread(name + " Task Executor #" + i);
			thread.setPriority(Math.clamp(Thread.NORM_PRIORITY - 2, Thread.MIN_PRIORITY, Thread.MAX_PRIORITY));
			thread.start();

			threads.add(thread);
		}

		FlwImpl.LOGGER.info("Started {} worker threads", threads.size());
	}

	public void stopWorkers() {
		if (!running.getAndSet(false)) {
			return;
		}

		if (threads.isEmpty()) {
			throw new IllegalStateException("No threads are alive but the executor is in the RUNNING state");
		}

		FlwImpl.LOGGER.info("Stopping worker threads");

		synchronized (taskNotifier) {
			taskNotifier.notifyAll();
		}

		for (Thread thread : threads) {
			try {
				thread.join();
			} catch (InterruptedException e) {
			}
		}

		threads.clear();
		taskQueue.clear();
		waitGroup._reset();
	}

	@Override
	public void execute(Runnable task) {
		if (!running.get()) {
			throw new IllegalStateException("Executor is stopped");
		}

		waitGroup.add();
		taskQueue.add(task);

		taskNotifier.postNotification();
	}

	@Override
	public boolean syncUntil(BooleanSupplier cond) {
		while (true) {
			if (cond.getAsBoolean()) {
				return true;
			}

			if (syncOneTask()) {
				return cond.getAsBoolean();
			}
		}
	}

	@Override
	public boolean syncWhile(BooleanSupplier cond) {
		while (true) {
			if (!cond.getAsBoolean()) {
				return true;
			}

			if (syncOneTask()) {
				return !cond.getAsBoolean();
			}
		}
	}

	@Override
	public void syncPoint() {
		while (true) {
			if (syncOneTask()) {
				return;
			}
		}
	}

	/**
	 * Attempt to process a single task.
	 *
	 * @return {@code true} if the executor has nothing left to do.
	 */
	private boolean syncOneTask() {
		Runnable task;
		if ((task = taskQueue.pollLast()) != null) {
			processTask(task);
			return false;
		}
		return waitGroup.await(10_000);
	}

	private void processTask(Runnable task) {
		try {
			task.run();
		} catch (Exception e) {
			if (mainThreadErrorLogLatch > 0) {
				FlwImpl.LOGGER.error("Error running task", e);

				mainThreadErrorLogLatch--;
			} else if (mainThreadErrorLogLatch == 0) {
				FlwImpl.LOGGER.error("Too many errors emitted by main thread, silencing.");

				mainThreadErrorLogLatch--;
			}
		} finally {
			waitGroup.done();
		}
	}

	@Override
	public void shutdown() {
		stopWorkers();
	}

	private class WorkerThread extends Thread {
		private int errorLogLatch = MAX_ERRORS_LOGGED_PER_THREAD;

		public WorkerThread(String name) {
			super(name);
		}

		@Override
		public void run() {
			while (running.get()) {
				Runnable task = taskQueue.pollFirst();

				if (task != null) {
					processTask(task);
				} else {
					spinThenWait();
				}
			}
		}

		private void processTask(Runnable task) {
			try {
				task.run();
			} catch (Exception e) {
				if (errorLogLatch > 0) {
					FlwImpl.LOGGER.error("Error running task", e);

					errorLogLatch--;
				} else if (errorLogLatch == 0) {
					FlwImpl.LOGGER.error("Too many errors emitted by thread {}, silencing.", this);

					errorLogLatch--;
				}
			} finally {
				waitGroup.done();
			}
		}

		private void spinThenWait() {
			var waitStart = System.nanoTime();

			while (System.nanoTime() - waitStart < 10_000) {
				if (!taskQueue.isEmpty()) {
					return;
				}

				onSpinWait();
			}
			taskNotifier.awaitNotification();
		}
	}
}
