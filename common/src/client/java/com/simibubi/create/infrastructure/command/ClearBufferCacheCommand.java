package com.simibubi.create.infrastructure.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.simibubi.create.CreateClient;

import net.createmod.ponder.Ponder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientSuggestionContext;
import net.minecraft.network.chat.Component;

public class ClearBufferCacheCommand {
	public static LiteralArgumentBuilder<ClientSuggestionContext> register() {
		return ClientCommand.literal(
			"clearRenderBuffers", context -> {
				Ponder.invalidateRenderers();
				CreateClient.invalidateRenderers();
				Minecraft.getInstance().gui.chatListener()
					.handleSystemMessage(Component.literal("Cleared rendering buffers."), false);
				return Command.SINGLE_SUCCESS;
			}
		);
	}
}
