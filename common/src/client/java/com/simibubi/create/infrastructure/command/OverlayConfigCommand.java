package com.simibubi.create.infrastructure.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.simibubi.create.content.equipment.goggles.GoggleConfigScreen;
import com.simibubi.create.infrastructure.config.AllConfigsClient;
import com.simibubi.create.infrastructure.config.CClient;

import net.createmod.catnip.gui.ScreenOpener;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientSuggestionContext;
import net.minecraft.network.chat.Component;

public class OverlayConfigCommand {
	public static LiteralArgumentBuilder<ClientSuggestionContext> register() {
		return ClientCommand.literal(
			"overlay", context -> {
				Minecraft.getInstance().schedule(() -> ScreenOpener.open(new GoggleConfigScreen()));
				return Command.SINGLE_SUCCESS;
			}
		).then(ClientCommand.literal(
			"reset", context -> {
				CClient client = AllConfigsClient.client();
				client.overlayOffsetX.set(0);
				client.overlayOffsetY.set(0);
				Minecraft.getInstance().gui.chatListener()
					.handleSystemMessage(
						Component.literal("Create Goggle Overlay has been reset to default position"),
						false
					);
				return Command.SINGLE_SUCCESS;
			}
		));
	}
}
