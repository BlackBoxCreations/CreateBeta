package dev.engine_room.flywheel.backend;

import com.simibubi.create.platform.Services;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

public interface FlwBackendXplat {
	FlwBackendXplat INSTANCE = Services.load(FlwBackendXplat.class);

	int getLightEmission(BlockState state, BlockGetter level, BlockPos pos);
}
