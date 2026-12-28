package com.simibubi.create.content.kinetics.crusher;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelBlockEntity;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.Models;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class CrushingWheelVisual extends SingleAxisRotatingVisual<CrushingWheelBlockEntity> {
	public CrushingWheelVisual(VisualizationContext context, CrushingWheelBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick, Models.chunkPartial(AllPartialModels.CRUSHING_WHEEL));
	}

	@Override
	public void setSectionCollector(SectionCollector sectionCollector) {
		switch (blockState.getValue(BlockStateProperties.AXIS)) {
			case X -> setSectionCollector(sectionCollector, 0, -1, -1, 0, 1, 1);
			case Y -> setSectionCollector(sectionCollector, -1, 0, -1, 1, 0, 1);
			case Z -> setSectionCollector(sectionCollector, -1, -1, 0, 1, 1, 0);
		}
	}
}
