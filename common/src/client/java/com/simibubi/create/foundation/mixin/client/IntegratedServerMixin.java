package com.simibubi.create.foundation.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.simibubi.create.Create;

import net.minecraft.client.server.IntegratedServer;

@Mixin(IntegratedServer.class)
public class IntegratedServerMixin {
	@Inject(method = "initServer()Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/server/IntegratedServer;loadLevel()V"))
	private void setupServer(CallbackInfoReturnable<Boolean> cir) {
		Create.SERVER = (IntegratedServer) (Object) this;
	}
}
