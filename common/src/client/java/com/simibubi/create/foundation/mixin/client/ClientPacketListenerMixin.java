package com.simibubi.create.foundation.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.simibubi.create.infrastructure.command.AllClientCommands;
import com.simibubi.create.infrastructure.command.ClientCommand;

import dev.engine_room.flywheel.impl.FlwCommands;
import net.createmod.ponder.command.PonderCommands;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import net.minecraft.network.chat.SignableCommand;
import net.minecraft.network.protocol.game.ClientboundCommandsPacket;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {
	@Shadow
	private CommandDispatcher<ClientSuggestionProvider> commands;

	@Inject(method = "handleCommands(Lnet/minecraft/network/protocol/game/ClientboundCommandsPacket;)V", at = @At("RETURN"))
	private void addCommand(ClientboundCommandsPacket packet, CallbackInfo ci) {
		FlwCommands.registerClientCommands(commands);
		PonderCommands.registerClient(commands);
		AllClientCommands.registerClient(commands);
	}

	@WrapOperation(method = "sendCommand(Ljava/lang/String;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/chat/SignableCommand;of(Lcom/mojang/brigadier/ParseResults;)Lnet/minecraft/network/chat/SignableCommand;"))
	private SignableCommand<ClientSuggestionProvider> parseCommand(
		ParseResults<ClientSuggestionProvider> command,
		Operation<SignableCommand<ClientSuggestionProvider>> original,
		@Local(argsOnly = true) String commandString
	) {
		if (command.getContext().getCommand() instanceof ClientCommand clientCommand) {
			clientCommand.run(command, commandString);
			return null;
		}
		return original.call(command);
	}

	@Inject(method = "sendCommand(Ljava/lang/String;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/chat/SignableCommand;arguments()Ljava/util/List;"), cancellable = true)
	private void checkCommand(CallbackInfo ci, @Local SignableCommand<ClientSuggestionProvider> signableCommand) {
		if (signableCommand == null) {
			ci.cancel();
		}
	}

}
