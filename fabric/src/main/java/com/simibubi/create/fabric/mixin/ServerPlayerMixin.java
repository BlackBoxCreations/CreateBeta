package com.simibubi.create.fabric.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.foundation.events.CommonEvents;

import net.minecraft.server.level.ServerPlayer;

@Mixin(ServerPlayer.class)
public class ServerPlayerMixin {
	@Inject(method = "tick()V", at = @At("TAIL"))
	private void onPlayerTick(CallbackInfo ci) {
		CommonEvents.onPlayerTick((ServerPlayer) (Object) this);
	}
}
