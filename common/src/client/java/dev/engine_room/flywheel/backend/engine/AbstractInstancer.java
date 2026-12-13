package dev.engine_room.flywheel.backend.engine;

import java.util.List;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.instance.InstanceType;
import dev.engine_room.flywheel.api.instance.Instancer;
import dev.engine_room.flywheel.backend.engine.embed.Environment;

public abstract class AbstractInstancer<I extends Instance> implements Instancer<I> {
	public final InstanceType<I> type;
	public final Environment environment;
	public final Recreate<I> recreate;

	protected AbstractInstancer(InstancerKey<I> key, Recreate<I> recreate) {
		type = key.type();
		environment = key.environment();
		this.recreate = recreate;
	}

	public abstract List<? extends AbstractDraw> draws();

	public abstract InstanceHandleImpl.State<I> revealInstance(InstanceHandleImpl<I> handle, I instance);

	public abstract int instanceCount();

	public abstract void parallelUpdate();

	public abstract void delete();

	public abstract void clear();

	@Override
	public String toString() {
		return "AbstractInstancer[" + instanceCount() + ']';
	}

	public record Recreate<I extends Instance>(InstancerKey<I> key, DrawManager<?> drawManager) {
		public AbstractInstancer<I> recreate() {
			return drawManager.getInstancer(key);
		}
	}
}
