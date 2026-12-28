package com.simibubi.create.infrastructure.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.simibubi.create.content.trains.CameraDistanceModifier;

import net.minecraft.client.multiplayer.ClientSuggestionContext;
import net.minecraft.commands.arguments.FloatArgument;

public class CameraDistanceCommand {
	public static LiteralArgumentBuilder<ClientSuggestionContext> register() {
		return ClientCommand.literal("camera").then(ClientCommand.literal(
			"reset", context -> {
				CameraDistanceModifier.zoomOut(1);
				return Command.SINGLE_SUCCESS;
			}
		)).then(ClientCommand.argument(
			"multiplier", FloatArgument.floatArg(1), context -> {
				CameraDistanceModifier.zoomOut(FloatArgument.getFloat(context, "multiplier"));
				return Command.SINGLE_SUCCESS;
			}
		));
	}
}
