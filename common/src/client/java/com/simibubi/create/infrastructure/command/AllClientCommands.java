package com.simibubi.create.infrastructure.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;

import net.createmod.catnip.command.CatnipCommands;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;

public class AllClientCommands {
	public static void registerClient(CommandDispatcher<ClientSuggestionProvider> dispatcher) {
		LiteralCommandNode<ClientSuggestionProvider> util = ClientCommand.literal("util")
			.then(ClearBufferCacheCommand.register())
			.then(CameraDistanceCommand.register())
			.then(CameraAngleCommand.register())
			.build();

		LiteralArgumentBuilder<ClientSuggestionProvider> root = ClientCommand.literal("create")
			.then(ToggleDebugCommand.register())
			.then(OverlayConfigCommand.register())
			.then(util);

		dispatcher.register(root);
		LiteralCommandNode<ClientSuggestionProvider> createRoot = (LiteralCommandNode<ClientSuggestionProvider>) dispatcher.getRoot()
			.getChild("create");
		createRoot.addChild(CatnipCommands.buildRedirect("u", util));
		CatnipCommands.createOrAddToShortcut(dispatcher, "c", createRoot);
	}
}
