package com.simibubi.create.foundation.registry.entry;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;

/**
 * A registered item.
 */
public class ItemEntry<T extends Item> extends ItemProviderEntry<Item, T> {
	public ItemEntry(T item) {
		super(BuiltInRegistries.ITEM, item);
	}
}
