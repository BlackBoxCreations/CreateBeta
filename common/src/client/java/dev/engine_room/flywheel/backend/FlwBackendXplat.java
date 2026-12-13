package dev.engine_room.flywheel.backend;

import com.simibubi.create.platform.Services;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

public interface FlwBackendXplat {
	FlwBackendXplat INSTANCE = Services.load(FlwBackendXplat.class);

	/**
	 * The light a block gives off, asking the loader where it lets the light depend on the block's position.
	 */
	int getLightEmission(BlockState state, BlockGetter level, BlockPos pos);
}
