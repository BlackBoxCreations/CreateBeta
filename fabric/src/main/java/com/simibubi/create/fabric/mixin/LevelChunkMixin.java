package com.simibubi.create.fabric.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.foundation.blockEntity.SyncedBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.storage.ValueInput;

@Mixin(LevelChunk.class)
public abstract class LevelChunkMixin {
	@WrapOperation(method = "lambda$replaceWithPacketData$0(Lnet/minecraft/util/ProblemReporter$ScopedCollector;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntityType;Lnet/minecraft/nbt/CompoundTag;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/BlockEntity;loadWithComponents(Lnet/minecraft/world/level/storage/ValueInput;)V"))
	private void handleUpdateTag(BlockEntity blockEntity, ValueInput view, Operation<Void> original) {
		if (blockEntity instanceof SyncedBlockEntity syncedBlockEntity) {
			syncedBlockEntity.handleUpdateTag(view);
		} else {
			original.call(blockEntity, view);
		}
	}
}
