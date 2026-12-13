package com.simibubi.create.foundation.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.simibubi.create.content.kinetics.deployer.DeployerHandler;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/**
 * Hands items a block pops out while a deployer is using it, berries for one, to the deployer instead of the world.
 */
@Mixin(Block.class)
public class BlockMixin {
	@WrapWithCondition(method = "popResource(Lnet/minecraft/world/level/Level;Ljava/util/function/Supplier;Lnet/minecraft/world/item/ItemStack;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
	private static boolean catchForDeployer(Level level, Entity entity) {
		List<ItemEntity> drops = DeployerHandler.CAPTURED_BLOCK_DROPS_VIEW.get(entity.blockPosition());
		if (drops != null) {
			drops.add((ItemEntity) entity);
			return false;
		}
		return true;
	}
}
