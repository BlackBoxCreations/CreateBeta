package com.simibubi.create.foundation.codec;

import java.util.List;
import java.util.Optional;

import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;

/**
 * Reads inventories saved by Create 6 on 1.21.1, which stored a compound of slot-tagged stacks
 * ({@code {Items:[{Slot:0b,...}], Size:n}}) where Create Beta now stores a plain list.
 */
public final class LegacyInventory {
	private LegacyInventory() {
	}

	/**
	 * Fills {@code stacks} from the old compound under {@code key}, emptying every other slot.
	 *
	 * @return false when the field isn't in the old shape, so the caller reads it the normal way
	 */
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

	/**
	 * Puts each slot-tagged stack of the list under {@code key} into its slot; slots out of range are dropped.
	 */
	public static void readSlots(ValueInput view, String key, List<ItemStack> stacks) {
		for (ItemStackWithSlot slot : view.listOrEmpty(key, ItemStackWithSlot.CODEC)) {
			if (slot.slot() >= 0 && slot.slot() < stacks.size()) {
				stacks.set(slot.slot(), slot.stack());
			}
		}
	}
}
