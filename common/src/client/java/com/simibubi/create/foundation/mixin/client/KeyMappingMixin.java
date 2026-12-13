package com.simibubi.create.foundation.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.InputConstants;

import net.createmod.ponder.enums.PonderKeybinds;
import net.minecraft.client.KeyMapping;

@Mixin(KeyMapping.class)
public class KeyMappingMixin {
	@WrapOperation(method = "resetMapping()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;registerMapping(Lcom/mojang/blaze3d/platform/InputConstants$Key;)V"))
	private static void skip(KeyMapping instance, InputConstants.Key key, Operation<Void> original) {
		if (PonderKeybinds.PONDER_NAME.equals(instance.getName())) {
			return;
		}
		original.call(instance, key);
	}
}
