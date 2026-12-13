package com.simibubi.create.fabric.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.simibubi.create.AllDamageTypes;

import net.minecraft.core.Holder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProvider;

/**
 * Mobs killed by crushing wheels drop as if hit with Looting II. Nothing kills them there, so the looting bonus
 * would otherwise never apply.
 */
@Mixin(EnchantedCountIncreaseFunction.class)
public abstract class EnchantedCountIncreaseFunctionMixin {
	@Shadow
	@Final
	private Holder<ContextFloatProvider> count;

	@Shadow
	@Final
	private int limit;

	@Shadow
	protected abstract boolean hasLimit();

	@Inject(method = "run(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/storage/loot/LootContext;)Lnet/minecraft/world/item/ItemStack;", at = @At("TAIL"))
	private void crushingWheelLooting(ItemStack stack, LootContext context, CallbackInfoReturnable<ItemStack> cir) {
		DamageSource source = context.getOptional(LootContextParams.DAMAGE_SOURCE);
		if (source != null && source.is(AllDamageTypes.CRUSH)) {
			stack.grow(Math.round(AllDamageTypes.CRUSH_LOOTING_LEVEL * count.value().getFloat(context)));
			if (hasLimit()) {
				stack.limitSize(limit);
			}
		}
	}
}
