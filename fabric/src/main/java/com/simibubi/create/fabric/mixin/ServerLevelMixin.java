package com.simibubi.create.fabric.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.foundation.events.CommonEvents;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

/**
 * Entity ticks on a server level, passengers included, at the point where NeoForge fires its entity tick event.
 */
@Mixin(ServerLevel.class)
public class ServerLevelMixin {
	@Inject(method = "tickNonPassenger(Lnet/minecraft/world/entity/Entity;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;commonTick()V"))
	private void onEntityTick(Entity entity, CallbackInfo ci) {
		CommonEvents.onEntityTick(entity, (ServerLevel) (Object) this);
	}

	@Inject(method = "tickPassenger(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;commonTick()V"))
	private void onPassengerTick(Entity vehicle, Entity entity, CallbackInfo ci) {
		CommonEvents.onEntityTick(entity, (ServerLevel) (Object) this);
	}
}
