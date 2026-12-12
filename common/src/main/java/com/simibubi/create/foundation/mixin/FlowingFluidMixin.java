package com.simibubi.create.foundation.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.waterwheel.WaterWheelStructuralBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;

/**
 * Keeps water resting on top of a water wheel from running off along the wheel's axis, so a wheel fed from above
 * holds its water instead of spilling it over the sides. Since 1.21.2 the direct spread checks canMaybePassThrough
 * on its own, and canPassThrough calls it too, so this one hook covers both.
 */
@Mixin(FlowingFluid.class)
public class FlowingFluidMixin {
	@Inject(method = "canMaybePassThrough(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/material/FluidState;)Z", at = @At("HEAD"), cancellable = true)
	private void stayOnWaterWheel(
		BlockGetter level,
		BlockPos sourcePos,
		BlockState sourceState,
		Direction direction,
		BlockPos testPos,
		BlockState testState,
		FluidState testFluidState,
		CallbackInfoReturnable<Boolean> cir
	) {
		if (direction.getAxis() == Direction.Axis.Y) {
			return;
		}
		BlockPos belowPos = sourcePos.below();
		BlockState belowState = level.getBlockState(belowPos);
		if (AllBlocks.WATER_WHEEL_STRUCTURAL.has(belowState)) {
			if (AllBlocks.WATER_WHEEL_STRUCTURAL.get().stillValid(level, belowPos, belowState, false)) {
				belowState = level.getBlockState(WaterWheelStructuralBlock.getMaster(level, belowPos, belowState));
			}
		} else if (!AllBlocks.WATER_WHEEL.has(belowState)) {
			return;
		}
		if (belowState.getBlock() instanceof IRotate rotate && rotate.getRotationAxis(belowState) == direction.getAxis()) {
			cir.setReturnValue(false);
		}
	}
}
