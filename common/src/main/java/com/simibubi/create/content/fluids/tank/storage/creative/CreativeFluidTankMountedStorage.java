package com.simibubi.create.content.fluids.tank.storage.creative;

import org.jspecify.annotations.Nullable;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.AllMountedStorageTypes;
import com.simibubi.create.api.contraption.storage.fluid.MountedFluidStorageType;
import com.simibubi.create.api.contraption.storage.fluid.WrapperMountedFluidStorage;
import com.simibubi.create.content.fluids.tank.CreativeFluidTankBlockEntity;
import com.simibubi.create.content.fluids.tank.CreativeFluidTankBlockEntity.CreativeFluidTankInventory;
import com.simibubi.create.foundation.fluid.FluidTank;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class CreativeFluidTankMountedStorage extends WrapperMountedFluidStorage<CreativeFluidTankInventory> {
	public static final MapCodec<CreativeFluidTankMountedStorage> CODEC = CreativeFluidTankInventory.CODEC.xmap(CreativeFluidTankMountedStorage::new,
		storage -> storage.wrapped
	).fieldOf("value");

	protected CreativeFluidTankMountedStorage(MountedFluidStorageType<?> type, CreativeFluidTankInventory tank) {
		super(type, tank);
	}

	protected CreativeFluidTankMountedStorage(CreativeFluidTankInventory tank) {
		this(AllMountedStorageTypes.CREATIVE_FLUID_TANK, tank);
	}

	@Override
	public void unmount(Level level, BlockState state, BlockPos pos, @Nullable BlockEntity be) {
	}

	public static CreativeFluidTankMountedStorage fromTank(CreativeFluidTankBlockEntity tank) {
		FluidTank inv = tank.getTankInventory();
		CreativeFluidTankInventory copy = new CreativeFluidTankInventory(
			inv.size(), $ -> {
		}
		);
		copy.setFluid(inv.getFluid());
		return new CreativeFluidTankMountedStorage(copy);
	}
}