package com.simibubi.create.compat.thresholdSwitch;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.compat.Mods;
import com.simibubi.create.infrastructure.items.ItemInventory;

import net.minecraft.world.level.block.entity.BlockEntity;

public class FunctionalStorage implements ThresholdSwitchCompat {
	@Override
	public boolean isFromThisMod(@Nullable BlockEntity blockEntity) {
		return ThresholdSwitchCompat.isFrom(blockEntity, Mods.FUNCTIONALSTORAGE);
	}

	@Override
	public long getSpaceInSlot(ItemInventory inventory, int slot) {
		return inventory.getSlotLimit(slot);
	}
}
