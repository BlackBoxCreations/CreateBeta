package com.simibubi.create.foundation.registry.entry;

import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A registered block entity type, with shortcuts for making one and for finding one of this type in a level.
 */
public class BlockEntityEntry<T extends BlockEntity> extends RegistryEntry<BlockEntityType<?>, BlockEntityType<T>> {
	public BlockEntityEntry(BlockEntityType<T> type) {
		super(BuiltInRegistries.BLOCK_ENTITY_TYPE, type);
	}

	public T create(BlockPos pos, BlockState state) {
		return get().create(pos, state);
	}

	public boolean is(BlockEntity blockEntity) {
		return blockEntity != null && blockEntity.getType() == get();
	}

	@SuppressWarnings("unchecked")
	public Optional<T> get(BlockGetter level, BlockPos pos) {
		BlockEntity blockEntity = level.getBlockEntity(pos);
		return is(blockEntity) ? Optional.of((T) blockEntity) : Optional.empty();
	}
}
