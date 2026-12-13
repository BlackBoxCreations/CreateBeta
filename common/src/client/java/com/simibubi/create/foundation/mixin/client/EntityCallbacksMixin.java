package com.simibubi.create.foundation.mixin.client;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.content.contraptions.minecart.capability.CapabilityMinecartController;

import dev.engine_room.flywheel.impl.visualization.VisualizationEventHandler;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;

@Mixin(targets = "net.minecraft.client.multiplayer.ClientLevel$EntityCallbacks")
public class EntityCallbacksMixin {
	@Shadow
	@Final
	ClientLevel this$0;

	@Inject(method = "onTrackingEnd(Lnet/minecraft/world/entity/Entity;)V", at = @At("HEAD"))
	private void onEntityLeaveLevel(Entity entity, CallbackInfo ci) {
		VisualizationEventHandler.onEntityLeaveLevel(this$0, entity);
		CapabilityMinecartController.onEntityDeath(this$0, entity);
	}
}
