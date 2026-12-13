package com.simibubi.create.neoforge.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.foundation.item.ItemPlacementSoundContext;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Lets an item that places a block choose the placement sound, volume and pitch, on NeoForge's position-aware sound
 * calls.
 */
@Mixin(BlockItem.class)
public class BlockItemMixin {
	@WrapOperation(method = "place(Lnet/minecraft/world/item/context/BlockPlaceContext;)Lnet/minecraft/world/InteractionResult;", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getSounds(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/world/level/block/sounds/BlockSoundSet;"))
	private BlockSoundSet placementSounds(
		BlockState instance,
		LevelReader level,
		BlockPos pos,
		Entity entity,
		Operation<BlockSoundSet> original,
		@Local(argsOnly = true) BlockPlaceContext placeContext
	) {
		BlockSoundSet sounds = original.call(instance, level, pos, entity);
		if (placeContext instanceof ItemPlacementSoundContext context) {
			return context.apply(sounds);
		}
		return sounds;
	}

	@WrapOperation(method = "place(Lnet/minecraft/world/item/context/BlockPlaceContext;)Lnet/minecraft/world/InteractionResult;", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/BlockItem;getPlaceSound(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Player;)Lnet/minecraft/core/Holder;"))
	private Holder<SoundEvent> placementSound(
		BlockItem instance,
		BlockState state,
		Level level,
		BlockPos pos,
		Player player,
		Operation<Holder<SoundEvent>> original,
		@Local(argsOnly = true) BlockPlaceContext placeContext
	) {
		if (placeContext instanceof ItemPlacementSoundContext context && context.getSound() != null) {
			return Holder.direct(context.getSound());
		}
		return original.call(instance, state, level, pos, player);
	}
}
