package com.simibubi.create.fabric.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.foundation.events.ClientEvents;

import net.minecraft.world.entity.player.Player;

/**
 * Ends each client-side player tick with Create's client player hooks, where NeoForge fires its player tick event.
 */
@Mixin(Player.class)
public class PlayerMixin {
	@Inject(method = "tick()V", at = @At("TAIL"))
	private void onPlayerTick(CallbackInfo ci) {
		Player player = (Player) (Object) this;
		if (player.level().isClientSide()) {
			ClientEvents.onPlayerTick(player);
		}
	}
}
