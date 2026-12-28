package com.simibubi.create.foundation.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.AllItems;
import com.simibubi.create.foundation.advancement.AllAdvancements;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;

@Mixin(SmithingMenu.class)
public class SmithingMenuMixin {
	@Inject(method = "onTake(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/ResultContainer;awardUsedRecipes(Lnet/minecraft/world/entity/player/Player;Ljava/util/List;)V"))
	private void onTakeOutput(Player player, ItemStack carried, CallbackInfo ci) {
		if ((AllItems.CARDBOARD_HELMET.isIn(carried) || AllItems.CARDBOARD_CHESTPLATE.isIn(carried) || AllItems.CARDBOARD_LEGGINGS.isIn(carried) || carried.is(
			AllItems.CARDBOARD_BOOTS.get())) && player instanceof ServerPlayer serverPlayer) {
			AllAdvancements.CARDBOARD_ARMOR_TRIM.trigger(serverPlayer);
		}
	}
}
