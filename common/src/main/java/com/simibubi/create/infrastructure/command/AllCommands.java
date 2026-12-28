package com.simibubi.create.infrastructure.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;

import net.createmod.catnip.command.CatnipCommands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

public class AllCommands {
	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		LiteralCommandNode<CommandSourceStack> util = buildUtilityCommands();

		LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("create")
			.then(DumpRailwaysCommand.register())
			.then(DebugInfoCommand.register())
			.then(HighlightCommand.register())
			.then(PassengerCommand.register())
			.then(CouplingCommand.register())
			.then(CloneCommand.register())
			.then(TrainCommand.register())
			.then(GlueCommand.register())
			.then(util);

		LiteralCommandNode<CommandSourceStack> createRoot = dispatcher.register(root);
		createRoot.addChild(CatnipCommands.buildRedirect("u", util));
		CatnipCommands.createOrAddToShortcut(dispatcher, "c", createRoot);
	}

	private static LiteralCommandNode<CommandSourceStack> buildUtilityCommands() {
		return Commands.literal("util").then(ReplaceInCommandBlocksCommand.register()).build();
	}
}
