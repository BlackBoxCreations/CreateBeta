package com.simibubi.create.foundation.registry.entry;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class BlockEntry<T extends Block> extends ItemProviderEntry<Block, T> {
	public BlockEntry(T block) {
		super(BuiltInRegistries.BLOCK, block);
	}

	public BlockState getDefaultState() {
		return get().defaultBlockState();
	}

	public boolean has(BlockState state) {
		return state.is(get());
	}
}
