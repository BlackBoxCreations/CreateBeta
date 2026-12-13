package com.simibubi.create.foundation.mixin.client;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.foundation.item.TooltipModifier;
import com.simibubi.create.infrastructure.config.AllConfigsClient;

import net.createmod.ponder.foundation.PonderTooltipHandler;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
	@Shadow
	public abstract Item getItem();

	@ModifyReturnValue(method = "getTooltipLines", at = @At("RETURN"))
	private List<Component> appendTooltip(List<Component> tooltip, @Local(argsOnly = true) Player player) {
		PonderTooltipHandler.addToTooltip(tooltip, (ItemStack) (Object) this);
		if (!AllConfigsClient.client().tooltips.get() || player == null) {
			return tooltip;
		}
		TooltipModifier modifier = TooltipModifier.REGISTRY.get(getItem());
		if (modifier != null) {
			modifier.modify(tooltip, player);
		}
		return tooltip;
	}
}
