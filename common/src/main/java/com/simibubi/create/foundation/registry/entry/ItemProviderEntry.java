package com.simibubi.create.foundation.registry.entry;

import net.minecraft.core.Registry;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/**
 * An entry whose value has an item form, so it can make stacks and match them directly.
 */
public class ItemProviderEntry<R, T extends R> extends RegistryEntry<R, T> implements ItemLike {
	public ItemProviderEntry(Registry<R> registry, T value) {
		super(registry, value);
	}

	@Override
	public Item asItem() {
		return ((ItemLike) get()).asItem();
	}

	public ItemStack asStack() {
		return new ItemStack(asItem());
	}

	public ItemStack asStack(int count) {
		return new ItemStack(asItem(), count);
	}

	public boolean isIn(ItemStack stack) {
		return stack.is(asItem());
	}

	@Override
	public boolean is(Object other) {
		return super.is(other) || other instanceof Item item && asItem() == item;
	}
}
