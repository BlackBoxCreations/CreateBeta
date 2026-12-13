package com.simibubi.create.infrastructure.command;

import com.mojang.brigadier.builder.ArgumentBuilder;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BaseCommandBlock;
import net.minecraft.world.level.block.CommandBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.CommandBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.arguments.StringArgument;

/**
 * Find and replace across every command block in an area.
 */
public class ReplaceInCommandBlocksCommand {
	public static ArgumentBuilder<CommandSourceStack, ?> register() {
		return Commands.literal("replaceInCommandBlocks").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
			.then(Commands.argument("begin", BlockPosArgument.blockPos())
				.then(Commands.argument("end", BlockPosArgument.blockPos())
					.then(Commands.argument("toReplace", StringArgument.string())
						.then(Commands.argument("replaceWith", StringArgument.string()).executes(ctx -> {
							doReplace(
								ctx.getSource(),
								BlockPosArgument.getLoadedBlockPos(ctx, "begin"),
								BlockPosArgument.getLoadedBlockPos(ctx, "end"),
								StringArgument.getString(ctx, "toReplace"),
								StringArgument.getString(ctx, "replaceWith")
							);
							return 1;
						})))));
	}

	private static void doReplace(CommandSourceStack source, BlockPos from, BlockPos to, String toReplace, String replaceWith) {
		ServerLevel world = source.getLevel();
		int blocks = 0;
		for (BlockPos pos : BlockPos.betweenClosed(from, to)) {
			BlockState blockState = world.getBlockState(pos);
			if (!(blockState.getBlock() instanceof CommandBlock)) {
				continue;
			}
			BlockEntity blockEntity = world.getBlockEntity(pos);
			if (!(blockEntity instanceof CommandBlockEntity commandBlockEntity)) {
				continue;
			}
			BaseCommandBlock commandBlock = commandBlockEntity.getCommandBlock();
			String command = commandBlock.getCommand();
			if (command.contains(toReplace)) {
				blocks++;
			}
			commandBlock.setCommand(command.replaceAll(toReplace, replaceWith));
			commandBlockEntity.setChanged();
			world.sendBlockUpdated(pos, blockState, blockState, 2);
		}

		int replaced = blocks;
		if (replaced == 0) {
			source.sendSuccess(() -> Component.literal("Couldn't find \"" + toReplace + "\" anywhere."), true);
			return;
		}
		source.sendSuccess(() -> Component.literal("Replaced occurrences in " + replaced + " blocks."), true);
	}
}
