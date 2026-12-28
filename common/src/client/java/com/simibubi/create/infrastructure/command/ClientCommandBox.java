package com.simibubi.create.infrastructure.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.RootCommandNode;

import dev.engine_room.flywheel.impl.FlwCommands;
import net.createmod.ponder.command.PonderCommands;
import net.minecraft.client.multiplayer.ClientSuggestionContext;
import net.minecraft.commands.CommandBox;
import net.minecraft.commands.SuggestionBox;

public class ClientCommandBox extends CommandBox<ClientSuggestionContext> {
	public static final ClientCommandBox INSTANCE = new ClientCommandBox();

	private ClientCommandBox() {
		super(new CommandDispatcher<>());
		FlwCommands.registerClientCommands(dispatcher);
		PonderCommands.registerClient(dispatcher);
		AllClientCommands.registerClient(dispatcher);
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	public void addTo(SuggestionBox suggestions) {
		RootCommandNode root = suggestions.dispatcher.getRoot();
		for (CommandNode<ClientSuggestionContext> node : dispatcher.getRoot().getChildren()) {
			root.addChild(node);
		}
	}

	public boolean tryRun(String command, ClientSuggestionContext context) {
		ParseResults<ClientSuggestionContext> results = parseWithContext(command, context);
		if (!(results.getContext().getCommand() instanceof ClientCommand clientCommand)) {
			return false;
		}
		clientCommand.run(results, command);
		return true;
	}
}
