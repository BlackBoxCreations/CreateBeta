package com.simibubi.create.fabric.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.foundation.events.ClientEvents;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;

@Mixin(ClientLevel.class)
public class ClientLevelMixin {
	@Inject(method = "<init>", at = @At("TAIL"))
	private void onLoadWorld(CallbackInfo ci) {
		ClientEvents.onLoadWorld((ClientLevel) (Object) this);
	}

	@Inject(method = "addEntity(Lnet/minecraft/world/entity/Entity;)V", at = @At("HEAD"))
	private void onEntityAdded(Entity entity, CallbackInfo ci) {
		ClientEvents.onEntityAdded(entity, (ClientLevel) (Object) this);
	}

	@Inject(method = "tickNonPassenger(Lnet/minecraft/world/entity/Entity;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;commonTick()V"))
	private void onEntityTick(Entity entity, CallbackInfo ci) {
		ClientEvents.onEntityTick(entity);
	}

	@Inject(method = "tickPassenger(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;commonTick()V"))
	private void onPassengerTick(Entity vehicle, Entity entity, CallbackInfo ci) {
		ClientEvents.onEntityTick(entity);
	}
}
