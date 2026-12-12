package com.simibubi.create.compat.thresholdSwitch;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.compat.Mods;
import com.simibubi.create.infrastructure.items.ItemInventory;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Stack upgrades multiply each slot's limit, which is given in terms of a 64-item stack, so it scales with the
 * stack size of what the slot holds.
 */
public class SophisticatedStorage implements ThresholdSwitchCompat {
	@Override
	public boolean isFromThisMod(@Nullable BlockEntity blockEntity) {
		return ThresholdSwitchCompat.isFrom(blockEntity, Mods.SOPHISTICATEDSTORAGE, Mods.SOPHISTICATEDBACKPACKS);
	}

	@Override
	public long getSpaceInSlot(ItemInventory inventory, int slot) {
		int stackSize = inventory.getItem(slot).getOrDefault(DataComponents.MAX_STACK_SIZE, Item.DEFAULT_MAX_STACK_SIZE);
		return (long) inventory.getSlotLimit(slot) * stackSize / Item.DEFAULT_MAX_STACK_SIZE;
	}
}
