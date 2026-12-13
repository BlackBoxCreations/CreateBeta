package com.simibubi.create.content.trains.observer;

import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.AllTrackRenders;
import com.simibubi.create.content.trains.observer.TrackObserver;
import com.simibubi.create.content.trains.observer.TrackObserverBlockEntity;
import com.simibubi.create.content.trains.track.ITrackBlock;
import com.simibubi.create.content.trains.track.TrackBlockRenderer;
import com.simibubi.create.content.trains.track.TrackTargetingBehaviour;
import com.simibubi.create.content.trains.track.TrackTargetingBehaviour.RenderedTrackOverlayType;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.ShaderLightVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visual.AbstractBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.SimpleTickableVisual;
import it.unimi.dsi.fastutil.longs.LongArraySet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class TrackObserverVisual extends AbstractBlockEntityVisual<TrackObserverBlockEntity> implements SimpleTickableVisual, ShaderLightVisual {
	private final TransformedInstance overlay;
	private @Nullable BlockPos oldTargetPos;

	public TrackObserverVisual(VisualizationContext ctx, TrackObserverBlockEntity blockEntity, float partialTick) {
		super(ctx, blockEntity, partialTick);

		overlay = ctx.instancerProvider()
			.instancer(InstanceTypes.TRANSFORMED, Models.chunkPartial(AllPartialModels.TRACK_OBSERVER_OVERLAY))
			.createInstance();

		setupVisual();
	}

	@Override
	public void setSectionCollector(SectionCollector sectionCollector) {
		if (oldTargetPos != null) {
			lightSections = sectionCollector;
			LongSet longSet = new LongArraySet();
			longSet.add(SectionPos.asLong(pos));
			longSet.add(SectionPos.asLong(oldTargetPos));
			lightSections.sections(longSet);
		} else {
			super.setSectionCollector(sectionCollector);
		}
	}

	@Override
	public void tick(Context context) {
		setupVisual();
	}

	@Override
	public void updateLight(float partialTick) {
		relight(overlay);
	}

	@Override
	protected void _delete() {
		overlay.delete();
	}

	@Override
	public void collectCrumblingInstances(Consumer<@Nullable Instance> consumer) {
		consumer.accept(overlay);
	}

	private void setupVisual() {
		TrackTargetingBehaviour<TrackObserver> target = blockEntity.edgePoint;
		BlockPos targetPosition = target.getGlobalPosition();
		Level level = blockEntity.getLevel();
		BlockState trackState = level.getBlockState(targetPosition);
		Block block = trackState.getBlock();

		if (!(block instanceof ITrackBlock trackBlock)) {
			overlay.setZeroTransform().setChanged();
			return;
		}

		if (!targetPosition.equals(oldTargetPos)) {
			oldTargetPos = targetPosition;

			overlay.setIdentityTransform().translate(targetPosition.subtract(renderOrigin()));

			TrackBlockRenderer renderer = AllTrackRenders.get(trackBlock);
			if (renderer != null) {
				RenderedTrackOverlayType type = RenderedTrackOverlayType.OBSERVER;
				renderer.prepareTrackOverlay(
					overlay,
					level,
					targetPosition,
					trackState,
					target.getTargetBezier(),
					target.getTargetDirection(),
					type
				);
			}

			overlay.setChanged();
		}
	}
}
