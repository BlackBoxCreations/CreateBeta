package com.simibubi.create.content.kinetics.turntable;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import com.simibubi.create.content.kinetics.turntable.TurntableBlockEntity;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.Models;

public class TurntableVisual extends SingleAxisRotatingVisual<TurntableBlockEntity> {
	public TurntableVisual(VisualizationContext context, TurntableBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick, Models.chunkPartial(AllPartialModels.TURNTABLE));
	}

	@Override
	public void setSectionCollector(SectionCollector sectionCollector) {
		setSectionCollector(sectionCollector, -1, 0, -1, 1, 0, 1);
	}
}
