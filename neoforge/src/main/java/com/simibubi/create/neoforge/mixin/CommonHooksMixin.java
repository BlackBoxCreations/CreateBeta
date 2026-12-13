package com.simibubi.create.neoforge.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.simibubi.create.content.contraptions.glue.SuperGlueHandler;
import com.simibubi.create.content.equipment.symmetryWand.SymmetryHandler;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;

import net.neoforged.neoforge.common.CommonHooks;

/**
 * Lets super glue and the wand of symmetry react to a block a player placed, once NeoForge's placement events have
 * let it stand.
 */
@Mixin(CommonHooks.class)
public class CommonHooksMixin {
	@Inject(method = "onPlaceItemIntoWorld(Lnet/minecraft/world/item/context/UseOnContext;)Lnet/minecraft/world/InteractionResult;", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/Item;useOn(Lnet/minecraft/world/item/context/UseOnContext;)Lnet/minecraft/world/InteractionResult;"))
	private static void cacheState(
		UseOnContext context,
		CallbackInfoReturnable<InteractionResult> cir,
		@Share("place") LocalRef<BlockPlaceContext> place
	) {
		if (context.getItemInHand().getItem() instanceof BlockItem && !context.getLevel().isClientSide()) {
			place.set(new BlockPlaceContext(context));
		}
	}

	@Inject(method = "onPlaceItemIntoWorld(Lnet/minecraft/world/item/context/UseOnContext;)Lnet/minecraft/world/InteractionResult;", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;awardStat(Lnet/minecraft/stats/Stat;)V"))
	private static void useOnBlock(
		UseOnContext context,
		CallbackInfoReturnable<InteractionResult> cir,
		@Share("place") LocalRef<BlockPlaceContext> place
	) {
		BlockPlaceContext placementContext = place.get();
		Player player = context.getPlayer();
		if (placementContext != null && player != null) {
			ServerLevel world = (ServerLevel) context.getLevel();
			BlockPos pos = placementContext.getClickedPos();
			SuperGlueHandler.glueListensForBlockPlacement(world, player, pos);
			if (!context.getItemInHand().components.has(DataComponents.CONSUMABLE)) {
				SymmetryHandler.onBlockPlaced(world, player, pos, placementContext);
			}
		}
	}
}
