package dev.engine_room.flywheel.impl.visualization;

import org.jetbrains.annotations.Contract;
import org.joml.FrustumIntersection;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

import com.mojang.renderpearl.api.textures.GpuTextureView;

import dev.engine_room.flywheel.api.backend.BackendManager;
import dev.engine_room.flywheel.api.backend.Engine;
import dev.engine_room.flywheel.api.backend.RenderContext;
import dev.engine_room.flywheel.api.task.Plan;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visual.Effect;
import dev.engine_room.flywheel.api.visual.TickableVisual;
import dev.engine_room.flywheel.api.visualization.VisualManager;
import dev.engine_room.flywheel.api.visualization.VisualizationLevel;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import dev.engine_room.flywheel.backend.engine.CrumblingBlockManager;
import dev.engine_room.flywheel.backend.engine.EngineImpl;
import dev.engine_room.flywheel.impl.FlwConfig;
import dev.engine_room.flywheel.impl.task.Flag;
import dev.engine_room.flywheel.impl.task.FlwTaskExecutor;
import dev.engine_room.flywheel.impl.task.RaisePlan;
import dev.engine_room.flywheel.impl.task.TaskExecutorImpl;
import dev.engine_room.flywheel.impl.visual.BandedPrimeLimiter;
import dev.engine_room.flywheel.impl.visual.DistanceUpdateLimiterImpl;
import dev.engine_room.flywheel.impl.visual.DynamicVisualContextImpl;
import dev.engine_room.flywheel.impl.visual.NonLimiter;
import dev.engine_room.flywheel.impl.visual.TickableVisualContextImpl;
import dev.engine_room.flywheel.impl.visualization.storage.BlockEntityStorage;
import dev.engine_room.flywheel.impl.visualization.storage.EffectStorage;
import dev.engine_room.flywheel.impl.visualization.storage.EntityStorage;
import dev.engine_room.flywheel.lib.task.IfElsePlan;
import dev.engine_room.flywheel.lib.task.MapContextPlan;
import dev.engine_room.flywheel.lib.task.NestedPlan;
import dev.engine_room.flywheel.lib.task.SimplePlan;
import dev.engine_room.flywheel.lib.util.LevelAttached;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * A manager class for a single level where visualization is supported.
 */
public class VisualizationManagerImpl implements VisualizationManager {
	private static final LevelAttached<VisualizationManagerImpl> MANAGERS = new LevelAttached<>(
		VisualizationManagerImpl::new,
		VisualizationManagerImpl::delete
	);

	private final TaskExecutorImpl taskExecutor;
	private final DistanceUpdateLimiterImpl frameLimiter;
	private final RenderDispatcherImpl renderDispatcher = new RenderDispatcherImpl();
	private final LevelAccessor level;

	@Nullable
	private LateInit lateInit;

	private final VisualManagerImpl<BlockEntity, BlockEntityStorage> blockEntities;
	private final VisualManagerImpl<Entity, EntityStorage> entities;
	private final VisualManagerImpl<Effect, EffectStorage> effects;
	private final CrumblingBlockManager crumblingBlockManager;

	private final Flag frameFlag = new Flag("frame");
	private final Flag tickFlag = new Flag("tick");

	private VisualizationManagerImpl(LevelAccessor level) {
		this.level = level;
		taskExecutor = FlwTaskExecutor.get();
		frameLimiter = createUpdateLimiter();

		blockEntities = new VisualManagerImpl<>(new BlockEntityStorage());
		entities = new VisualManagerImpl<>(new EntityStorage());
		effects = new VisualManagerImpl<>(new EffectStorage());
		crumblingBlockManager = new CrumblingBlockManager(blockEntities.getStorage());

		if (level instanceof Level l) {
			l.getEntities().getAll().forEach(entities::queueAdd);
		}
	}

	private class LateInit {
		private final Engine engine;

		private final Plan<RenderContext> framePlan;
		private final Plan<TickableVisual.Context> tickPlan;

		private LateInit(LevelAccessor level) {
			engine = BackendManager.currentBackend().createEngine(level);

			var visualizationContext = engine.createVisualizationContext();

			var recreate = SimplePlan.<RenderContext>of(
				context -> blockEntities.getStorage().recreateAll(visualizationContext, context.partialTick()),
				context -> entities.getStorage().recreateAll(visualizationContext, context.partialTick()),
				context -> effects.getStorage().recreateAll(visualizationContext, context.partialTick())
			);

			var update = MapContextPlan.map(this::createVisualFrameContext)
				.to(NestedPlan.of(
					blockEntities.framePlan(visualizationContext),
					entities.framePlan(visualizationContext),
					effects.framePlan(visualizationContext)
				));

			framePlan = IfElsePlan.on((RenderContext ctx) -> engine.updateRenderOrigin(ctx.levelRenderState().cameraRenderState))
				.ifTrue(recreate).ifFalse(update).plan().then(SimplePlan.of(() -> {
					if (blockEntities.areGpuLightSectionsDirty() || entities.areGpuLightSectionsDirty() || effects.areGpuLightSectionsDirty()) {
						var out = new LongOpenHashSet();
						out.addAll(blockEntities.gpuLightSections());
						out.addAll(entities.gpuLightSections());
						out.addAll(effects.gpuLightSections());
						engine.lightSections(out);
					}
				})).then(engine.createFramePlan()).then(RaisePlan.raise(frameFlag));

			tickPlan = NestedPlan.of(
				blockEntities.tickPlan(visualizationContext),
				entities.tickPlan(visualizationContext),
				effects.tickPlan(visualizationContext)
			).then(RaisePlan.raise(tickFlag));
		}

		private DynamicVisual.Context createVisualFrameContext(RenderContext ctx) {
			Vec3i renderOrigin = engine.renderOrigin();
			CameraRenderState camera = ctx.levelRenderState().cameraRenderState;
			var cameraPos = camera.pos;

			Matrix4f viewProjection = new Matrix4f(ctx.viewProjection());
			viewProjection.translate(
				(float) (renderOrigin.getX() - cameraPos.x),
				(float) (renderOrigin.getY() - cameraPos.y),
				(float) (renderOrigin.getZ() - cameraPos.z)
			);
			FrustumIntersection frustum = new FrustumIntersection(viewProjection);

			return new DynamicVisualContextImpl(camera, frustum, ctx.partialTick(), frameLimiter);
		}
	}

	private LateInit lateInit() {
		if (lateInit == null) {
			lateInit = new LateInit(level);
		}

		return lateInit;
	}

	private DistanceUpdateLimiterImpl createUpdateLimiter() {
		if (FlwConfig.INSTANCE.limitUpdates()) {
			return new BandedPrimeLimiter();
		}
		return new NonLimiter();
	}

	@Contract("null -> false")
	public static boolean supportsVisualization(@Nullable LevelAccessor level) {
		if (!BackendManager.isBackendOn()) {
			return false;
		}

		if (level == null) {
			return false;
		}

		if (!level.isClientSide()) {
			return false;
		}

		if (level instanceof VisualizationLevel flywheelLevel && flywheelLevel.supportsVisualization()) {
			return true;
		}

		return level == Minecraft.getInstance().level;
	}

	@Nullable
	public static VisualizationManagerImpl get(@Nullable LevelAccessor level) {
		if (!supportsVisualization(level)) {
			return null;
		}

		return MANAGERS.get(level);
	}

	public static VisualizationManagerImpl getOrThrow(@Nullable LevelAccessor level) {
		if (!supportsVisualization(level)) {
			throw new IllegalStateException(
				"Cannot retrieve visualization manager when visualization is not supported by level '" + level + "'!");
		}

		return MANAGERS.get(level);
	}

	public static void reset(LevelAccessor level) {
		MANAGERS.remove(level);
	}

	public static void resetAll() {
		MANAGERS.reset();
	}

	@Override
	public Vec3i renderOrigin() {
		if (lateInit == null) {
			return Vec3i.ZERO;
		}
		return lateInit.engine.renderOrigin();
	}

	@Override
	public VisualManager<BlockEntity> blockEntities() {
		return blockEntities;
	}

	@Override
	public VisualManager<Entity> entities() {
		return entities;
	}

	@Override
	public VisualManager<Effect> effects() {
		return effects;
	}

	@Override
	public RenderDispatcher renderDispatcher() {
		return renderDispatcher;
	}

	/**
	 * Begin execution of the tick plan.
	 */
	public void tick() {
		taskExecutor.syncUntil(frameFlag::isRaised);
		frameFlag.lower();

		taskExecutor.syncUntil(tickFlag::isRaised);
		tickFlag.lower();

		lateInit().tickPlan.execute(taskExecutor, TickableVisualContextImpl.INSTANCE);
	}

	/**
	 * Begin execution of the frame plan.
	 */
	private void beginFrame(RenderContext context) {
		taskExecutor.syncUntil(tickFlag::isRaised);

		frameFlag.lower();

		frameLimiter.tick();

		LateInit lateInit = lateInit();
		lateInit.framePlan.execute(taskExecutor, context);
		lateInit.engine.flush(crumblingBlockManager, context);
	}

	/**
	 * Draw all visuals of the given type.
	 */
	private void render(RenderContext context) {
		taskExecutor.syncUntil(frameFlag::isRaised);
		lateInit().engine.render(crumblingBlockManager, context);
	}

	private void renderOit(
		OitStage stage,
		GpuTextureView depthBoundsCulledTargetView,
		GpuTextureView[] transmittanceTargetViews
	) {
		lateInit().engine.renderOit(
			stage,
			depthBoundsCulledTargetView,
			transmittanceTargetViews,
			crumblingBlockManager
		);
	}

	public void onLightUpdate(SectionPos sectionPos, LightLayer layer) {
		lateInit().engine.onLightUpdate(sectionPos, layer);
		long longPos = sectionPos.asLong();
		blockEntities.onLightUpdate(longPos);
		entities.onLightUpdate(longPos);
		effects.onLightUpdate(longPos);
	}

	/**
	 * Free all acquired resources and delete this manager.
	 */
	private void delete() {
		taskExecutor.syncPoint();

		blockEntities.invalidate();
		entities.invalidate();
		effects.invalidate();
		if (lateInit != null) {
			lateInit.engine.delete();
		}
	}

	/**
	 * Expose the raw engine, iff it has been initialized and is a default Flywheel engine.
	 * <p>For debug information gathering only.
	 */
	@Nullable
	public EngineImpl getEngineImpl() {
		if (lateInit == null) {
			return null;
		}
		var engine = lateInit.engine;
		if (engine instanceof EngineImpl engineImpl) {
			return engineImpl;
		}
		return null;
	}

	private class RenderDispatcherImpl implements RenderDispatcher {
		@Override
		public void onStartLevelRender(RenderContext ctx) {
			beginFrame(ctx);
		}

		@Override
		public void afterSolid(RenderContext ctx) {
			render(ctx);
		}

		@Override
		public void executeOit(
			OitStage stage,
			GpuTextureView depthBoundsCulledTargetView,
			GpuTextureView[] transmittanceTargetViews
		) {
			renderOit(stage, depthBoundsCulledTargetView, transmittanceTargetViews);
		}
	}
}
