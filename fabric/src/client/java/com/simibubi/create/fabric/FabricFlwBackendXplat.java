package com.simibubi.create.fabric;

import dev.engine_room.flywheel.backend.FlwBackendXplat;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

public class FabricFlwBackendXplat implements FlwBackendXplat {
	@Override
	public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
		return state.getLightEmission();
	}
}
