package com.simibubi.create.fabric.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.brigadier.CommandDispatcher;
import com.simibubi.create.infrastructure.command.AllCommands;

import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

/**
 * Stands in for NeoForge's command registration event, so {@code /create} works without Fabric API.
 */
@Mixin(Commands.class)
public class CommandsMixin {
	@Inject(method = "registerVanillaCommands(Lcom/mojang/brigadier/CommandDispatcher;Lnet/minecraft/commands/Commands$CommandSelection;Lnet/minecraft/commands/CommandBuildContext;)V", at = @At("TAIL"))
	private static void create$registerCommands(
		CommandDispatcher<CommandSourceStack> dispatcher,
		Commands.CommandSelection selection,
		CommandBuildContext context,
		CallbackInfo ci
	) {
		AllCommands.register(dispatcher);
	}
}
