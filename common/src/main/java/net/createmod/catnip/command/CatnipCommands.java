package net.createmod.catnip.command;

import java.util.Collections;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;

/**
 * Brigadier helpers for command aliases like {@code /c} and {@code /create u}.
 */
public class CatnipCommands {
	/**
	 * Builds a literal that behaves like {@code destination} under another name. Brigadier redirects drop the
	 * argument-less form of a command, so the node is copied instead.
	 */
	public static <S> LiteralCommandNode<S> buildRedirect(String alias, LiteralCommandNode<S> destination) {
		LiteralArgumentBuilder<S> builder = LiteralArgumentBuilder.<S>literal(alias).requires(destination.getRequirement())
			.forward(destination.getRedirect(), destination.getRedirectModifier(), destination.isFork())
			.executes(destination.getCommand());
		for (CommandNode<S> child : destination.getChildren()) {
			builder.then(child);
		}
		return builder.build();
	}

	/**
	 * Adds everything under {@code root} to the shortcut command, creating the shortcut if nobody has yet.
	 */
	public static <S> void createOrAddToShortcut(CommandDispatcher<S> dispatcher, String shortcut, LiteralCommandNode<S> root) {
		CommandNode<S> node = dispatcher.findNode(Collections.singleton(shortcut));
		if (node != null) {
			for (CommandNode<S> child : root.getChildren()) {
				node.addChild(child);
			}
			return;
		}
		dispatcher.getRoot().addChild(buildRedirect(shortcut, root));
	}
}
