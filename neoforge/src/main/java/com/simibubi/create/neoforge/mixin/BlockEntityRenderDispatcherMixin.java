package com.simibubi.create.neoforge.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.trains.track.TrackBlockEntity;
import com.simibubi.create.foundation.blockEntity.CachedRenderBBBlockEntity;

import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;

/**
 * NeoForge culls each block entity by its renderer's bounding box, which defaults to the block itself. Create's block
 * entities know how far they draw (a curved track, a mixer's head over the basin), so their own box is used instead.
 */
@Mixin(BlockEntityRenderDispatcher.class)
public class BlockEntityRenderDispatcherMixin {
	@WrapOperation(method = "tryExtractRenderState(Lnet/minecraft/world/level/block/entity/BlockEntity;FLnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;ZLnet/minecraft/client/renderer/culling/Frustum;)Lnet/minecraft/client/renderer/blockentity/state/BlockEntityRenderState;", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/blockentity/BlockEntityRenderer;getRenderBoundingBox(Lnet/minecraft/world/level/block/entity/BlockEntity;)Lnet/minecraft/world/phys/AABB;"))
	private AABB create$renderBounds(BlockEntityRenderer<BlockEntity, ?> renderer, BlockEntity blockEntity, Operation<AABB> original) {
		if (blockEntity instanceof TrackBlockEntity) {
			return AABB.INFINITE;
		}
		if (blockEntity instanceof CachedRenderBBBlockEntity cached) {
			return cached.getRenderBoundingBox();
		}
		return original.call(renderer, blockEntity);
	}
}
