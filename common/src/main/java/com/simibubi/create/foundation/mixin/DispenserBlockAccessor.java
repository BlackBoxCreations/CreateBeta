package com.simibubi.create.foundation.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;

/**
 * Looks up the behaviour a dispenser would use for a stack, so mounted dispensers on contraptions can reuse it.
 */
@Mixin(DispenserBlock.class)
public interface DispenserBlockAccessor {
	@Invoker("getDispenseMethod")
	DispenseItemBehavior create$getDispenseMethod(Level level, ItemStack stack);
}
