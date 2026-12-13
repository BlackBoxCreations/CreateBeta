package com.simibubi.create.infrastructure.command;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.ControlledContraptionEntity;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.world.entity.Entity;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.arguments.IntegerArgument;

/**
 * Seats any entity on any other one, including a specific seat of a contraption.
 */
public class PassengerCommand {
	static ArgumentBuilder<CommandSourceStack, ?> register() {
		return Commands.literal("passenger").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
			.then(Commands.argument("rider", EntityArgument.entity())
				.then(Commands.argument("vehicle", EntityArgument.entity()).executes(ctx -> {
					run(EntityArgument.getEntity(ctx, "vehicle"), EntityArgument.getEntity(ctx, "rider"), 0);
					return 1;
				}).then(Commands.argument("seatIndex", IntegerArgument.integer(0)).executes(ctx -> {
					run(
						EntityArgument.getEntity(ctx, "vehicle"),
						EntityArgument.getEntity(ctx, "rider"),
						IntegerArgument.getInteger(ctx, "seatIndex")
					);
					return 1;
				}))));
	}

	private static void run(Entity vehicle, Entity rider, int index) {
		if (vehicle == rider || rider instanceof CarriageContraptionEntity || rider instanceof ControlledContraptionEntity) {
			return;
		}
		if (vehicle instanceof AbstractContraptionEntity contraptionEntity) {
			if (contraptionEntity.getContraption().getSeats().size() > index) {
				contraptionEntity.addSittingPassenger(rider, index);
			}
			return;
		}
		rider.startRiding(vehicle, true, true);
	}
}
