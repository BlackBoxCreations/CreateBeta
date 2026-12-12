package com.simibubi.create.content.contraptions.bearing;

import java.util.function.Consumer;

import org.joml.Quaternionf;
import org.joml.Vector3fc;

import com.mojang.math.Axis;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.contraptions.bearing.IBearingBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.OrientedRotatingVisual;
import com.simibubi.create.content.kinetics.base.Radians;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.OrientedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class BearingVisual<B extends KineticBlockEntity & IBearingBlockEntity> extends OrientedRotatingVisual<B> implements SimpleDynamicVisual {
	final OrientedInstance topInstance;

	final Vector3fc rotationAxis;
	final Quaternionf blockOrientation;

	public BearingVisual(VisualizationContext context, B blockEntity, float partialTick) {
		super(
			context,
			blockEntity,
			partialTick,
			Direction.SOUTH,
			blockEntity.getBlockState().getValue(BlockStateProperties.FACING).getOpposite(),
			Models.chunkPartial(AllPartialModels.SHAFT_HALF)
		);

		Direction facing = blockState.getValue(BlockStateProperties.FACING);
		rotationAxis = rotationAxis().getPositive().getUnitVec3f();

		blockOrientation = getBlockStateOrientation(facing);

		PartialModel top =
			blockEntity.isWoodenTop() ? AllPartialModels.BEARING_TOP_WOODEN : AllPartialModels.BEARING_TOP;

		topInstance = instancerProvider().instancer(InstanceTypes.ORIENTED, Models.chunkPartial(top)).createInstance();

		topInstance.position(getVisualPosition()).rotation(blockOrientation).setChanged();
	}

	@Override
	public void setSectionCollector(SectionCollector sectionCollector) {
		switch (blockState.getValue(BlockStateProperties.FACING).getAxis()) {
			case X -> setSectionCollector(sectionCollector, 0, -1, -1, 0, 1, 1);
			case Y -> setSectionCollector(sectionCollector, -1, 0, -1, 1, 0, 1);
			case Z -> setSectionCollector(sectionCollector, -1, -1, 0, 1, 1, 0);
		}
	}

	@Override
	public void beginFrame(DynamicVisual.Context ctx) {
		float interpolatedAngle = blockEntity.getInterpolatedAngle(ctx.partialTick() - 1);
		topInstance.rotation(rotationAxis, Mth.DEG_TO_RAD * interpolatedAngle).rotate(blockOrientation).setChanged();
	}

	@Override
	public void updateLight(float partialTick) {
		super.updateLight(partialTick);
		relight(topInstance);
	}

	@Override
	protected void _delete() {
		super._delete();
		topInstance.delete();
	}

	static Quaternionf getBlockStateOrientation(Direction facing) {
		if (facing.getAxis().isHorizontal()) {
			return Axis.YP.rotation(Radians.horizontal(facing.getOpposite()))
				.mul(Axis.XP.rotation(Radians.negatedVerticalPlus90(facing)));
		}
		return Axis.XP.rotation(Radians.negatedVerticalPlus90(facing));
	}

	@Override
	public void collectCrumblingInstances(Consumer<Instance> consumer) {
		super.collectCrumblingInstances(consumer);
		consumer.accept(topInstance);
	}
}
