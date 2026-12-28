package com.simibubi.create.foundation.mixin.client;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.AllItems;
import com.simibubi.create.CreateClient;
import com.simibubi.create.content.equipment.armor.CardboardArmorStealthOverlay;
import com.simibubi.create.content.equipment.armor.RemainingAirOverlay;
import com.simibubi.create.content.equipment.blueprint.BlueprintOverlayRenderer;
import com.simibubi.create.content.equipment.goggles.GoggleOverlayRenderer;
import com.simibubi.create.content.equipment.toolbox.ToolboxHandlerClient;
import com.simibubi.create.content.redstone.link.controller.LinkedControllerClientHandler;
import com.simibubi.create.content.trains.track.TrackPlacementOverlay;

import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.placement.PlacementClient;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

@Mixin(Hud.class)
public class HudMixin {
	@Shadow
	@Final
	private Minecraft minecraft;

	@Inject(method = "extractCrosshair(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V", at = @At("TAIL"))
	private void extractCrosshair(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
		PlacementClient.onRenderCrosshairOverlay(
			minecraft,
			graphics,
			AnimationTickHolder.getPartialTicksUI(deltaTracker)
		);
	}

	@Inject(method = "extractItemHotbar(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V", at = @At("TAIL"))
	private void extractItemHotbar(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
		CreateClient.VALUE_SETTINGS_HANDLER.render(minecraft, graphics);
		TrackPlacementOverlay.render(minecraft, graphics);
		GoggleOverlayRenderer.renderOverlay(minecraft, graphics, deltaTracker);
		BlueprintOverlayRenderer.renderOverlay(minecraft, graphics);
		LinkedControllerClientHandler.renderOverlay(minecraft, graphics);
		CreateClient.SCHEMATIC_HANDLER.render(minecraft, graphics, deltaTracker);
		ToolboxHandlerClient.renderOverlay(minecraft, graphics);
	}

	@Inject(method = "extractAirBubbles(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/entity/player/Player;III)V", at = @At("TAIL"))
	private void extractAirBubbles(
		GuiGraphicsExtractor graphics,
		Player player,
		int vehicleHearts,
		int yLineAir,
		int xRight,
		CallbackInfo ci
	) {
		RemainingAirOverlay.render(minecraft, graphics);
	}

	@WrapOperation(method = "extractCameraOverlays(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Hud;extractTextureOverlay(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/resources/Identifier;F)V", ordinal = 0))
	private void renderMiscOverlays(
		Hud instance,
		GuiGraphicsExtractor graphics,
		Identifier texture,
		float alpha,
		Operation<Void> original,
		@Local(argsOnly = true) DeltaTracker deltaTracker,
		@Local ItemStack item
	) {
		if (AllItems.CARDBOARD_HELMET.isIn(item)) {
			original.call(instance, graphics, texture, CardboardArmorStealthOverlay.getOverlayOpacity(deltaTracker));
		} else {
			original.call(instance, graphics, texture, alpha);
		}
	}
}
