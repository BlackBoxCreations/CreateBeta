package com.simibubi.create.foundation.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.compat.eiv.EivClientPlugin;

import de.crafty.eiv.fabric.FabricEIV;

@Mixin(FabricEIV.class)
public class FabricEIVMixin {
	@Inject(method = "onInitialize()V", at = @At("TAIL"), remap = false)
	private void onInitialize(CallbackInfo ci) {
		new EivClientPlugin().onIntegrationInitialize();
	}
}
