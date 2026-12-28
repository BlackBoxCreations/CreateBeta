package com.simibubi.create.content.fluids.pipes;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.state.BlockState;

public interface IAxisPipe {

	@Nullable
	static Axis getAxisOf(BlockState state) {
		if (state.getBlock() instanceof IAxisPipe) {
			return ((IAxisPipe) state.getBlock()).getAxis(state);
		}
		return null;
	}

	Axis getAxis(BlockState state);

}
