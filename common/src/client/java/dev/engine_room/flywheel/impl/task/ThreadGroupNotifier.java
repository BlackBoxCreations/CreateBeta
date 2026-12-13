package dev.engine_room.flywheel.impl.task;

/**
 * Thin wrapper around Java's built-in object synchronization primitives.
 */
public class ThreadGroupNotifier {
	public synchronized void awaitNotification() {
		try {
			wait();
		} catch (InterruptedException e) {
		}
	}

	public synchronized void postNotification() {
		notifyAll();
	}
}
