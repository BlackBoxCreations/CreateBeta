package com.simibubi.create.fabric.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.trains.TrainHUD;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.Hud.ContextualInfo;

@Mixin(Hud.class)
public class HudMixin {
	@Shadow
	@Final
	private Minecraft minecraft;

	@WrapOperation(method = "extractHotbarAndDecorations(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Hud;nextContextualInfoState()Lnet/minecraft/client/gui/Hud$ContextualInfo;"))
	private ContextualInfo renderMainHud(
		Hud instance,
		Operation<ContextualInfo> original,
		@Local(argsOnly = true) GuiGraphicsExtractor graphics,
		@Local(argsOnly = true) DeltaTracker deltaTracker
	) {
		if (TrainHUD.renderOverlay(minecraft, graphics, deltaTracker)) {
			return ContextualInfo.EMPTY;
		}
		return original.call(instance);
	}
}
