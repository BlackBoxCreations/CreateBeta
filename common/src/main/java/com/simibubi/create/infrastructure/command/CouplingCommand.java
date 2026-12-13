package com.simibubi.create.infrastructure.command;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.simibubi.create.AllSynchedDatas;
import com.simibubi.create.content.contraptions.minecart.CouplingHandler;
import com.simibubi.create.content.contraptions.minecart.capability.CapabilityMinecartController;
import com.simibubi.create.content.contraptions.minecart.capability.MinecartController;

import net.createmod.catnip.data.Iterate;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.commands.CommandPermissionLevels;

/**
 * Adds and removes minecart couplings without a wrench.
 */
public class CouplingCommand {
	public static final SimpleCommandExceptionType ONLY_MINECARTS_ALLOWED = new SimpleCommandExceptionType(Component.literal(
		"Only Minecarts can be coupled"));
	public static final SimpleCommandExceptionType SAME_DIMENSION = new SimpleCommandExceptionType(Component.literal(
		"Minecarts have to be in the same Dimension"));
	public static final DynamicCommandExceptionType TWO_CARTS = new DynamicCommandExceptionType(count -> Component.literal(
		"Your selector targeted " + count + " entities. You can only couple 2 Minecarts at a time."));

	public static ArgumentBuilder<CommandSourceStack, ?> register() {
		return Commands.literal("coupling").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
			.then(Commands.literal("add")
				.then(Commands.argument("cart1", EntityArgument.entity())
					.then(Commands.argument("cart2", EntityArgument.entity()).executes(ctx -> couple(
						ctx.getSource(),
						EntityArgument.getEntity(ctx, "cart1"),
						EntityArgument.getEntity(ctx, "cart2")
					))))
				.then(Commands.argument("carts", EntityArgument.entities()).executes(ctx -> {
					Collection<? extends Entity> entities = EntityArgument.getEntities(ctx, "carts");
					if (entities.size() != 2) {
						throw TWO_CARTS.create(entities.size());
					}
					List<? extends Entity> carts = new ArrayList<>(entities);
					return couple(ctx.getSource(), carts.get(0), carts.get(1));
				})))
			.then(Commands.literal("remove")
				.then(Commands.argument("cart1", EntityArgument.entity())
					.then(Commands.argument("cart2", EntityArgument.entity()).executes(ctx -> decouple(
						ctx.getSource(),
						EntityArgument.getEntity(ctx, "cart1"),
						EntityArgument.getEntity(ctx, "cart2")
					)))))
			.then(Commands.literal("removeAll")
				.then(Commands.argument("cart", EntityArgument.entity()).executes(ctx -> {
					MinecartController controller = controllerOf(ctx.getSource(), EntityArgument.getEntity(ctx, "cart"));
					if (controller == null) {
						return 0;
					}
					int couplings = couplingCount(controller);
					controller.decouple();
					ctx.getSource().sendSuccess(() -> Component.literal("Removed " + couplings + " couplings from the Minecart"), true);
					return couplings;
				})));
	}

	private static int couple(CommandSourceStack source, Entity cart1, Entity cart2) throws CommandSyntaxException {
		if (!(cart1 instanceof AbstractMinecart) || !(cart2 instanceof AbstractMinecart)) {
			throw ONLY_MINECARTS_ALLOWED.create();
		}
		if (cart1.level() != cart2.level()) {
			throw SAME_DIMENSION.create();
		}
		Player player = source.getEntity() instanceof Player p ? p : null;
		CouplingHandler.tryToCoupleCarts(player, cart1.level(), cart1.getId(), cart2.getId());
		return Command.SINGLE_SUCCESS;
	}

	private static int decouple(CommandSourceStack source, Entity cart1, Entity cart2) throws CommandSyntaxException {
		if (!(cart2 instanceof AbstractMinecart)) {
			throw ONLY_MINECARTS_ALLOWED.create();
		}
		MinecartController controller = controllerOf(source, cart1);
		if (controller == null) {
			return 0;
		}

		for (boolean main : Iterate.trueAndFalse) {
			UUID coupledCart = controller.getCoupledCart(main);
			if (coupledCart == null || !coupledCart.equals(cart2.getUUID())) {
				continue;
			}
			MinecartController other = CapabilityMinecartController.getIfPresent(cart1.level(), coupledCart);
			if (other == null) {
				return 0;
			}
			controller.removeConnection(main);
			other.removeConnection(!main);
			return Command.SINGLE_SUCCESS;
		}

		source.sendSuccess(() -> Component.literal("The specified Carts are not coupled"), true);
		return 0;
	}

	/**
	 * The cart's coupling controller, or null after telling the caller it has no couplings.
	 */
	private static MinecartController controllerOf(CommandSourceStack source, Entity cart) throws CommandSyntaxException {
		if (!(cart instanceof AbstractMinecart)) {
			throw ONLY_MINECARTS_ALLOWED.create();
		}
		Optional<MinecartController> controller = AllSynchedDatas.MINECART_CONTROLLER.get(cart);
		if (controller.isEmpty() || couplingCount(controller.get()) == 0) {
			source.sendSuccess(() -> Component.literal("Minecart has no Couplings Attached"), true);
			return null;
		}
		return controller.get();
	}

	private static int couplingCount(MinecartController controller) {
		return (controller.isConnectedToCoupling() ? 1 : 0) + (controller.isLeadingCoupling() ? 1 : 0);
	}
}
