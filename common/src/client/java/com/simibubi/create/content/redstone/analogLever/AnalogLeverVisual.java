package com.simibubi.create.content.redstone.analogLever;

import java.util.function.Consumer;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.Radians;
import com.simibubi.create.content.redstone.analogLever.AnalogLeverBlock;
import com.simibubi.create.content.redstone.analogLever.AnalogLeverBlockEntity;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.transform.Rotate;
import dev.engine_room.flywheel.lib.transform.Translate;
import dev.engine_room.flywheel.lib.visual.AbstractBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import net.createmod.catnip.theme.Color;
import net.minecraft.world.level.block.state.properties.AttachFace;

public class AnalogLeverVisual extends AbstractBlockEntityVisual<AnalogLeverBlockEntity> implements SimpleDynamicVisual {

	protected final TransformedInstance handle;
	protected final TransformedInstance indicator;

	final float rX;
	final float rY;

	public AnalogLeverVisual(VisualizationContext context, AnalogLeverBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick);

		handle = instancerProvider().instancer(
			InstanceTypes.TRANSFORMED,
			Models.chunkPartial(AllPartialModels.ANALOG_LEVER_HANDLE)
		).createInstance();
		indicator = instancerProvider().instancer(
			InstanceTypes.TRANSFORMED,
			Models.partial(AllPartialModels.ANALOG_LEVER_INDICATOR)
		).createInstance();

		AttachFace face = blockState.getValue(AnalogLeverBlock.FACE);
		rX = face == AttachFace.FLOOR ? 0 : face == AttachFace.WALL ? Radians.DEG_90 : Radians.DEG_180;
		rY = Radians.horizontal(blockState.getValue(AnalogLeverBlock.FACING));

		transform(indicator.setIdentityTransform());

		animateLever(partialTick);
	}

	@Override
	public void beginFrame(DynamicVisual.Context ctx) {
		if (!blockEntity.clientState.settled()) {
			animateLever(ctx.partialTick());
		}
	}

	protected void animateLever(float pt) {
		float state = blockEntity.clientState.getValue(pt);

		float level = state / 15.0f;
		indicator.colorRgb(Color.mixColors(0x2C0300, 0xCD0000, level));
		indicator.setChanged();

		float xRadians = level * Radians.DEG_90;

		transform(handle.setIdentityTransform()).translate(1 / 2.0f, 1 / 16.0f, 1 / 2.0f).rotateX(xRadians)
			.translate(-1 / 2.0f, -1 / 16.0f, -1 / 2.0f).setChanged();
	}

	@Override
	protected void _delete() {
		handle.delete();
		indicator.delete();
	}

	@Override
	public void updateLight(float partialTick) {
		relight(handle, indicator);
	}

	private <T extends Translate<T> & Rotate<T>> T transform(T msr) {
		return msr.translate(getVisualPosition()).center().rotateY(rY).rotateX(rX).uncenter();
	}

	@Override
	public void collectCrumblingInstances(Consumer<Instance> consumer) {
		consumer.accept(handle);
		consumer.accept(indicator);
	}
}
