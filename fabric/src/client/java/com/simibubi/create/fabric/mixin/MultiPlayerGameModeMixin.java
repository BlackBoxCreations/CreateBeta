package com.simibubi.create.fabric.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.equipment.clipboard.ClipboardValueSettingsHandler;
import com.simibubi.create.foundation.block.BreakControlBlock;
import com.simibubi.create.foundation.events.CommonEvents;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

@Mixin(MultiPlayerGameMode.class)
public class MultiPlayerGameModeMixin {
	@Shadow
	@Final
	private Minecraft minecraft;

	@WrapOperation(method = "lambda$startDestroyBlock$1(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;I)Lnet/minecraft/network/protocol/Packet;", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;destroyBlock(Lnet/minecraft/core/BlockPos;)Z"))
	private boolean onLeftClick2(
		MultiPlayerGameMode instance,
		BlockPos pos,
		Operation<Boolean> original,
		@Local(argsOnly = true) Direction direction
	) {
		if (ClipboardValueSettingsHandler.leftClickToPaste(
			minecraft.level,
			minecraft.player,
			minecraft.player.getMainHandItem(),
			direction,
			pos
		)) {
			return false;
		}
		return original.call(instance, pos);
	}

	@WrapOperation(method = "destroyBlock(Lnet/minecraft/core/BlockPos;)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"))
	private boolean breakBlock(
		Level world,
		BlockPos pos,
		BlockState blockState,
		int updateFlags,
		Operation<Boolean> original,
		@Local BlockState oldState,
		@Local Block oldBlock
	) {
		if (oldBlock instanceof BreakControlBlock controlBlock && !controlBlock.onDestroyedByPlayer(
			oldState,
			world,
			pos,
			minecraft.player
		)) {
			return false;
		}
		return original.call(world, pos, blockState, updateFlags);
	}

	/**
	 * A right click on a block reaches Create where NeoForge fires its right click block event on the client.
	 */
	@Inject(method = "performUseItemOn(Lnet/minecraft/client/player/LocalPlayer;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/phys/BlockHitResult;)Lnet/minecraft/world/InteractionResult;", at = @At(value = "FIELD", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;localPlayerMode:Lnet/minecraft/world/level/GameType;", ordinal = 0), cancellable = true)
	private void onRightClickBlock(LocalPlayer player, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir, @Local ItemStack stack) {
		InteractionResult result = CommonEvents.onRightClickBlock(minecraft.level, player, stack, hand, hit);
		if (result != null) {
			cir.setReturnValue(result);
		}
	}
}
