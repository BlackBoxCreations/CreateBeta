package com.simibubi.create.fabric.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.foundation.block.BouncinessControlBlock;
import com.simibubi.create.foundation.block.SoundControlBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(Entity.class)
public abstract class EntityMixin implements SyncedDataHolder {
	@Shadow
	private Level level;

	@WrapOperation(method = "playStepSound(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getSounds(Lnet/minecraft/world/level/LevelReader;)Lnet/minecraft/world/level/block/sounds/BlockSoundSet;"))
	private BlockSoundSet getStepSound(
		BlockState state,
		LevelReader reader,
		Operation<BlockSoundSet> original,
		@Local(argsOnly = true) BlockPos pos
	) {
		if (state.getBlock() instanceof SoundControlBlock block) {
			return block.getSoundGroup(level, pos);
		}
		return original.call(state, reader);
	}

	@WrapOperation(method = "restituteMovementAfterCollisions(Lnet/minecraft/world/level/block/state/BlockState;ZZLnet/minecraft/world/phys/Vec3;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getBlockBounciness(Lnet/minecraft/world/level/block/Block;)D"))
	private double getBlockBounciness(
		Entity instance,
		Block onBlock,
		Operation<Double> original,
		@Local(argsOnly = true) BlockState effectState
	) {
		if (onBlock instanceof BouncinessControlBlock block && block.skipBounciness(effectState)) {
			return 0;
		}
		return original.call(instance, onBlock);
	}
}
