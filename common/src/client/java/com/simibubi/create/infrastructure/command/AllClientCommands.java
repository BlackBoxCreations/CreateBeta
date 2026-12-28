package com.simibubi.create.infrastructure.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;

import net.createmod.catnip.command.CatnipCommands;
import net.minecraft.client.multiplayer.ClientSuggestionContext;

public class AllClientCommands {
	public static void registerClient(CommandDispatcher<ClientSuggestionContext> dispatcher) {
		LiteralCommandNode<ClientSuggestionContext> util = ClientCommand.literal("util")
			.then(ClearBufferCacheCommand.register())
			.then(CameraDistanceCommand.register())
			.then(CameraAngleCommand.register())
			.build();

		LiteralArgumentBuilder<ClientSuggestionContext> root = ClientCommand.literal("create")
			.then(ToggleDebugCommand.register())
			.then(OverlayConfigCommand.register())
			.then(util);

		dispatcher.register(root);
		LiteralCommandNode<ClientSuggestionContext> createRoot = (LiteralCommandNode<ClientSuggestionContext>) dispatcher.getRoot()
			.getChild("create");
		createRoot.addChild(CatnipCommands.buildRedirect("u", util));
		CatnipCommands.createOrAddToShortcut(dispatcher, "c", createRoot);
	}
}
