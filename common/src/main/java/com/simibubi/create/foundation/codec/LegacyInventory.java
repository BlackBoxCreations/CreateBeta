package com.simibubi.create.foundation.codec;

import java.util.List;
import java.util.Optional;

import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;

public final class LegacyInventory {
	private LegacyInventory() {
	}

	public static boolean read(ValueInput view, String key, List<ItemStack> stacks) {
		Optional<ValueInput> child = QuietRead.child(view, key);
		if (child.isEmpty()) {
			return false;
		}
		for (int i = 0, size = stacks.size(); i < size; i++) {
			stacks.set(i, ItemStack.EMPTY);
		}
		readSlots(child.get(), "Items", stacks);
		return true;
	}

	public static void readSlots(ValueInput view, String key, List<ItemStack> stacks) {
		for (ItemStackWithSlot slot : view.listOrEmpty(key, ItemStackWithSlot.CODEC)) {
			if (slot.slot() >= 0 && slot.slot() < stacks.size()) {
				stacks.set(slot.slot(), slot.stack());
			}
		}
	}
}
