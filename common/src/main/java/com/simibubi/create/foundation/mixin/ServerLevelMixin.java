package com.simibubi.create.foundation.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.foundation.block.NeighborUpdateListeningBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.redstone.CollectingNeighborUpdater;
import net.minecraft.world.level.redstone.NeighborUpdater;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.storage.WritableLevelData;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin extends Level {
	protected ServerLevelMixin(
		WritableLevelData properties,
		ResourceKey<Level> registryRef,
		RegistryAccess registryManager,
		Holder<DimensionType> dimensionEntry,
		boolean isClient,
		boolean debugWorld,
		long seed,
		int maxChainedNeighborUpdates
	) {
		super(
			properties,
			registryRef,
			registryManager,
			dimensionEntry,
			isClient,
			debugWorld,
			seed,
			maxChainedNeighborUpdates
		);
	}

	@Unique
	private void updateNeighbor(BlockPos pos, Direction direction, Block sourceBlock) {
		BlockPos target = pos.relative(direction);
		BlockState state = getBlockState(target);
		if (state.getBlock() instanceof NeighborUpdateListeningBlock block) {
			block.neighborUpdate(state, (ServerLevel) (Object) this, target, sourceBlock, pos, false);
		}
	}

	@Inject(method = "updateNeighborsAt(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;Lnet/minecraft/world/level/redstone/Orientation;)V", at = @At("HEAD"))
	private void updateNeighborsAlways(BlockPos pos, Block sourceBlock, Orientation orientation, CallbackInfo ci) {
		if (neighborUpdater instanceof CollectingNeighborUpdater) {
			return;
		}
		for (Direction direction : NeighborUpdater.UPDATE_ORDER) {
			updateNeighbor(pos, direction, sourceBlock);
		}
	}

	@Inject(method = "updateNeighborsAtExceptFromFacing(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;Lnet/minecraft/core/Direction;Lnet/minecraft/world/level/redstone/Orientation;)V", at = @At("HEAD"))
	private void updateNeighborsExcept(
		BlockPos pos,
		Block blockObject,
		Direction skipDirection,
		Orientation orientation,
		CallbackInfo ci
	) {
		if (neighborUpdater instanceof CollectingNeighborUpdater) {
			return;
		}
		for (Direction direction : NeighborUpdater.UPDATE_ORDER) {
			if (direction == skipDirection) {
				continue;
			}
			updateNeighbor(pos, direction, blockObject);
		}
	}
}
