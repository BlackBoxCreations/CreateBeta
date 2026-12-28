package com.simibubi.create.infrastructure.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.simibubi.create.foundation.utility.CameraAngleAnimationService;
import com.simibubi.create.foundation.utility.CameraAngleAnimationService.Mode;
import com.simibubi.create.foundation.utility.CameraAngleAnimationService.ModeArgument;

import net.minecraft.client.multiplayer.ClientSuggestionContext;
import net.minecraft.commands.arguments.FloatArgument;

public class CameraAngleCommand {
	public static LiteralArgumentBuilder<ClientSuggestionContext> register() {
		return ClientCommand.literal("angle").then(ClientCommand.literal("yaw").then(ClientCommand.argument(
			"degrees", FloatArgument.floatArg(), context -> {
				CameraAngleAnimationService.setYawTarget(FloatArgument.getFloat(context, "degrees"));
				return Command.SINGLE_SUCCESS;
			}
		))).then(ClientCommand.literal("pitch").then(ClientCommand.argument(
			"degrees", FloatArgument.floatArg(), context -> {
				CameraAngleAnimationService.setPitchTarget(FloatArgument.getFloat(context, "degrees"));
				return Command.SINGLE_SUCCESS;
			}
		))).then(ClientCommand.literal("mode").then(ClientCommand.argument(
			"mode", ModeArgument.INSTANCE.toBrigadier(), context -> {
				CameraAngleAnimationService.setAnimationMode(context.getArgument("mode", Mode.class));
				return Command.SINGLE_SUCCESS;
			}
		).then(ClientCommand.argument(
			"speed", FloatArgument.floatArg(0), context -> {
				CameraAngleAnimationService.setAnimationMode(context.getArgument("mode", Mode.class));
				CameraAngleAnimationService.setAnimationSpeed(FloatArgument.getFloat(context, "speed"));
				return Command.SINGLE_SUCCESS;
			}
		))));
	}
}
