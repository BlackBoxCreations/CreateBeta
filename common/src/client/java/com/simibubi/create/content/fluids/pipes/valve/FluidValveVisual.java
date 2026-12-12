package com.simibubi.create.content.fluids.pipes.valve;

import java.util.function.Consumer;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.fluids.pipes.valve.FluidValveBlock;
import com.simibubi.create.content.fluids.pipes.valve.FluidValveBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.Radians;
import com.simibubi.create.content.kinetics.base.ShaftVisual;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;

public class FluidValveVisual extends ShaftVisual<FluidValveBlockEntity> implements SimpleDynamicVisual {

	protected TransformedInstance pointer;
	protected boolean settled;

	protected final double xRadians;
	protected final double yRadians;
	protected final int pointerRotationOffset;

	public FluidValveVisual(VisualizationContext dispatcher, FluidValveBlockEntity blockEntity, float partialTick) {
		super(dispatcher, blockEntity, partialTick);

		Direction facing = blockState.getValue(FluidValveBlock.FACING);

		yRadians = Radians.horizontal(facing);
		xRadians = facing == Direction.UP ? 0 : facing == Direction.DOWN ? Radians.DEG_180 : Radians.DEG_90;

		Axis pipeAxis = FluidValveBlock.getPipeAxis(blockState);
		Axis shaftAxis = KineticBlockEntityRenderer.getRotationAxisOf(blockEntity);

		boolean twist = pipeAxis.isHorizontal() && shaftAxis == Axis.X || pipeAxis.isVertical();
		pointerRotationOffset = twist ? 90 : 0;
		settled = false;

		pointer = instancerProvider().instancer(
			InstanceTypes.TRANSFORMED,
			Models.chunkPartial(AllPartialModels.FLUID_VALVE_POINTER)
		).createInstance();

		transformPointer(partialTick);
	}

	@Override
	public void beginFrame(DynamicVisual.Context ctx) {
		if (blockEntity.pointer.settled() && settled) {
			return;
		}

		transformPointer(ctx.partialTick());
	}

	private void transformPointer(float partialTick) {
		float value = blockEntity.pointer.getValue(partialTick);
		float pointerRotation = Mth.lerp(value, 0, -90);
		settled = (value == 0 || value == 1) && blockEntity.pointer.settled();

		pointer.setIdentityTransform().translate(getVisualPosition()).center().rotateY((float) yRadians)
			.rotateX((float) xRadians).rotateYDegrees(pointerRotationOffset + pointerRotation).uncenter().setChanged();
	}

	@Override
	public void updateLight(float partialTick) {
		super.updateLight(partialTick);
		relight(pointer);
	}

	@Override
	protected void _delete() {
		super._delete();
		pointer.delete();
	}

	@Override
	public void collectCrumblingInstances(Consumer<Instance> consumer) {
		super.collectCrumblingInstances(consumer);
		consumer.accept(pointer);
	}
}
