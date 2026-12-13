package com.simibubi.create.foundation.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.AllParticleTypesClient;

import net.minecraft.client.particle.ParticleResources;

@Mixin(ParticleResources.class)
public class ParticleResourcesMixin {
	@Inject(method = "registerProviders()V", at = @At("RETURN"))
	private void init(CallbackInfo ci) {
		AllParticleTypesClient.register((ParticleResources) (Object) this);
	}
}
