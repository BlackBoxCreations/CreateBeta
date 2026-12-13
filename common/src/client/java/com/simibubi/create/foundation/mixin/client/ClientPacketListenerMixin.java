package com.simibubi.create.foundation.mixin.client;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.infrastructure.command.ClientCommandBox;

import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ClientSuggestionContext;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {
	@Shadow
	@Final
	private ClientSuggestionContext suggestionsProvider;

	@Inject(method = "sendCommand(Ljava/lang/String;)V", at = @At("HEAD"), cancellable = true)
	private void runClientCommand(String command, CallbackInfo ci) {
		if (ClientCommandBox.INSTANCE.tryRun(command, suggestionsProvider)) {
			ci.cancel();
		}
	}
}
