package dev.engine_room.flywheel.backend.engine;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Function;

import org.jspecify.annotations.Nullable;

import com.mojang.renderpearl.api.textures.GpuTextureView;

import dev.engine_room.flywheel.api.backend.RenderContext;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.instance.InstanceType;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.task.Plan;
import dev.engine_room.flywheel.backend.FlwBackend;
import dev.engine_room.flywheel.backend.engine.embed.Environment;
import dev.engine_room.flywheel.backend.engine.embed.EnvironmentStorage;
import dev.engine_room.flywheel.lib.task.ForEachPlan;
import net.minecraft.client.renderer.oit.OitStage;

public abstract class DrawManager<N extends AbstractInstancer<?>> {
	private static final boolean MODEL_WARNINGS = Boolean.getBoolean("flywheel.modelWarnings");

	/**
	 * A map of instancer keys to instancers.
	 *
	 * <p>This map is populated as instancers are requested and contains both initialized and uninitialized instancers.
	 */
	protected final Map<InstancerKey<?>, N> instancers = new ConcurrentHashMap<>();
	/**
	 * A list of instancers that have not yet been initialized.
	 *
	 * <p>All new instancers land here before having resources allocated in {@link #render}.
	 */
	protected final Queue<UninitializedInstancer<N, ?>> initializationQueue = new ConcurrentLinkedQueue<>();

	protected final GpuTextureManager textureManager = new GpuTextureManager();

	/**
	 * Function object to pass into computeIfAbsent.
	 * <p>Create once and cache to avoid allocating every time.
	 */
	protected final Function<InstancerKey<?>, N> createAndDeferInit = this::createAndDeferInit;

	public <I extends Instance> AbstractInstancer<I> getInstancer(
		Environment environment,
		InstanceType<I> type,
		Model model,
		int bias
	) {
		return getInstancer(new InstancerKey<>(environment, type, model, bias));
	}

	@SuppressWarnings("unchecked")
	public <I extends Instance> AbstractInstancer<I> getInstancer(InstancerKey<I> key) {
		return (AbstractInstancer<I>) instancers.computeIfAbsent(key, createAndDeferInit);
	}

	public Plan<RenderContext> createFramePlan() {
		return ForEachPlan.of(() -> new ArrayList<>(instancers.values()), AbstractInstancer::parallelUpdate);
	}

	public void flush() {
		for (var init : initializationQueue) {
			var instancer = init.instancer();
			if (instancer.instanceCount() > 0) {
				initialize(init.key(), instancer, textureManager);
			} else {
				instancers.remove(init.key());
			}
		}
		initializationQueue.clear();
		textureManager.prepare();
	}

	public abstract void render(LightStorage lightStorage, EnvironmentStorage environmentStorage);

	public abstract void renderClassicTransparency();

	public abstract void renderOit(
		OitStage stage,
		GpuTextureView depthBoundsCulledTargetView,
		GpuTextureView[] transmittanceTargetViews,
		CrumblingBlockManager crumblingBlockManager
	);

	public void onRenderOriginChanged() {
		instancers.values().forEach(AbstractInstancer::clear);
	}

	@Nullable
	public abstract N cast(InstanceHandleImpl.State<?> state);

	public abstract void renderCrumbling(CrumblingBlockManager crumblingBlockManager, RenderContext context);

	protected abstract <I extends Instance> N create(InstancerKey<I> type);

	protected abstract <I extends Instance> void initialize(
		InstancerKey<I> key,
		N instancer,
		GpuTextureManager textureManager
	);

	private N createAndDeferInit(InstancerKey<?> key) {
		var out = create(key);

		if (modelHasNoIssues(key.model())) {
			initializationQueue.add(new UninitializedInstancer<>(key, out));
		}
		return out;
	}

	private static boolean modelHasNoIssues(Model model) {
		if (model.meshes().isEmpty()) {
			if (MODEL_WARNINGS) {
				StringBuilder builder = new StringBuilder();
				builder.append("Creating an instancer for a model with no meshes! Stack trace:");
				StackWalker.getInstance().forEach(f -> builder.append("\n\t").append(f.toString()));
				FlwBackend.LOGGER.warn(builder.toString());
			}

			return false;
		}
		List<Model.ConfiguredMesh> meshes = model.meshes();

		for (int i = 0; i < meshes.size(); ++i) {
			Model.ConfiguredMesh mesh = meshes.get(i);
			if (!MaterialRenderState.materialIsAllNonNull(mesh.material())) {
				if (MODEL_WARNINGS) {
					StringBuilder builder = new StringBuilder();
					builder.append("ConfiguredMesh at index ").append(i)
						.append(" has null components in its material! Stack trace:");
					StackWalker.getInstance().forEach(f -> builder.append("\n\t").append(f.toString()));
					FlwBackend.LOGGER.warn(builder.toString());
				}

				return false;
			}
		}

		return true;
	}

	public void delete() {
		instancers.clear();
		initializationQueue.clear();
	}

	public abstract void triggerFallback();

	public abstract MeshPool meshPool();

	public Map<InstancerKey<?>, N> instancers() {
		return instancers;
	}

	protected record UninitializedInstancer<N, I extends Instance>(InstancerKey<I> key, N instancer) {
	}
}
