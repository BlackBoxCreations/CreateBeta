package com.simibubi.create.fabric.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.api.registry.CreateRegisterPlugin;

import net.minecraft.world.level.material.Fluids;

@Mixin(Fluids.class)
public class FluidsMixin {
	@Inject(method = "<clinit>", at = @At(value = "INVOKE", target = "net/minecraft/core/DefaultedRegistry.iterator()Ljava/util/Iterator;"))
	private static void register(CallbackInfo ci) {
		CreateRegisterPlugin.registerFluid();
	}
}
