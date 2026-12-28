package com.simibubi.create.content.contraptions.actors.harvester;

import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.contraptions.actors.harvester.HarvesterBlock;
import com.simibubi.create.content.contraptions.actors.harvester.HarvesterBlockEntity;
import com.simibubi.create.content.kinetics.base.Radians;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.ShaderLightVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.OrientedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visual.AbstractBlockEntityVisual;

public class HarvesterVisual extends AbstractBlockEntityVisual<HarvesterBlockEntity> implements ShaderLightVisual {
	private final OrientedInstance harvester;

	public HarvesterVisual(VisualizationContext ctx, HarvesterBlockEntity blockEntity, float partialTick) {
		super(ctx, blockEntity, partialTick);
		harvester = instancerProvider().instancer(
			InstanceTypes.ORIENTED,
			Models.chunkPartial(AllPartialModels.HARVESTER_BLADE)
		).createInstance().position(getVisualPosition());
		float yRadians = Radians.horizontal(blockState.getValue(HarvesterBlock.FACING));
		if (yRadians != 0) {
			harvester.rotationY(yRadians);
		}
		harvester.setChanged();
	}

	@Override
	public void collectCrumblingInstances(Consumer<@Nullable Instance> consumer) {
		consumer.accept(harvester);
	}

	@Override
	public void updateLight(float partialTick) {
		relight(harvester);
	}

	@Override
	protected void _delete() {
		harvester.delete();
	}
}
