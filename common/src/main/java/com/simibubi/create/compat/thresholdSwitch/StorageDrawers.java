package com.simibubi.create.compat.thresholdSwitch;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.compat.Mods;
import com.simibubi.create.infrastructure.items.ItemInventory;

import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Drawers hold many stacks per slot. Their first slot is a virtual one for inserting and is left out.
 */
public class StorageDrawers implements ThresholdSwitchCompat {
	@Override
	public boolean isFromThisMod(@Nullable BlockEntity blockEntity) {
		return ThresholdSwitchCompat.isFrom(blockEntity, Mods.STORAGEDRAWERS);
	}

	@Override
	public long getSpaceInSlot(ItemInventory inventory, int slot) {
		if (slot == 0) {
			return 0;
		}
		return inventory.getSlotLimit(slot);
	}
}
