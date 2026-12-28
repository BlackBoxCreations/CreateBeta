package dev.engine_room.flywheel.impl.task;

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
