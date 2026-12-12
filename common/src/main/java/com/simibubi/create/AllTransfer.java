package com.simibubi.create;

import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.content.kinetics.belt.BeltBlock;
import com.simibubi.create.content.kinetics.crafter.MechanicalCrafterBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.item.ItemHelper;
import com.simibubi.create.infrastructure.fluids.FluidInventory;
import com.simibubi.create.infrastructure.fluids.FluidItemInventory;
import com.simibubi.create.platform.Services;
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

/**
 * Create's side of item and fluid transfer with other mods. The loader decides how foreign storages are found and
 * how Create's own inventories are offered; this class decides which of Create's block entities take part.
 */
public class AllTransfer {
	public static final ITransferHelper HELPER = Services.load(ITransferHelper.class);

	@Nullable
	public static Supplier<@Nullable Container> getCacheInventory(
		ServerLevel world,
		BlockPos pos,
		Direction direction,
		@Nullable BiPredicate<@Nullable BlockEntity, Direction> filter
	) {
		return HELPER.getCacheInventory(world, pos, direction, filter);
	}

	@Nullable
	public static Container getInventory(
		Level world,
		BlockPos pos,
		@Nullable BlockState state,
		@Nullable BlockEntity blockEntity,
		@Nullable Direction direction
	) {
		return HELPER.getInventory(world, pos, state, blockEntity, direction);
	}

	public static boolean hasFluidInventory(
		Level world,
		BlockPos pos,
		@Nullable BlockState state,
		@Nullable BlockEntity blockEntity,
		@Nullable Direction direction
	) {
		return HELPER.hasFluidInventory(world, pos, state, blockEntity, direction);
	}

	@Nullable
	public static Supplier<@Nullable FluidInventory> getCacheFluidInventory(
		ServerLevel world,
		BlockPos pos,
		Direction direction
	) {
		return HELPER.getCacheFluidInventory(world, pos, direction);
	}

	@Nullable
	public static FluidInventory getFluidInventory(
		Level world,
		BlockPos pos,
		@Nullable BlockState state,
		@Nullable BlockEntity blockEntity,
		@Nullable Direction direction
	) {
		return HELPER.getFluidInventory(world, pos, state, blockEntity, direction);
	}

	public static boolean hasFluidInventory(ItemStack stack) {
		return HELPER.hasFluidInventory(stack);
	}

	@Nullable
	public static FluidItemInventory getFluidInventory(ItemStack stack) {
		return HELPER.getFluidInventory(stack);
	}

	public static void resetCache(SmartBlockEntity blockEntity) {
		HELPER.resetCache(blockEntity);
	}

	private static <T extends SmartBlockEntity> void registerItemSide(
		BlockEntityType<T> type,
		Function<T, @Nullable Container> factory
	) {
		HELPER.registerItemSide(type, factory);
	}

	private static <T extends SmartBlockEntity> void registerItemSide(
		BlockEntityType<T> type,
		BiFunction<T, @Nullable Direction, @Nullable Container> factory
	) {
		HELPER.registerItemSide(type, factory);
	}

	private static <T extends SmartBlockEntity> void registerFluidSide(
		BlockEntityType<T> type,
		Function<T, @Nullable FluidInventory> factory
	) {
		HELPER.registerFluidSide(type, factory);
	}

	public static void register() {
		registerItemSide(AllBlockEntityTypes.DEPOT.get(), be -> be.depotBehaviour.itemHandler);
		registerItemSide(AllBlockEntityTypes.WEIGHTED_EJECTOR.get(), be -> be.depotBehaviour.itemHandler);
		registerItemSide(
			AllBlockEntityTypes.BELT.get(), be -> {
				if (!BeltBlock.canTransportObjects(be.getBlockState())) {
					return null;
				}
				if (!be.isRemoved() && be.itemHandler == null) {
					be.initializeItemHandler();
				}
				return be.itemHandler;
			}
		);
		registerItemSide(AllBlockEntityTypes.MILLSTONE.get(), be -> be.capability);
		registerItemSide(AllBlockEntityTypes.SAW.get(), be -> be.inventory);
		registerItemSide(AllBlockEntityTypes.BASIN.get(), be -> be.itemCapability);
		registerItemSide(
			AllBlockEntityTypes.ANDESITE_TUNNEL.get(), be -> {
				if (be.cap == null) {
					Level world = be.getLevel();
					BlockPos pos = be.getBlockPos();
					BlockState state = world.getBlockState(pos.below());
					if (AllBlocks.BELT.has(state)) {
						BlockEntity beBelow = world.getBlockEntity(pos.below());
						if (beBelow != null) {
							Container capBelow = ItemHelper.getInventory(
								world,
								pos.below(),
								state,
								beBelow,
								Direction.UP
							);
							if (capBelow != null) {
								be.cap = capBelow;
							}
						}
					}
				}
				return be.cap;
			}
		);
		registerItemSide(AllBlockEntityTypes.BRASS_TUNNEL.get(), be -> be.tunnelCapability);
		registerItemSide(AllBlockEntityTypes.CHUTE.get(), be -> be.itemHandler);
		registerItemSide(AllBlockEntityTypes.SMART_CHUTE.get(), be -> be.itemHandler);
		registerItemSide(AllBlockEntityTypes.PORTABLE_STORAGE_INTERFACE.get(), be -> be.capability);
		registerItemSide(
			AllBlockEntityTypes.ITEM_DRAIN.get(), (be, context) -> {
				if (context != null && context.getAxis().isHorizontal()) {
					return be.itemHandlers.get(context);
				}
				return null;
			}
		);
		registerItemSide(
			AllBlockEntityTypes.DEPLOYER.get(), be -> {
				if (be.invHandler == null) {
					be.initHandler();
				}
				return be.invHandler;
			}
		);
		registerItemSide(AllBlockEntityTypes.CRUSHING_WHEEL_CONTROLLER.get(), be -> be.inventory);
		registerItemSide(AllBlockEntityTypes.MECHANICAL_CRAFTER.get(), MechanicalCrafterBlockEntity::getInvCapability);
		registerItemSide(AllBlockEntityTypes.CREATIVE_CRATE.get(), be -> be.inv);
		registerItemSide(AllBlockEntityTypes.PACKAGER.get(), be -> be.inventory);
		registerItemSide(AllBlockEntityTypes.REPACKAGER.get(), be -> be.inventory);
		registerItemSide(AllBlockEntityTypes.PACKAGE_POSTBOX.get(), be -> be.inventory);
		registerItemSide(AllBlockEntityTypes.PACKAGE_FROGPORT.get(), be -> be.inventory);
		registerItemSide(AllBlockEntityTypes.TOOLBOX.get(), be -> be.inventory);
		registerItemSide(AllBlockEntityTypes.TRACK_STATION.get(), be -> be.depotBehaviour.itemHandler);
		registerFluidSide(
			AllBlockEntityTypes.FLUID_TANK.get(), be -> {
				if (be.fluidCapability == null) {
					be.refreshCapability();
				}
				return be.fluidCapability;
			}
		);
		registerFluidSide(AllBlockEntityTypes.BASIN.get(), be -> be.fluidCapability);
		registerFluidSide(AllBlockEntityTypes.PORTABLE_FLUID_INTERFACE.get(), be -> be.capability);
		registerFluidSide(AllBlockEntityTypes.HOSE_PULLEY.get(), be -> be.handler);
		registerFluidSide(AllBlockEntityTypes.SPOUT.get(), be -> be.tank.getCapability());
	}
}
