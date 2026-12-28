package com.simibubi.create.foundation.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.infrastructure.gui.AssetScreen;

import net.minecraft.client.gui.screens.TitleScreen;

@Mixin(TitleScreen.class)
public class AssetTitleMixin {
	@Inject(method = "tick()V", at = @At("TAIL"))
	private void create$showAssets(CallbackInfo ci) {
		AssetScreen.tickTitle((TitleScreen) (Object) this);
	}
}
