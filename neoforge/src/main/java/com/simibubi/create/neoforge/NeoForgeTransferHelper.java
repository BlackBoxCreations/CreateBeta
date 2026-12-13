package com.simibubi.create.neoforge;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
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
import com.simibubi.create.infrastructure.transfer.FluidItemAccess;
import com.simibubi.create.infrastructure.transfer.FluidItemInventoryWrapper;
import com.simibubi.create.infrastructure.transfer.InventoryWrapper;
import com.simibubi.create.platform.services.ITransferHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;

/**
 * Item and fluid transfer through NeoForge's capabilities. Create's block entities are registered as they are created,
 * and handed to NeoForge once it asks for capabilities.
 */
public class NeoForgeTransferHelper implements ITransferHelper {
	private static final Map<ResourceHandler<ItemResource>, Container> WRAPPERS_ITEM = new MapMaker().weakValues().makeMap();
	private static final List<Consumer<RegisterCapabilitiesEvent>> CAPABILITIES = new ArrayList<>();

	/**
	 * Registers every block entity capability Create asked for so far.
	 */
	public static void registerCapabilities(RegisterCapabilitiesEvent event) {
		CAPABILITIES.forEach(registration -> registration.accept(event));
	}

	private static final Map<ResourceHandler<FluidResource>, FluidInventory> WRAPPERS_FLUID = new MapMaker().weakValues()
		.makeMap();

	private static Container wrap(ResourceHandler<ItemResource> handler) {
		return WRAPPERS_ITEM.computeIfAbsent(handler, InventoryWrapper::of);
	}

	private static FluidInventory wrapFluid(ResourceHandler<FluidResource> handler) {
		return WRAPPERS_FLUID.computeIfAbsent(handler, FluidInventoryWrapper::of);
	}
	@Override
	public @Nullable Supplier<@Nullable Container> getCacheInventory(
		ServerLevel world,
		BlockPos pos,
		Direction direction,
		@Nullable BiPredicate<@Nullable BlockEntity, Direction> filter
	) {
		BlockCapabilityCache<ResourceHandler<ItemResource>, @Nullable Direction> cache = BlockCapabilityCache.create(
			Capabilities.Item.BLOCK,
			world,
			pos,
			direction
		);
		return () -> {
			ResourceHandler<ItemResource> handler = cache.getCapability();
			if (handler == null || filter != null && !filter.test(world.getBlockEntity(pos), direction)) {
				return null;
			}
			return wrap(handler);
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
		ResourceHandler<ItemResource> handler = world.getCapability(Capabilities.Item.BLOCK, pos, state, blockEntity, direction);
		return handler == null ? null : wrap(handler);
	}

	@Override
	public boolean hasFluidInventory(
		Level world,
		BlockPos pos,
		@Nullable BlockState state,
		@Nullable BlockEntity blockEntity,
		@Nullable Direction direction
	) {
		return world.getCapability(Capabilities.Fluid.BLOCK, pos, state, blockEntity, direction) != null;
	}

	@Override
	public @Nullable Supplier<@Nullable FluidInventory> getCacheFluidInventory(
		ServerLevel world,
		BlockPos pos,
		Direction direction
	) {
		BlockCapabilityCache<ResourceHandler<FluidResource>, @Nullable Direction> cache = BlockCapabilityCache.create(
			Capabilities.Fluid.BLOCK,
			world,
			pos,
			direction
		);
		return () -> {
			ResourceHandler<FluidResource> handler = cache.getCapability();
			return handler == null ? null : wrapFluid(handler);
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
		ResourceHandler<FluidResource> handler = world.getCapability(Capabilities.Fluid.BLOCK, pos, state, blockEntity, direction);
		return handler == null ? null : wrapFluid(handler);
	}

	@Override
	public boolean hasFluidInventory(ItemStack stack) {
		if (stack.isEmpty()) {
			return false;
		}
		try (FluidItemAccess access = FluidItemAccess.of(stack)) {
			return access.getCapability(Capabilities.Fluid.ITEM) != null;
		}
	}

	@Override
	public @Nullable FluidItemInventory getFluidInventory(ItemStack stack) {
		if (stack.isEmpty()) {
			return null;
		}
		FluidItemAccess access = FluidItemAccess.of(stack);
		ResourceHandler<FluidResource> handler = access.getCapability(Capabilities.Fluid.ITEM);
		if (handler == null) {
			access.close();
			return null;
		}
		return FluidItemInventoryWrapper.of(handler, access);
	}

	@Override
	public <T extends SmartBlockEntity> void registerItemSide(
		BlockEntityType<T> type,
		Function<T, @Nullable Container> factory
	) {
		BlockEntityBehaviour.add(type, (T be) -> new CachedInventoryBehaviour<>(be, factory));
		CAPABILITIES.add(event -> event.registerBlockEntity(Capabilities.Item.BLOCK, type, CachedInventoryBehaviour::get));
	}

	@Override
	public <T extends SmartBlockEntity> void registerItemSide(
		BlockEntityType<T> type,
		BiFunction<T, @Nullable Direction, @Nullable Container> factory
	) {
		BlockEntityBehaviour.add(type, (T be) -> new CachedDirectionInventoryBehaviour<>(be, factory));
		CAPABILITIES.add(event -> event.registerBlockEntity(
			Capabilities.Item.BLOCK,
			type,
			CachedDirectionInventoryBehaviour::get
		));
	}

	@Override
	public <T extends SmartBlockEntity> void registerFluidSide(
		BlockEntityType<T> type,
		Function<T, @Nullable FluidInventory> factory
	) {
		BlockEntityBehaviour.add(type, (T be) -> new CachedFluidInventoryBehaviour<>(be, factory));
		CAPABILITIES.add(event -> event.registerBlockEntity(Capabilities.Fluid.BLOCK, type, CachedFluidInventoryBehaviour::get));
	}

	@Override
	public void resetCache(SmartBlockEntity blockEntity) {
		CachedInventoryBehaviour<?> behaviour = blockEntity.getBehaviour(CachedInventoryBehaviour.TYPE);
		if (behaviour != null) {
			behaviour.reset();
			Level level = blockEntity.getLevel();
			if (level != null) {
				level.invalidateCapabilities(blockEntity.getBlockPos());
			}
		}
	}
}
