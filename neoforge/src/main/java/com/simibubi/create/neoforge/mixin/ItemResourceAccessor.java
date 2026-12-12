package com.simibubi.create.neoforge.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.world.item.ItemStack;

import net.neoforged.neoforge.transfer.item.ItemResource;

/**
 * The single item stack an item resource keeps, for reading without a copy. It must never be changed.
 */
@Mixin(ItemResource.class)
public interface ItemResourceAccessor {
	@Accessor("innerStack")
	ItemStack create$getInnerStack();
}
