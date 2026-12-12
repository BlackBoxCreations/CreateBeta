package com.simibubi.create.content.trains.signal;

import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.AllTrackRenders;
import com.simibubi.create.content.trains.signal.SignalBlockEntity;
import com.simibubi.create.content.trains.signal.SignalBlockEntity.OverlayState;
import com.simibubi.create.content.trains.signal.SignalBlockEntity.SignalState;
import com.simibubi.create.content.trains.signal.SignalBoundary;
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
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visual.AbstractBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.SimpleTickableVisual;
import it.unimi.dsi.fastutil.longs.LongArraySet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class SignalVisual extends AbstractBlockEntityVisual<SignalBlockEntity> implements SimpleTickableVisual, ShaderLightVisual {
	private final TransformedInstance signalLight;
	private final TransformedInstance signalOverlay;

	private boolean previousIsRedLight;
	private @Nullable OverlayState previousOverlayState;

	public SignalVisual(VisualizationContext ctx, SignalBlockEntity blockEntity, float partialTick) {
		super(ctx, blockEntity, partialTick);

		signalLight = ctx.instancerProvider()
			.instancer(InstanceTypes.TRANSFORMED, Models.partial(AllPartialModels.SIGNAL_OFF)).createInstance();

		signalOverlay = ctx.instancerProvider()
			.instancer(InstanceTypes.TRANSFORMED, Models.chunkPartial(AllPartialModels.TRACK_SIGNAL_OVERLAY))
			.createInstance();

		setupVisual();
	}

	@Override
	public void setSectionCollector(SectionCollector sectionCollector) {
		if (previousOverlayState != null) {
			lightSections = sectionCollector;
			LongSet longSet = new LongArraySet();
			longSet.add(SectionPos.asLong(pos));
			longSet.add(SectionPos.asLong(blockEntity.edgePoint.getGlobalPosition()));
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
		relight(signalLight, signalOverlay);
	}

	@Override
	protected void _delete() {
		signalLight.delete();
		signalOverlay.delete();
	}

	@Override
	public void collectCrumblingInstances(Consumer<@Nullable Instance> consumer) {
		consumer.accept(signalLight);
	}

	private void setupVisual() {
		SignalState signalState = blockEntity.getState();

		float renderTime = AnimationTickHolder.getRenderTime(blockEntity.getLevel());
		boolean isRedLight = signalState.isRedLight(renderTime);

		if (isRedLight != previousIsRedLight) {
			PartialModel partial = isRedLight ? AllPartialModels.SIGNAL_ON : AllPartialModels.SIGNAL_OFF;
			instancerProvider().instancer(InstanceTypes.TRANSFORMED, Models.partial(partial))
				.stealInstance(signalLight);
		}

		signalLight.setIdentityTransform().translate(getVisualPosition());

		if (isRedLight) {
			signalLight.light(LightCoordsUtil.MAX_SMOOTH_LIGHT_LEVEL);
		}

		signalLight.setChanged();

		previousIsRedLight = isRedLight;

		OverlayState overlayState = blockEntity.getOverlay();

		TrackTargetingBehaviour<SignalBoundary> target = blockEntity.edgePoint;
		BlockPos targetPosition = target.getGlobalPosition();
		Level level = blockEntity.getLevel();
		BlockState trackState = level.getBlockState(targetPosition);
		Block block = trackState.getBlock();

		if (!(block instanceof ITrackBlock trackBlock) || overlayState == OverlayState.SKIP) {
			previousOverlayState = null;
			signalOverlay.setZeroTransform().setChanged();
			return;
		}

		if (overlayState != previousOverlayState) {
			previousOverlayState = overlayState;

			PartialModel partial;
			RenderedTrackOverlayType type;
			if (overlayState == OverlayState.DUAL) {
				type = RenderedTrackOverlayType.DUAL_SIGNAL;
				partial = AllPartialModels.TRACK_SIGNAL_DUAL_OVERLAY;
			} else {
				type = RenderedTrackOverlayType.SIGNAL;
				partial = AllPartialModels.TRACK_SIGNAL_OVERLAY;
			}

			instancerProvider().instancer(InstanceTypes.TRANSFORMED, Models.chunkPartial(partial))
				.stealInstance(signalOverlay);

			signalOverlay.setIdentityTransform().translate(targetPosition.subtract(renderOrigin()));

			TrackBlockRenderer renderer = AllTrackRenders.get(trackBlock);
			if (renderer != null) {
				renderer.prepareTrackOverlay(
					signalOverlay,
					level,
					targetPosition,
					trackState,
					target.getTargetBezier(),
					target.getTargetDirection(),
					type
				);
			}

			signalOverlay.setChanged();
		}
	}
}
