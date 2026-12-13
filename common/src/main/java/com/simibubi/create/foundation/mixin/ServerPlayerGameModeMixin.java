package com.simibubi.create.foundation.mixin;

import java.util.Objects;
import java.util.stream.Stream;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.equipment.clipboard.ClipboardValueSettingsHandler;
import com.simibubi.create.content.equipment.extendoGrip.ExtendoGripItem;
import com.simibubi.create.content.equipment.tool.CardboardSwordItem;
import com.simibubi.create.content.equipment.zapper.ZapperInteractionHandler;
import com.simibubi.create.content.kinetics.crank.HandCrankBlock;
import com.simibubi.create.content.kinetics.simpleRelays.CogwheelBlockItem;
import com.simibubi.create.content.logistics.funnel.FunnelItem;
import com.simibubi.create.content.redstone.analogLever.AnalogLeverBlock;
import com.simibubi.create.content.redstone.displayLink.ClickToLinkBlockItem;
import com.simibubi.create.content.redstone.link.controller.LinkedControllerItem;
import com.simibubi.create.infrastructure.click.ServerRightClickHandle;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

@Mixin(ServerPlayerGameMode.class)
public class ServerPlayerGameModeMixin {
	@Shadow
	protected ServerLevel level;

	@Shadow
	@Final
	protected ServerPlayer player;

	@Inject(method = "useItemOn(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/phys/BlockHitResult;)Lnet/minecraft/world/InteractionResult;", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;getMainHandItem()Lnet/minecraft/world/item/ItemStack;", ordinal = 0), cancellable = true)
	private void onItemUseFirst(
		ServerPlayer player,
		Level world,
		ItemStack stack,
		InteractionHand hand,
		BlockHitResult hit,
		CallbackInfoReturnable<InteractionResult> cir,
		@Local BlockPos pos
	) {
		Stream.<ServerRightClickHandle>of(
				LinkedControllerItem::onItemUseFirst,
				CogwheelBlockItem::onItemUseFirst
			).map(handler -> handler.onRightClickBlock(world, player, stack, hand, hit, pos)).filter(Objects::nonNull)
			.findFirst().ifPresent(cir::setReturnValue);
	}

	@Inject(method = "handleBlockBreakAction(Lnet/minecraft/core/BlockPos;Lnet/minecraft/network/protocol/game/ServerboundPlayerActionPacket$Action;Lnet/minecraft/core/Direction;II)V", at = @At("HEAD"), cancellable = true)
	private void leftClick(
		BlockPos pos,
		ServerboundPlayerActionPacket.Action action,
		Direction direction,
		int maxY,
		int sequence,
		CallbackInfo ci
	) {
		ItemStack stack = player.getMainHandItem();
		if (ZapperInteractionHandler.leftClickingBlocksWithTheZapperSelectsTheBlock(
			player,
			stack
		) || ClipboardValueSettingsHandler.leftClickToPaste(level, player, stack, direction, pos)) {
			ci.cancel();
		} else if (action == ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK) {
			CardboardSwordItem.cardboardSwordsMakeNoiseOnClick(player, pos);
		}
	}

	@WrapOperation(method = "useItemOn(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/phys/BlockHitResult;)Lnet/minecraft/world/InteractionResult;", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;isSecondaryUseActive()Z"))
	private boolean shouldCancelInteraction(
		ServerPlayer instance,
		Operation<Boolean> original,
		@Local(argsOnly = true) Level world,
		@Local(argsOnly = true) ItemStack stack,
		@Local(argsOnly = true) InteractionHand hand,
		@Local BlockPos pos,
		@Local BlockState state
	) {
		if (original.call(instance)) {
			return !(HandCrankBlock.onBlockActivated(hand, state, stack) || AnalogLeverBlock.onBlockActivated(
				hand,
				state,
				stack
			) || ExtendoGripItem.shouldInteraction(player, hand, stack));
		}
		return FunnelItem.funnelItemAlwaysPlacesWhenUsed(stack) || ClickToLinkBlockItem.linkableItemAlwaysPlacesWhenUsed(world,
			pos,
			stack
		);
	}

	@WrapOperation(method = "destroyBlock(Lnet/minecraft/core/BlockPos;)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;mineBlock(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Player;)V"))
	private void postMine(
		ItemStack stack,
		Level level,
		BlockState state,
		BlockPos pos,
		Player owner,
		Operation<Void> original
	) {
		original.call(stack, level, state, pos, owner);
		if (!level.isClientSide() && state.getDestroySpeed(level, pos) != 0) {
			ExtendoGripItem.postMine(owner, stack);
		}
	}

	@WrapOperation(method = "useItemOn(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/phys/BlockHitResult;)Lnet/minecraft/world/InteractionResult;", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;useOn(Lnet/minecraft/world/item/context/UseOnContext;)Lnet/minecraft/world/InteractionResult;", ordinal = 1))
	private InteractionResult interactBlock(
		ItemStack stack,
		UseOnContext context,
		Operation<InteractionResult> original
	) {
		InteractionResult result = original.call(stack, context);
		if (result.consumesAction() && stack.getItem() instanceof BlockItem) {
			ExtendoGripItem.postPlace(context.getPlayer());
		}
		return result;
	}

}