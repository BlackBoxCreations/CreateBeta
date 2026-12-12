package com.simibubi.create.fabric;

import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;

import com.google.common.collect.MapMaker;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CachedDirectionInventoryBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CachedFluidInventoryBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CachedInventoryBehaviour;
import com.simibubi.create.infrastructure.fluids.FluidInventory;
import com.simibubi.create.infrastructure.fluids.FluidItemInventory;
import com.simibubi.create.infrastructure.transfer.FluidInventoryWrapper;
import com.simibubi.create.infrastructure.transfer.FluidItemContext;
import com.simibubi.create.infrastructure.transfer.FluidItemInventoryWrapper;
import com.simibubi.create.infrastructure.transfer.InventoryWrapper;
import com.simibubi.create.platform.services.ITransferHelper;

import net.fabricmc.fabric.api.lookup.v1.block.BlockApiCache;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.loader.api.FabricLoader;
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
 * Item and fluid transfer through Fabric API's Transfer API, when that module is installed.
 */
public class FabricTransferHelper implements ITransferHelper {
	private static final boolean DISABLE = !FabricLoader.getInstance().isModLoaded("fabric-transfer-api-v1");
	private static final Map<Storage<ItemVariant>, Container> WRAPPERS_ITEM = new MapMaker().weakValues().makeMap();
	private static final Map<Storage<FluidVariant>, FluidInventory> WRAPPERS_FLUID = new MapMaker().weakValues()
		.makeMap();

	@Override
	public @Nullable Supplier<@Nullable Container> getCacheInventory(
		ServerLevel world,
		BlockPos pos,
		Direction direction,
		@Nullable BiPredicate<@Nullable BlockEntity, Direction> filter
	) {
		if (DISABLE) {
			return null;
		}
		BlockApiCache<Storage<ItemVariant>, @Nullable Direction> cache = BlockApiCache.create(
			ItemStorage.SIDED,
			world,
			pos
		);
		return () -> {
			Storage<ItemVariant> inventory = cache.find(direction);
			if (inventory == null || filter != null && !filter.test(cache.getBlockEntity(), direction)) {
				return null;
			}
			return WRAPPERS_ITEM.computeIfAbsent(inventory, InventoryWrapper::of);
		};
	}

	@Override
	public @Nullable Container getInventory(
		Level world,
		BlockPos pos,
		@Nullable BlockState state,
		@Nullable BlockEntity blockEntity,
		@Nullable Direction direction
	) {
		if (DISABLE) {
			return null;
		}
		Storage<ItemVariant> inventory = ItemStorage.SIDED.find(world, pos, state, blockEntity, direction);
		if (inventory == null) {
			return null;
		}
		return WRAPPERS_ITEM.computeIfAbsent(inventory, InventoryWrapper::of);
	}

	@Override
	public boolean hasFluidInventory(
		Level world,
		BlockPos pos,
		@Nullable BlockState state,
		@Nullable BlockEntity blockEntity,
		@Nullable Direction direction
	) {
		if (DISABLE) {
			return false;
		}
		return FluidStorage.SIDED.find(world, pos, state, blockEntity, direction) != null;
	}

	@Override
	public @Nullable Supplier<@Nullable FluidInventory> getCacheFluidInventory(
		ServerLevel world,
		BlockPos pos,
		Direction direction
	) {
		if (DISABLE) {
			return null;
		}
		BlockApiCache<Storage<FluidVariant>, @Nullable Direction> cache = BlockApiCache.create(
			FluidStorage.SIDED,
			world,
			pos
		);
		return () -> {
			Storage<FluidVariant> inventory = cache.find(direction);
			if (inventory == null) {
				return null;
			}
			return WRAPPERS_FLUID.computeIfAbsent(inventory, FluidInventoryWrapper::of);
		};
	}

	@Override
	public @Nullable FluidInventory getFluidInventory(
		Level world,
		BlockPos pos,
		@Nullable BlockState state,
		@Nullable BlockEntity blockEntity,
		@Nullable Direction direction
	) {
		if (DISABLE) {
			return null;
		}
		Storage<FluidVariant> inventory = FluidStorage.SIDED.find(world, pos, state, blockEntity, direction);
		if (inventory == null) {
			return null;
		}
		return WRAPPERS_FLUID.computeIfAbsent(inventory, FluidInventoryWrapper::of);
	}

	@Override
	public boolean hasFluidInventory(ItemStack stack) {
		if (DISABLE) {
			return false;
		}
		FluidItemContext context = FluidItemContext.of(stack);
		boolean result = FluidStorage.ITEM.find(stack, context) != null;
		context.close();
		return result;
	}

	@Override
	public @Nullable FluidItemInventory getFluidInventory(ItemStack stack) {
		if (DISABLE) {
			return null;
		}
		FluidItemContext context = FluidItemContext.of(stack);
		Storage<FluidVariant> inventory = FluidStorage.ITEM.find(stack, context);
		if (inventory == null) {
			context.close();
			return null;
		}
		return FluidItemInventoryWrapper.of(inventory, context);
	}

	@Override
	public <T extends SmartBlockEntity> void registerItemSide(
		BlockEntityType<T> type,
		Function<T, @Nullable Container> factory
	) {
		if (DISABLE) {
			return;
		}
		BlockEntityBehaviour.add(type, (T be) -> new CachedInventoryBehaviour<>(be, factory));
		ItemStorage.SIDED.registerForBlockEntity(CachedInventoryBehaviour::get, type);
	}

	@Override
	public <T extends SmartBlockEntity> void registerItemSide(
		BlockEntityType<T> type,
		BiFunction<T, @Nullable Direction, @Nullable Container> factory
	) {
		if (DISABLE) {
			return;
		}
		BlockEntityBehaviour.add(type, (T be) -> new CachedDirectionInventoryBehaviour<>(be, factory));
		ItemStorage.SIDED.registerForBlockEntity(CachedDirectionInventoryBehaviour::get, type);
	}

	@Override
	public <T extends SmartBlockEntity> void registerFluidSide(
		BlockEntityType<T> type,
		Function<T, @Nullable FluidInventory> factory
	) {
		if (DISABLE) {
			return;
		}
		BlockEntityBehaviour.add(type, (T be) -> new CachedFluidInventoryBehaviour<>(be, factory));
		FluidStorage.SIDED.registerForBlockEntity(CachedFluidInventoryBehaviour::get, type);
	}

	@Override
	public void resetCache(SmartBlockEntity blockEntity) {
		CachedInventoryBehaviour<?> behaviour = blockEntity.getBehaviour(CachedInventoryBehaviour.TYPE);
		if (behaviour != null) {
			behaviour.reset();
		}
	}
}
