package com.simibubi.create.content.contraptions.render;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import org.apache.commons.lang3.tuple.MutablePair;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.api.behaviour.movement.MovementRenderBehaviour;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.ClientContraption.RenderedBlocks;
import com.simibubi.create.foundation.utility.worldWrappers.WrappedBlockAndTintGetter;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;

import dev.engine_room.flywheel.api.task.Plan;
import dev.engine_room.flywheel.api.visual.BlockEntityVisual;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visual.ShaderLightVisual;
import dev.engine_room.flywheel.api.visual.TickableVisual;
import dev.engine_room.flywheel.api.visualization.BlockEntityVisualizer;
import dev.engine_room.flywheel.api.visualization.VisualEmbedding;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.api.visualization.VisualizerRegistry;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.model.ModelUtil;
import dev.engine_room.flywheel.lib.model.baked.BlockModelBuilder;
import dev.engine_room.flywheel.lib.task.ForEachPlan;
import dev.engine_room.flywheel.lib.task.NestedPlan;
import dev.engine_room.flywheel.lib.task.PlanMap;
import dev.engine_room.flywheel.lib.task.RunnablePlan;
import dev.engine_room.flywheel.lib.visual.AbstractEntityVisual;
import it.unimi.dsi.fastutil.longs.LongArraySet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

public class ContraptionVisual<E extends AbstractContraptionEntity> extends AbstractEntityVisual<E> implements DynamicVisual, TickableVisual, ShaderLightVisual {
	protected static final int DEFAULT_LIGHT_PADDING = 1;

	protected final VisualEmbedding embedding;
	protected final List<BlockEntityVisual<?>> children = new ArrayList<>();
	protected final List<ActorVisual> actors = new ArrayList<>();
	protected final PlanMap<DynamicVisual, DynamicVisual.Context> dynamicVisuals = new PlanMap<>();
	protected final PlanMap<TickableVisual, TickableVisual.Context> tickableVisuals = new PlanMap<>();
	protected @Nullable TransformedInstance structure;
	protected SectionCollector sectionCollector;
	protected long minSection, maxSection;
	/// The number of blocks around the contraption's bounding box to include when capturing sections for shader light.
	protected int lightPaddingBlocks = DEFAULT_LIGHT_PADDING;

	protected int lastStructureVersion;
	protected int lastVersionChildren;

	private final PoseStack contraptionMatrix = new PoseStack();

	public ContraptionVisual(VisualizationContext ctx, E entity, float partialTick) {
		super(ctx, entity, partialTick);
		embedding = ctx.createEmbedding(Vec3i.ZERO);

		setEmbeddingMatrices(partialTick);

		Contraption contraption = entity.getContraption();
		if (contraption == null) {
			return;
		}

		var clientContraption = getOrCreateClientContraptionLazy(contraption);

		setupStructure(clientContraption);
		setupChildren(contraption, clientContraption, partialTick);
	}

	private void setupStructure(ClientContraption clientContraption) {
		var renderLevel = clientContraption.getRenderLevel();

		RenderedBlocks blocks = clientContraption.getRenderedBlocks();
		BlockAndTintGetter modelWorld = new WrappedBlockAndTintGetter(renderLevel) {
			@Override
			public BlockState getBlockState(BlockPos pos) {
				return blocks.lookup().apply(pos);
			}
		};

		var model = new BlockModelBuilder(modelWorld, blocks.positions()).materialFunc(ModelUtil::getChunkMaterial)
			.build();

		var instancer = embedding.instancerProvider().instancer(InstanceTypes.TRANSFORMED, model);

		if (structure == null) {
			structure = instancer.createInstance();
		} else {
			instancer.stealInstance(structure);
		}

		structure.setChanged();

		lastStructureVersion = clientContraption.structureVersion();
	}

	@SuppressWarnings("unchecked")
	public ClientContraption getOrCreateClientContraptionLazy(Contraption contraption) {
		AtomicReference<@Nullable ClientContraption> clientContraption = (AtomicReference<ClientContraption>) contraption.clientContraption;
		var out = clientContraption.getAcquire();
		if (out == null) {
			clientContraption.compareAndExchangeRelease(null, createClientContraption(contraption));

			out = clientContraption.getAcquire();
		}
		return out;
	}

	protected ClientContraption createClientContraption(Contraption contraption) {
		return new ClientContraption(contraption);
	}

	private void setupChildren(Contraption contraption, ClientContraption clientContraption, float partialTick) {
		children.forEach(BlockEntityVisual::delete);
		children.clear();
		dynamicVisuals.clear();
		tickableVisuals.clear();
		for (BlockEntity be : clientContraption.renderedBlockEntityView) {
			setupVisualizer(be, partialTick);
		}

		var renderLevel = clientContraption.getRenderLevel();

		actors.forEach(ActorVisual::delete);
		actors.clear();
		for (var actor : contraption.getActors()) {
			setupActor(actor, renderLevel);
		}

		lastVersionChildren = clientContraption.childrenVersion();
	}

	@SuppressWarnings("unchecked")
	protected <T extends BlockEntity> void setupVisualizer(T be, float partialTicks) {
		BlockEntityVisualizer<? super T> visualizer = (BlockEntityVisualizer<? super T>) VisualizerRegistry.getVisualizer(
			be.getType());
		if (visualizer == null) {
			return;
		}

		BlockEntityVisual<? super T> visual = visualizer.createVisual(embedding, be, partialTicks);

		children.add(visual);

		if (visual instanceof DynamicVisual dynamic) {
			dynamicVisuals.add(dynamic, dynamic.planFrame());
		}

		if (visual instanceof TickableVisual tickable) {
			tickableVisuals.add(tickable, tickable.planTick());
		}
	}

	protected void setupActor(
		MutablePair<StructureTemplate.StructureBlockInfo, @Nullable MovementContext> actor,
		VirtualRenderWorld renderLevel
	) {
		MovementContext context = actor.getRight();
		if (context == null) {
			return;
		}
		if (context.world == null) {
			context.world = level;
		}

		StructureTemplate.StructureBlockInfo blockInfo = actor.getLeft();

		MovementBehaviour movementBehaviour = MovementBehaviour.REGISTRY.get(blockInfo.state());
		if (movementBehaviour == null || movementBehaviour.attachRender == null) {
			return;
		}
		MovementRenderBehaviour render = (MovementRenderBehaviour) movementBehaviour.attachRender;
		var visual = render.createVisual(embedding, renderLevel, context);

		if (visual == null) {
			return;
		}

		actors.add(visual);
	}

	@Override
	public Plan<TickableVisual.Context> planTick() {
		return NestedPlan.of(ForEachPlan.of(() -> actors, ActorVisual::tick), tickableVisuals);
	}

	@Override
	public Plan<DynamicVisual.Context> planFrame() {
		return RunnablePlan.of(this::beginFrame)
			.then(NestedPlan.of(ForEachPlan.of(() -> actors, ActorVisual::beginFrame), dynamicVisuals));
	}

	protected void beginFrame(DynamicVisual.Context context) {
		var partialTick = context.partialTick();
		setEmbeddingMatrices(partialTick);

		checkAndUpdateLightSections();

		var contraption = entity.getContraption();
		if (contraption == null) {
			return;
		}

		var clientContraption = getOrCreateClientContraptionLazy(contraption);
		boolean firstSetup = structure == null;
		if (firstSetup || lastStructureVersion != clientContraption.structureVersion()) {
			setupStructure(clientContraption);
		}

		if (firstSetup || lastVersionChildren != clientContraption.childrenVersion()) {
			setupChildren(contraption, clientContraption, partialTick);
		}
	}

	private void setEmbeddingMatrices(float partialTick) {
		var origin = renderOrigin();
		double x;
		double y;
		double z;
		if (entity.isPrevPosInvalid()) {
			x = entity.getX() - origin.getX();
			y = entity.getY() - origin.getY();
			z = entity.getZ() - origin.getZ();

		} else {
			x = Mth.lerp(partialTick, entity.xo, entity.getX()) - origin.getX();
			y = Mth.lerp(partialTick, entity.yo, entity.getY()) - origin.getY();
			z = Mth.lerp(partialTick, entity.zo, entity.getZ()) - origin.getZ();
		}

		contraptionMatrix.setIdentity();
		contraptionMatrix.translate(x, y, z);
		transform(contraptionMatrix, partialTick);

		embedding.transforms(contraptionMatrix.last().pose(), contraptionMatrix.last().normal());
	}

	public void transform(PoseStack contraptionMatrix, float partialTick) {
	}

	@Override
	public void setSectionCollector(SectionCollector collector) {
		sectionCollector = collector;
		checkAndUpdateLightSections();
	}

	private void checkAndUpdateLightSections() {
		var boundingBox = entity.getBoundingBox();

		var minSectionX = SectionPos.posToSectionCoord(Mth.floor(boundingBox.minX) - lightPaddingBlocks);
		var minSectionY = SectionPos.posToSectionCoord(Mth.floor(boundingBox.minY) - lightPaddingBlocks);
		var minSectionZ = SectionPos.posToSectionCoord(Mth.floor(boundingBox.minZ) - lightPaddingBlocks);
		int maxSectionX = SectionPos.posToSectionCoord(Mth.ceil(boundingBox.maxX) + lightPaddingBlocks);
		int maxSectionY = SectionPos.posToSectionCoord(Mth.ceil(boundingBox.maxY) + lightPaddingBlocks);
		int maxSectionZ = SectionPos.posToSectionCoord(Mth.ceil(boundingBox.maxZ) + lightPaddingBlocks);

		if (minSection == SectionPos.asLong(minSectionX, minSectionY, minSectionZ) && maxSection == SectionPos.asLong(maxSectionX,
			maxSectionY,
			maxSectionZ
		)) {
			return;
		}

		minSection = SectionPos.asLong(minSectionX, minSectionY, minSectionZ);
		maxSection = SectionPos.asLong(maxSectionX, maxSectionY, maxSectionZ);

		LongSet longSet = new LongArraySet();

		for (int x = minSectionX; x <= maxSectionX; x++) {
			for (int y = minSectionY; y <= maxSectionY; y++) {
				for (int z = minSectionZ; z <= maxSectionZ; z++) {
					longSet.add(SectionPos.asLong(x, y, z));
				}
			}
		}

		sectionCollector.sections(longSet);
	}

	@Override
	protected void _delete() {
		children.forEach(BlockEntityVisual::delete);

		actors.forEach(ActorVisual::delete);

		if (structure != null) {
			structure.delete();
		}

		embedding.delete();
	}
}
