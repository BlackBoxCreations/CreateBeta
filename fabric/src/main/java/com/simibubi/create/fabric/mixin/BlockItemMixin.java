package com.simibubi.create.fabric.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.foundation.item.ItemPlacementSoundContext;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Lets an item that places a block choose the placement sound, volume and pitch.
 */
@Mixin(BlockItem.class)
public class BlockItemMixin {
	@WrapOperation(method = "place(Lnet/minecraft/world/item/context/BlockPlaceContext;)Lnet/minecraft/world/InteractionResult;", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getSounds(Lnet/minecraft/world/level/LevelReader;)Lnet/minecraft/world/level/block/sounds/BlockSoundSet;"))
	private BlockSoundSet placementSounds(
		BlockState instance,
		LevelReader level,
		Operation<BlockSoundSet> original,
		@Local(argsOnly = true) BlockPlaceContext placeContext
	) {
		BlockSoundSet sounds = original.call(instance, level);
		if (placeContext instanceof ItemPlacementSoundContext context) {
			return context.apply(sounds);
		}
		return sounds;
	}
}
