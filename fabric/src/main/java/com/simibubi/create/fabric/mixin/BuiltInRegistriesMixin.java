package com.simibubi.create.fabric.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.Create;
import com.simibubi.create.fabric.FabricGameHelper;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;

@Mixin(BuiltInRegistries.class)
public class BuiltInRegistriesMixin {
	@Inject(method = "freeze()V", at = @At("HEAD"))
	private static void onInitialize(CallbackInfo ci) {
		if (!FabricLoader.getInstance().isModLoaded("fabric-api")) {
			Create.register();
		}
	}

	@Inject(method = "freeze()V", at = @At("TAIL"))
	private static void afterFreeze(CallbackInfo ci) {
		FabricGameHelper.bakeRegistries();
	}
}
