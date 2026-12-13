package com.simibubi.create.neoforge.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.AllDamageTypes;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

/**
 * Mobs killed by crushing wheels drop as if hit with Looting II. Nothing kills them there, so the looting bonus
 * would otherwise never apply.
 */
@Mixin(EnchantedCountIncreaseFunction.class)
public class EnchantedCountIncreaseFunctionMixin {
	@ModifyExpressionValue(method = "run(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/storage/loot/LootContext;)Lnet/minecraft/world/item/ItemStack;", at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/event/EventHooks;getEntityLootEnchantmentLevel(Lnet/minecraft/core/Holder;ILnet/minecraft/world/level/storage/loot/LootContext;)I"))
	private int crushingWheelLooting(int level, @Local(argsOnly = true) LootContext context) {
		DamageSource source = context.getOptional(LootContextParams.DAMAGE_SOURCE);
		return source != null && source.is(AllDamageTypes.CRUSH) ? level + AllDamageTypes.CRUSH_LOOTING_LEVEL : level;
	}
}
