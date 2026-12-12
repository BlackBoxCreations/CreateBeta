package com.simibubi.create.content.kinetics.simpleRelays;

import java.util.function.Consumer;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.RotatingInstance;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import com.simibubi.create.content.kinetics.simpleRelays.BracketedKineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.ICogWheel;
import com.simibubi.create.foundation.render.AllInstanceTypes;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.visual.BlockEntityVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.Models;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class BracketedKineticBlockEntityVisual {
	public static BlockEntityVisual<BracketedKineticBlockEntity> create(
		VisualizationContext context,
		BracketedKineticBlockEntity blockEntity,
		float partialTick
	) {
		if (ICogWheel.isLargeCog(blockEntity.getBlockState())) {
			return new LargeCogVisual(context, blockEntity, partialTick);
		}
		if (AllBlocks.COGWHEEL.has(blockEntity.getBlockState())) {
			return new CogVisual(context, blockEntity, partialTick, Models.chunkPartial(AllPartialModels.COGWHEEL));
		}
		return new SingleAxisRotatingVisual<>(
			context,
			blockEntity,
			partialTick,
			Models.chunkPartial(AllPartialModels.SHAFT)
		);
	}

	public static class CogVisual extends SingleAxisRotatingVisual<BracketedKineticBlockEntity> {
		public CogVisual(
			VisualizationContext context,
			BracketedKineticBlockEntity blockEntity,
			float partialTick,
			Model model
		) {
			super(context, blockEntity, partialTick, model);
		}

		@Override
		public void setSectionCollector(SectionCollector sectionCollector) {
			switch (blockState.getValue(BlockStateProperties.AXIS)) {
				case X -> setSectionCollector(sectionCollector, 0, -1, -1, 0, 1, 1);
				case Y -> setSectionCollector(sectionCollector, -1, 0, -1, 1, 0, 1);
				default -> setSectionCollector(sectionCollector, -1, -1, 0, 1, 1, 0);
			}
		}
	}

	public static class LargeCogVisual extends CogVisual {

		protected final RotatingInstance additionalShaft;

		private LargeCogVisual(
			VisualizationContext context,
			BracketedKineticBlockEntity blockEntity,
			float partialTick
		) {
			super(context, blockEntity, partialTick, Models.chunkPartial(AllPartialModels.SHAFTLESS_LARGE_COGWHEEL));

			Axis axis = KineticBlockEntityRenderer.getRotationAxisOf(blockEntity);

			additionalShaft = instancerProvider().instancer(
				AllInstanceTypes.ROTATING,
				Models.chunkPartial(AllPartialModels.COGWHEEL_SHAFT)
			).createInstance();

			additionalShaft.rotateToFace(axis).setup(blockEntity)
				.setRotationOffset(BracketedKineticBlockEntityRenderer.getShaftAngleOffset(axis, pos))
				.setPosition(getVisualPosition()).setChanged();
		}

		@Override
		public void update(float pt) {
			super.update(pt);
			additionalShaft.setup(blockEntity)
				.setRotationOffset(BracketedKineticBlockEntityRenderer.getShaftAngleOffset(rotationAxis(), pos))
				.setChanged();
		}

		@Override
		public void updateLight(float partialTick) {
			super.updateLight(partialTick);
			relight(additionalShaft);
		}

		@Override
		protected void _delete() {
			super._delete();
			additionalShaft.delete();
		}

		@Override
		public void collectCrumblingInstances(Consumer<Instance> consumer) {
			super.collectCrumblingInstances(consumer);
			consumer.accept(additionalShaft);
		}
	}
}
