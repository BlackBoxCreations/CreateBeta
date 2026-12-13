package com.simibubi.create.neoforge.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.simibubi.create.foundation.item.ItemPlacementSoundContext;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Lets an item that places a block choose the placement sound, on NeoForge's position-aware sound calls.
 */
@Mixin(BlockItem.class)
public class BlockItemMixin {
	@WrapOperation(method = "place(Lnet/minecraft/world/item/context/BlockPlaceContext;)Lnet/minecraft/world/InteractionResult;", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getSoundType(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/world/level/block/SoundType;"))
	private SoundType checkSound(
		BlockState instance,
		LevelReader level,
		BlockPos pos,
		Entity entity,
		Operation<SoundType> original,
		@Local(argsOnly = true) BlockPlaceContext placeContext,
		@Share("group") LocalRef<ItemPlacementSoundContext> group
	) {
		if (placeContext instanceof ItemPlacementSoundContext context) {
			group.set(context);
			return null;
		}
		return original.call(instance, level, pos, entity);
	}

	@WrapOperation(method = "place(Lnet/minecraft/world/item/context/BlockPlaceContext;)Lnet/minecraft/world/InteractionResult;", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/BlockItem;getPlaceSound(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Player;)Lnet/minecraft/sounds/SoundEvent;"))
	private SoundEvent getGroup(
		BlockItem instance,
		BlockState blockState,
		Level level,
		BlockPos pos,
		Player player,
		Operation<SoundEvent> original,
		@Share("group") LocalRef<ItemPlacementSoundContext> group
	) {
		ItemPlacementSoundContext context = group.get();
		if (context != null) {
			SoundEvent sound = context.getSound();
			if (sound != null) {
				return sound;
			}
		}
		return original.call(instance, blockState, level, pos, player);
	}

	@WrapOperation(method = "place(Lnet/minecraft/world/item/context/BlockPlaceContext;)Lnet/minecraft/world/InteractionResult;", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/SoundType;getVolume()F"))
	private float getVolume(
		SoundType instance,
		Operation<Float> original,
		@Share("group") LocalRef<ItemPlacementSoundContext> group
	) {
		if (instance == null) {
			return group.get().getVolume();
		}
		return original.call(instance);
	}

	@WrapOperation(method = "place(Lnet/minecraft/world/item/context/BlockPlaceContext;)Lnet/minecraft/world/InteractionResult;", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/SoundType;getPitch()F"))
	private float getPitch(
		SoundType instance,
		Operation<Float> original,
		@Share("group") LocalRef<ItemPlacementSoundContext> group
	) {
		if (instance == null) {
			return group.get().getPitch();
		}
		return original.call(instance);
	}
}
