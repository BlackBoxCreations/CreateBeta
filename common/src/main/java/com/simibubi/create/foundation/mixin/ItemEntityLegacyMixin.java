package com.simibubi.create.foundation.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.content.legacy.ItemEntityTicking;

import net.minecraft.world.entity.item.ItemEntity;

@Mixin(ItemEntity.class)
public abstract class ItemEntityLegacyMixin {
	@Inject(method = "tick()V", at = @At("HEAD"))
	private void create$legacyItemTick(CallbackInfo ci) {
		ItemEntity entity = (ItemEntity) (Object) this;
		if (entity.getItem().getItem() instanceof ItemEntityTicking ticking) {
			ticking.onItemEntityTick(entity);
		}
	}
}
