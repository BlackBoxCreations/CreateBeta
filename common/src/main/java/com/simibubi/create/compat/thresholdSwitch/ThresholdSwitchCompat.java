package com.simibubi.create.compat.thresholdSwitch;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.compat.Mods;
import com.simibubi.create.infrastructure.items.ItemInventory;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * How full a storage mod's slots can get, for storages whose slots don't hold one plain stack.
 */
public interface ThresholdSwitchCompat {
	boolean isFromThisMod(@Nullable BlockEntity blockEntity);

	long getSpaceInSlot(ItemInventory inventory, int slot);

	static boolean isFrom(@Nullable BlockEntity blockEntity, Mods... mods) {
		if (blockEntity == null) {
			return false;
		}
		String namespace = BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(blockEntity.getType()).getNamespace();
		for (Mods mod : mods) {
			if (mod.id().equals(namespace)) {
				return true;
			}
		}
		return false;
	}
}
