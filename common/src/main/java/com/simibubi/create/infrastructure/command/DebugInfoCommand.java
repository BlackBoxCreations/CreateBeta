package com.simibubi.create.infrastructure.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.simibubi.create.infrastructure.debugInfo.ServerDebugInfoPacket;

import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * Collects server and client details into the clipboard, for bug reports.
 */
public class DebugInfoCommand {
	public static ArgumentBuilder<CommandSourceStack, ?> register() {
		return Commands.literal("debuginfo").executes(ctx -> {
			ServerPlayer player = ctx.getSource().getPlayerOrException();
			player.sendSystemMessage(Component.translatable("create.command.debuginfo.sending"));
			CatnipServices.NETWORK.sendToClient(player, new ServerDebugInfoPacket(player));
			return Command.SINGLE_SUCCESS;
		});
	}
}
