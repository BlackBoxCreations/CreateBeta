package com.simibubi.create.content.contraptions.actors.roller;

import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.contraptions.actors.roller.RollerBlock;
import com.simibubi.create.content.contraptions.actors.roller.RollerBlockEntity;
import com.simibubi.create.content.kinetics.base.Radians;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.instance.InstancerProvider;
import dev.engine_room.flywheel.api.visual.ShaderLightVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.OrientedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visual.AbstractBlockEntityVisual;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;

public class RollerVisual extends AbstractBlockEntityVisual<RollerBlockEntity> implements ShaderLightVisual {
	private final OrientedInstance frame;
	private final OrientedInstance wheel;

	public RollerVisual(VisualizationContext ctx, RollerBlockEntity blockEntity, float partialTick) {
		super(ctx, blockEntity, partialTick);
		InstancerProvider instancerProvider = instancerProvider();
		Direction facing = blockState.getValue(RollerBlock.FACING);
		float wheelRadians = Radians.horizontal(facing);
		float frameRadians = Radians.horizontalPlus180(facing);
		float x = visualPos.getX();
		float y = visualPos.getY();
		float z = visualPos.getZ();
		frame = instancerProvider.instancer(InstanceTypes.ORIENTED, Models.chunkPartial(AllPartialModels.ROLLER_FRAME))
			.createInstance().position(x, y, z).rotateY(frameRadians);
		frame.setChanged();
		Vec3i vec = facing.getUnitVec3i();
		x = x + vec.getX() * 0.5625f;
		y = y - 0.75f;
		z = z + vec.getZ() * 0.5625f;
		wheel = instancerProvider.instancer(InstanceTypes.ORIENTED, Models.chunkPartial(AllPartialModels.ROLLER_WHEEL))
			.createInstance().position(x, y, z).rotateY(wheelRadians).rotateY(Radians.DEG_90);
		wheel.setChanged();
	}

	@Override
	public void setSectionCollector(SectionCollector sectionCollector) {
		switch (blockState.getValue(RollerBlock.FACING)) {
			case NORTH -> setSectionCollector(sectionCollector, 0, -1, -1, 0, 0, 0);
			case SOUTH -> setSectionCollector(sectionCollector, 0, -1, 0, 0, 0, 1);
			case WEST -> setSectionCollector(sectionCollector, -1, -1, 0, 0, 0, 0);
			case EAST -> setSectionCollector(sectionCollector, 0, -1, 0, 1, 0, 0);
		}
	}

	@Override
	public void collectCrumblingInstances(Consumer<@Nullable Instance> consumer) {
		consumer.accept(frame);
		consumer.accept(wheel);
	}

	@Override
	public void updateLight(float partialTick) {
		relight(frame, wheel);
	}

	@Override
	protected void _delete() {
		frame.delete();
		wheel.delete();
	}
}
