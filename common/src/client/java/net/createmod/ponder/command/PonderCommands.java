package net.createmod.ponder.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.simibubi.create.infrastructure.command.ClientCommand;

import net.createmod.catnip.gui.NavigatableSimiScreen;
import net.createmod.catnip.gui.ScreenOpener;
import net.createmod.ponder.Ponder;
import net.createmod.ponder.foundation.PonderIndex;
import net.createmod.ponder.foundation.ui.PonderIndexScreen;
import net.createmod.ponder.foundation.ui.PonderTagIndexScreen;
import net.createmod.ponder.foundation.ui.PonderUI;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientSuggestionContext;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.resources.Identifier;

public class PonderCommands {
	public static void registerClient(CommandDispatcher<ClientSuggestionContext> dispatcher) {
		dispatcher.register(ClientCommand.literal("ponder", context -> openScreen(context, new PonderTagIndexScreen()))
			.then(ClientCommand.literal(
				"reload", context -> {
					PonderIndex.reload();
					return Command.SINGLE_SUCCESS;
				}
			)).then(ClientCommand.literal("index", context -> openScreen(context, new PonderIndexScreen())))
			.then(ClientCommand.literal("tags", context -> openScreen(context, new PonderTagIndexScreen())))
			.then(ClientCommand.argument(
				"scene", IdentifierArgument.id(), context -> {
					Identifier id = context.getArgument("scene", Identifier.class);
					if (!PonderIndex.getSceneAccess().doScenesExistForId(id)) {
						Ponder.LOGGER.error("Could not find ponder scenes for item: " + id);
						return 0;
					}
					return openScreen(context, PonderUI.of(id));
				}
			)));
	}

	public static int openScreen(CommandContext<ClientSuggestionContext> context, NavigatableSimiScreen screen) {
		Minecraft.getInstance().schedule(() -> ScreenOpener.transitionTo(screen));
		return Command.SINGLE_SUCCESS;
	}
}
