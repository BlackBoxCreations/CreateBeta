package com.simibubi.create.impl.unpacking;

import java.util.List;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.api.packager.unpacking.UnpackingHandler;
import com.simibubi.create.content.kinetics.crafter.ConnectedInputHandler.ConnectedInput;
import com.simibubi.create.content.kinetics.crafter.MechanicalCrafterBlockEntity;
import com.simibubi.create.content.kinetics.crafter.MechanicalCrafterBlockEntity.CrafterItemHandler;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.packager.AllUnpackingHandlers;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class CrafterUnpackingHandler implements UnpackingHandler {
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
		if (!PackageOrderWithCrafts.hasCraftingInformation(orderContext)) {
			return AllUnpackingHandlers.DEFAULT.unpack(level, pos, state, side, items, null, simulate);
		}

		List<BigItemStack> craftingContext = orderContext.getCraftingInformation();

		BlockEntity be = level.getBlockEntity(pos);
		if (!(be instanceof MechanicalCrafterBlockEntity crafter)) {
			return false;
		}

		ConnectedInput input = crafter.getInput();
		CrafterItemHandler[] inventories = input.getInventories(level, pos);
		int size = inventories.length;
		if (size == 0) {
			return false;
		}

		int max = Math.min(size, craftingContext.size());
		outer:
		for (int i = 0; i < max; i++) {
			BigItemStack targetStack = craftingContext.get(i);
			if (targetStack.stack.isEmpty()) {
				continue;
			}

			CrafterItemHandler inventory = inventories[i];
			if (!inventory.getStack().isEmpty()) {
				continue;
			}

			for (ItemStack stack : items) {
				if (ItemStack.isSameItemSameComponents(stack, targetStack.stack)) {
					int insert;
					if (simulate) {
						insert = inventory.countSpace(stack, 1);
					} else {
						insert = inventory.insert(stack, 1);
					}
					if (insert == 1) {
						stack.shrink(1);
						continue outer;
					}
				}
			}
		}

		for (ItemStack item : items) {
			if (!item.isEmpty()) {
				return false;
			}
		}

		if (!simulate) {
			crafter.checkCompletedRecipe(true);
		}

		return true;
	}
}
