package dev.engine_room.flywheel.backend.engine;

import java.util.ArrayList;

import org.jspecify.annotations.Nullable;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.backend.util.AtomicBitSet;

public abstract class BaseInstancer<I extends Instance> extends AbstractInstancer<I> implements InstanceHandleImpl.State<I> {
	protected final Object lock = new Object();
	protected final ArrayList<I> instances = new ArrayList<>();
	protected final ArrayList<InstanceHandleImpl<I>> handles = new ArrayList<>();

	protected final AtomicBitSet changed = new AtomicBitSet();
	protected final AtomicBitSet deleted = new AtomicBitSet();

	protected BaseInstancer(InstancerKey<I> key, Recreate<I> recreate) {
		super(key, recreate);
	}


	@Override
	public InstanceHandleImpl.State<I> setChanged(int index) {
		notifyDirty(index);
		return this;
	}

	@Override
	public InstanceHandleImpl.State<I> setDeleted(int index) {
		notifyRemoval(index);
		return InstanceHandleImpl.Deleted.instance();
	}

	@Override
	public InstanceHandleImpl.State<I> setVisible(InstanceHandleImpl<I> handle, int index, boolean visible) {
		if (visible) {
			return this;
		}

		notifyRemoval(index);

		I instance;
		synchronized (lock) {
			instance = instances.get(index);
		}

		return new InstanceHandleImpl.Hidden<>(recreate, instance);
	}

	@Override
	public I createInstance() {
		var handle = new InstanceHandleImpl<>(this);
		I instance = type.create(handle);

		synchronized (lock) {
			handle.index = instances.size();
			addLocked(instance, handle);
			return instance;
		}
	}

	@Override
	public InstanceHandleImpl.State<I> revealInstance(InstanceHandleImpl<I> handle, I instance) {
		synchronized (lock) {
			handle.index = instances.size();
			addLocked(instance, handle);
		}
		return this;
	}

	@Override
	public void stealInstance(@Nullable I instance) {
		if (instance == null) {
			return;
		}

		var instanceHandle = instance.handle();

		if (!(instanceHandle instanceof InstanceHandleImpl<?>)) {
			return;
		}

		@SuppressWarnings("unchecked") var handle = (InstanceHandleImpl<I>) instanceHandle;

		if (handle.state == this) {
			return;
		}
		if (handle.state instanceof InstanceHandleImpl.Deleted) {
			return;
		}
		if (handle.state instanceof InstanceHandleImpl.Hidden<I> hidden && recreate.equals(hidden.recreate())) {
			return;
		}

		if (handle.state instanceof BaseInstancer<I> other) {
			other.notifyRemoval(handle.index);

			handle.state = this;
			synchronized (lock) {
				handle.index = instances.size();
				addLocked(instance, handle);
			}
		} else if (handle.state instanceof InstanceHandleImpl.Hidden<I>) {
			handle.state = new InstanceHandleImpl.Hidden<>(recreate, instance);
		}
	}

	/**
	 * Calls must be synchronized on {@link #lock}.
	 */
	private void addLocked(I instance, InstanceHandleImpl<I> handle) {
		instances.add(instance);
		handles.add(handle);
		setIndexChanged(handle.index);
	}

	@Override
	public int instanceCount() {
		return instances.size();
	}

	public void notifyDirty(int index) {
		if (index < 0 || index >= instanceCount()) {
			return;
		}
		setIndexChanged(index);
	}

	protected void setIndexChanged(int index) {
		changed.set(index);
	}

	public void notifyRemoval(int index) {
		if (index < 0 || index >= instanceCount()) {
			return;
		}
		deleted.set(index);
	}

	/**
	 * Clear all instances without freeing resources.
	 */
	@Override
	public void clear() {
		for (InstanceHandleImpl<I> handle : handles) {
			if (handle.state == this) {
				handle.clear();
				handle.state = InstanceHandleImpl.Deleted.instance();
			}
		}
		instances.clear();
		handles.clear();
		changed.clear();
		deleted.clear();
	}
}
