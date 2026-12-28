package com.simibubi.create.fabric.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.decoration.copycat.CopycatBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.BlockAndLightGetter;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(LightCoordsUtil.class)
public class LightCoordsUtilMixin {
	@WrapOperation(method = "getLightCoords(Lnet/minecraft/util/LightCoordsUtil$BrightnessGetter;Lnet/minecraft/world/level/BlockAndLightGetter;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)I", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getLightEmission()I"))
	private static int getLuminance(
		BlockState state,
		Operation<Integer> original,
		@Local(argsOnly = true) BlockAndLightGetter level,
		@Local(argsOnly = true) BlockPos pos
	) {
		if (state.getBlock() instanceof CopycatBlock block) {
			return block.getLuminance(level, pos);
		}
		return original.call(state);
	}
}
