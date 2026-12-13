package com.simibubi.create.infrastructure.command;

import java.util.Collection;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.simibubi.create.content.contraptions.AssemblyException;
import com.simibubi.create.content.contraptions.IDisplayAssemblyExceptions;
import com.simibubi.create.infrastructure.command.HighlightPacket;

import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Outlines a block for players. Without a position it outlines the block that stopped the contraption the player is
 * looking at from assembling.
 */
public class HighlightCommand {
	public static ArgumentBuilder<CommandSourceStack, ?> register() {
		return Commands.literal("highlight").then(Commands.argument("pos", BlockPosArgument.blockPos())
			.then(Commands.argument("players", EntityArgument.players()).executes(ctx -> {
				Collection<ServerPlayer> players = EntityArgument.getPlayers(ctx, "players");
				BlockPos pos = BlockPosArgument.getLoadedBlockPos(ctx, "pos");
				HighlightPacket packet = new HighlightPacket(pos);
				for (ServerPlayer player : players) {
					CatnipServices.NETWORK.sendToClient(player, packet);
				}
				return players.size();
			})).executes(ctx -> {
				BlockPos pos = BlockPosArgument.getLoadedBlockPos(ctx, "pos");
				CatnipServices.NETWORK.sendToClient(ctx.getSource().getPlayerOrException(), new HighlightPacket(pos));
				return Command.SINGLE_SUCCESS;
			})).executes(ctx -> highlightAssemblyExceptionFor(ctx.getSource().getPlayerOrException(), ctx.getSource()));
	}

	private static void sendMissMessage(CommandSourceStack source) {
		source.sendSuccess(
			() -> Component.literal("Try looking at a Block that has failed to assemble a Contraption and try again."),
			true
		);
	}

	private static int highlightAssemblyExceptionFor(ServerPlayer player, CommandSourceStack source) {
		double distance = player.getAttributeValue(Attributes.BLOCK_INTERACTION_RANGE);
		Vec3 start = player.getEyePosition(1);
		Vec3 end = start.add(player.getViewVector(1).scale(distance));
		Level world = player.level();
		BlockHitResult ray = world.clip(new ClipContext(start, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
		if (ray.getType() == HitResult.Type.MISS) {
			sendMissMessage(source);
			return 0;
		}

		BlockEntity be = world.getBlockEntity(ray.getBlockPos());
		if (!(be instanceof IDisplayAssemblyExceptions display)) {
			sendMissMessage(source);
			return 0;
		}

		AssemblyException exception = display.getLastAssemblyException();
		if (exception == null) {
			sendMissMessage(source);
			return 0;
		}

		if (!exception.hasPosition()) {
			source.sendSuccess(() -> Component.literal("Can't highlight a specific position for this issue"), true);
			return Command.SINGLE_SUCCESS;
		}

		BlockPos p = exception.getPosition();
		String command = "/create highlight " + p.getX() + " " + p.getY() + " " + p.getZ();
		source.getServer().getCommands().performPrefixedCommand(source, command);
		return Command.SINGLE_SUCCESS;
	}
}
