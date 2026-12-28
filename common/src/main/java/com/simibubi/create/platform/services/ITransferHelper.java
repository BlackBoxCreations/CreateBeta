package com.simibubi.create.platform.services;

import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.infrastructure.fluids.FluidInventory;
import com.simibubi.create.infrastructure.fluids.FluidItemInventory;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Connects Create's inventories to the loader's item and fluid transfer API, both ways: foreign storages are seen as
 * a {@link Container} or {@link FluidInventory}, and Create's own block entities are offered to other mods.
 * <p>
 * Every lookup returns {@code null} when the loader has no such API, so callers fall back to vanilla containers.
 */
public interface ITransferHelper {
	@Nullable Supplier<@Nullable Container> getCacheInventory(
		ServerLevel world,
		BlockPos pos,
		Direction direction,
		@Nullable BiPredicate<@Nullable BlockEntity, Direction> filter
	);

	@Nullable Container getInventory(
		Level world,
		BlockPos pos,
		@Nullable BlockState state,
		@Nullable BlockEntity blockEntity,
		@Nullable Direction direction
	);

	boolean hasFluidInventory(
		Level world,
		BlockPos pos,
		@Nullable BlockState state,
		@Nullable BlockEntity blockEntity,
		@Nullable Direction direction
	);

	@Nullable Supplier<@Nullable FluidInventory> getCacheFluidInventory(ServerLevel world, BlockPos pos, Direction direction);

	@Nullable FluidInventory getFluidInventory(
		Level world,
		BlockPos pos,
		@Nullable BlockState state,
		@Nullable BlockEntity blockEntity,
		@Nullable Direction direction
	);

	boolean hasFluidInventory(ItemStack stack);

	@Nullable FluidItemInventory getFluidInventory(ItemStack stack);

	/**
	 * Offers one inventory per block entity to other mods, the same on every side.
	 */
	<T extends SmartBlockEntity> void registerItemSide(BlockEntityType<T> type, Function<T, @Nullable Container> factory);

	/**
	 * Offers an inventory that depends on the side it is reached from.
	 */
	<T extends SmartBlockEntity> void registerItemSide(
		BlockEntityType<T> type,
		BiFunction<T, @Nullable Direction, @Nullable Container> factory
	);

	<T extends SmartBlockEntity> void registerFluidSide(BlockEntityType<T> type, Function<T, @Nullable FluidInventory> factory);

	/**
	 * Drops whatever the block entity keeps cached for other mods, for when its inventory object is replaced.
	 */
	void resetCache(SmartBlockEntity blockEntity);
}
