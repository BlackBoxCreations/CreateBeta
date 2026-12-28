package com.simibubi.create.content.equipment.bell;

import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.content.equipment.bell.AbstractBellBlockEntity;
import com.simibubi.create.content.kinetics.base.Radians;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.visual.ShaderLightVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visual.AbstractBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.state.properties.BellAttachType;

public class BellVisual<T extends AbstractBellBlockEntity> extends AbstractBlockEntityVisual<T> implements SimpleDynamicVisual, ShaderLightVisual {
	private final TransformedInstance bell;
	private final float yRadians;

	public BellVisual(VisualizationContext ctx, T blockEntity, float partialTick, Model model) {
		super(ctx, blockEntity, partialTick);
		bell = instancerProvider().instancer(InstanceTypes.TRANSFORMED, model).createInstance();
		Direction facing = blockState.getValue(BellBlock.FACING);
		BellAttachType attachment = blockState.getValue(BellBlock.ATTACHMENT);
		if (attachment == BellAttachType.SINGLE_WALL || attachment == BellAttachType.DOUBLE_WALL) {
			yRadians = Radians.horizontalPlus90(facing);
		} else {
			yRadians = Radians.horizontal(facing);
		}
		transformModels(partialTick);
	}

	private void transformModels(float partialTick) {
		bell.setIdentityTransform().translate(getVisualPosition());
		if (blockEntity.isRinging) {
			bell.rotateCentered(
				BellRenderer.getSwingAngle(blockEntity.ringingTicks + partialTick),
				blockEntity.ringDirection.getCounterClockWise()
			);
		}
		if (yRadians != 0) {
			bell.rotateYCentered(yRadians);
		}
		bell.setChanged();
	}

	public static <T extends AbstractBellBlockEntity> SimpleBlockEntityVisualizer.Factory<T> of(PartialModel partial) {
		return (context, blockEntity, partialTick) -> new BellVisual<>(
			context,
			blockEntity,
			partialTick,
			Models.chunkPartial(partial)
		);
	}

	@Override
	public void beginFrame(Context ctx) {
		if (blockEntity.isRinging) {
			transformModels(ctx.partialTick());
		}
	}

	@Override
	public void collectCrumblingInstances(Consumer<@Nullable Instance> consumer) {
		consumer.accept(bell);
	}

	@Override
	public void updateLight(float partialTick) {
		relight(bell);
	}

	@Override
	protected void _delete() {
		bell.delete();
	}
}
