package com.simibubi.create.neoforge.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.simibubi.create.content.equipment.symmetryWand.SymmetryHandler;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Mirrors a block a player broke through the wand of symmetry.
 */
@Mixin(ServerPlayerGameMode.class)
public class ServerPlayerGameModeMixin {
	@Shadow
	@Final
	protected ServerPlayer player;

	@Inject(method = "removeBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;ZLnet/minecraft/world/item/ItemStack;)Z", at = @At("RETURN"))
	private void onBlockDestroyed(
		BlockPos pos,
		BlockState state,
		boolean canHarvest,
		ItemStack toolStack,
		CallbackInfoReturnable<Boolean> cir
	) {
		if (cir.getReturnValueZ()) {
			SymmetryHandler.onBlockDestroyed(player, pos, state);
		}
	}
}
