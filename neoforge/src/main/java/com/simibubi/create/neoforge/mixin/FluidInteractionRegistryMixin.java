package com.simibubi.create.neoforge.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.simibubi.create.infrastructure.fluids.FluidInteractionRegistry;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

@Mixin(targets = "net.neoforged.neoforge.fluids.FluidInteractionRegistry")
public class FluidInteractionRegistryMixin {
	@ModifyReturnValue(method = "canInteract(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)Z", at = @At("RETURN"))
	private static boolean createReactions(boolean reacted, Level level, BlockPos pos) {
		return reacted || FluidInteractionRegistry.canInteract(level, pos);
	}
}
