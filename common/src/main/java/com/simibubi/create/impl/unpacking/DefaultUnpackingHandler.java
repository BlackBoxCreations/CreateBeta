package com.simibubi.create.impl.unpacking;

import java.util.List;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.api.packager.unpacking.UnpackingHandler;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class DefaultUnpackingHandler implements UnpackingHandler {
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
		BlockEntity targetBE = level.getBlockEntity(pos);
		if (targetBE == null) {
			return false;
		}

		Container targetInv = ItemHelper.getInventory(level, pos, state, targetBE, side);
		if (targetInv == null) {
			return false;
		}

		if (!simulate) {
			targetInv.insert(items);
			return true;
		}
		return targetInv.countSpace(items);
	}
}