package com.simibubi.create.foundation.mixin.client;

import java.util.Set;
import java.util.SortedSet;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.google.common.collect.Sets;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.AllExtensions;
import com.simibubi.create.foundation.block.SoundControlBlock;
import com.simibubi.create.foundation.block.render.BlockDestructionProgressExtension;
import com.simibubi.create.foundation.block.render.MultiPosDestructionHandler;

import dev.engine_room.flywheel.impl.visualization.VisualizationEventHandler;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.BlockDestructionProgress;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.storage.WritableLevelData;

@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin extends Level {
	@Shadow
	@Final
	private Long2ObjectMap<SortedSet<BlockDestructionProgress>> destructionProgress;

	private ClientLevelMixin(
		WritableLevelData levelData,
		ResourceKey<Level> dimension,
		RegistryAccess registryAccess,
		Holder<DimensionType> dimensionTypeRegistration,
		boolean isClientSide,
		int maxChainedNeighborUpdates
	) {
		super(
			levelData,
			dimension,
			registryAccess,
			dimensionTypeRegistration,
			isClientSide,
			maxChainedNeighborUpdates
		);
	}

	@Inject(method = "addEntity(Lnet/minecraft/world/entity/Entity;)V", at = @At("HEAD"))
	private void addEntity(CallbackInfo ci, @Local(argsOnly = true) Entity entity) {
		VisualizationEventHandler.onEntityJoinLevel((ClientLevel) (Object) this, entity);
	}

	@Inject(method = "destroyBlockProgress(ILnet/minecraft/core/BlockPos;I)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/BlockDestructionProgress;updateTick(J)V"))
	private void onDestroyBlockProgress(
		int id,
		BlockPos pos,
		int progress,
		CallbackInfo ci,
		@Local BlockDestructionProgress progressObj
	) {
		BlockState state = getBlockState(pos);
		MultiPosDestructionHandler handler = AllExtensions.MULTI_POS.get(state.getBlock());
		if (handler != null) {
			Set<BlockPos> extraPositions = handler.getExtraPositions((ClientLevel) (Object) this, pos, state, progress);
			if (extraPositions != null) {
				extraPositions.remove(pos);
				((BlockDestructionProgressExtension) progressObj).create$setExtraPositions(extraPositions);
				for (BlockPos extraPos : extraPositions) {
					destructionProgress.computeIfAbsent(extraPos.asLong(), l -> Sets.newTreeSet()).add(progressObj);
				}
			}
		}
	}

	@Inject(method = "removeProgress(Lnet/minecraft/server/level/BlockDestructionProgress;)V", at = @At("RETURN"))
	private void onRemoveProgress(BlockDestructionProgress block, CallbackInfo ci) {
		Set<BlockPos> extraPositions = ((BlockDestructionProgressExtension) block).create$getExtraPositions();
		if (extraPositions != null) {
			for (BlockPos extraPos : extraPositions) {
				long l = extraPos.asLong();
				Set<BlockDestructionProgress> set = destructionProgress.get(l);
				if (set != null) {
					set.remove(block);
					if (set.isEmpty()) {
						destructionProgress.remove(l);
					}
				}
			}
		}
	}

	@WrapOperation(method = "playBreakingSound(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getSounds(Lnet/minecraft/world/level/LevelReader;)Lnet/minecraft/world/level/block/sounds/BlockSoundSet;"), require = 0)
	private BlockSoundSet getHitSound(
		BlockState state,
		LevelReader reader,
		Operation<BlockSoundSet> original,
		@Local(argsOnly = true) BlockPos pos
	) {
		if (state.getBlock() instanceof SoundControlBlock block) {
			return block.getSoundGroup(this, pos);
		}
		return original.call(state, reader);
	}

	/**
	 * The same on NeoForge, whose hit sound asks the position-aware overload.
	 */
	@WrapOperation(method = "playBreakingSound(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getSounds(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/world/level/block/sounds/BlockSoundSet;"), require = 0)
	private BlockSoundSet getHitSoundAt(
		BlockState state,
		LevelReader reader,
		BlockPos pos,
		Entity entity,
		Operation<BlockSoundSet> original
	) {
		if (state.getBlock() instanceof SoundControlBlock block) {
			return block.getSoundGroup(this, pos);
		}
		return original.call(state, reader, pos, entity);
	}
}
