package com.simibubi.create.content.kinetics.millstone;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import com.simibubi.create.content.kinetics.millstone.MillstoneBlockEntity;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.Models;

public class MillstoneVisual extends SingleAxisRotatingVisual<MillstoneBlockEntity> {
	public MillstoneVisual(VisualizationContext context, MillstoneBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick, Models.chunkPartial(AllPartialModels.MILLSTONE_COG));
	}

	@Override
	public void setSectionCollector(SectionCollector sectionCollector) {
		setSectionCollector(sectionCollector, -1, 0, -1, 1, 0, 1);
	}
}
