package com.simibubi.create.foundation.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.AllDamageSources;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.damagesource.DamageSources;

@Mixin(DamageSources.class)
public class DamageSourcesMixin {
	@Inject(method = "<init>(Lnet/minecraft/core/HolderGetter$Provider;)V", at = @At("TAIL"))
	private void register(HolderGetter.Provider registries, CallbackInfo ci) {
		if (registries instanceof RegistryAccess access) {
			AllDamageSources.register(access);
		}
	}
}
