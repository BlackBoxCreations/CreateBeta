package com.simibubi.create.content.redstone.diodes;

import static com.simibubi.create.content.redstone.diodes.BrassDiodeBlock.POWERING;

import com.simibubi.create.AllBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class PulseExtenderBlockEntity extends BrassDiodeBlockEntity {

	public PulseExtenderBlockEntity(BlockPos pos, BlockState state) {
		super(AllBlockEntityTypes.PULSE_EXTENDER.get(), pos, state);
	}

	@Override
	protected void updateState(boolean powered, boolean powering, boolean atMax, boolean atMin) {
		if (atMin && !powered) {
			return;
		}
		if (atMin || powered) {
			level.setBlockAndUpdate(worldPosition, getBlockState().setValue(POWERING, true));
			state = maxState.getValue();
			return;
		}

		if (state == 1 && powering && !level.isClientSide()) {
			level.setBlockAndUpdate(worldPosition, getBlockState().setValue(POWERING, false));
		}

		state--;
	}
}
