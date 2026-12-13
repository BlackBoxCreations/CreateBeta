package com.simibubi.create.foundation.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.blaze3d.platform.Window;
import com.simibubi.create.Create;
import com.simibubi.create.compat.trainmap.XaeroTrainMap;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import xaero.map.gui.GuiMapSwitching;

/**
 * Draws the train map over Xaero's World Map. The map screen draws its dimension switching text right after the
 * map and its menus and just before its own buttons, which is exactly the layer the train map belongs on.
 */
@Mixin(GuiMapSwitching.class)
public class XaeroMapSwitchingMixin {
	@Unique
	private static boolean create$failedToRenderTrainMap;

	@Inject(method = "renderText(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/Minecraft;II)V", at = @At("RETURN"), require = 0)
	private void renderTrainMap(
		GuiGraphicsExtractor graphics,
		Minecraft minecraft,
		int width,
		int height,
		CallbackInfo ci
	) {
		if (create$failedToRenderTrainMap) {
			return;
		}
		try {
			Window window = minecraft.getWindow();
			int mouseX = Mth.floor(minecraft.mouseHandler.getScaledXPos(window));
			int mouseY = Mth.floor(minecraft.mouseHandler.getScaledYPos(window));
			XaeroTrainMap.onRender(graphics, mouseX, mouseY);
		} catch (Throwable e) {
			Create.LOGGER.error("Failed to render Xaero's World Map train map integration:", e);
			create$failedToRenderTrainMap = true;
		}
	}
}
