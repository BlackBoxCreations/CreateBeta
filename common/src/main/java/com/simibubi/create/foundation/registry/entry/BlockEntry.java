package com.simibubi.create.foundation.registry.entry;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A registered block. {@link #has(BlockState)} is the usual way to ask whether a state belongs to it.
 */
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
