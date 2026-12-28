package com.simibubi.create.foundation.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.Create;
import com.simibubi.create.compat.trainmap.XaeroTrainMap;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import xaero.map.gui.GuiMapSwitching;

@Mixin(GuiMapSwitching.class)
public class XaeroMapSwitchingMixin {
	@Unique
	private static boolean create$failedToRenderTrainMap;

	@Inject(method = "renderText(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/Minecraft;IIII)V", at = @At("RETURN"), require = 0)
	private void renderTrainMap(
		GuiGraphicsExtractor graphics,
		Minecraft minecraft,
		int mouseX,
		int mouseY,
		int width,
		int height,
		CallbackInfo ci
	) {
		if (create$failedToRenderTrainMap) {
			return;
		}
		try {
			XaeroTrainMap.onRender(graphics, mouseX, mouseY);
		} catch (Throwable e) {
			Create.LOGGER.error("Failed to render Xaero's World Map train map integration:", e);
			create$failedToRenderTrainMap = true;
		}
	}
}
