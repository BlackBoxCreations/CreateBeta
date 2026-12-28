package com.simibubi.create.impl.unpacking;

import java.util.List;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.api.packager.unpacking.UnpackingHandler;
import com.simibubi.create.content.logistics.packager.AllUnpackingHandlers;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class BasinUnpackingHandler implements UnpackingHandler {
	@Override
	public boolean unpack(
		Level level,
		BlockPos pos,
		BlockState state,
		Direction side,
		List<ItemStack> items,
		@Nullable PackageOrderWithCrafts orderContext,
		boolean simulate
	) {
		BlockEntity be = level.getBlockEntity(pos);
		if (!(be instanceof BasinBlockEntity basin)) {
			return false;
		}

		basin.itemCapability.disableCheck();

		try {
			return AllUnpackingHandlers.DEFAULT.unpack(level, pos, state, side, items, orderContext, simulate);
		} finally {
			basin.itemCapability.enableCheck();
		}
	}
}
