package com.simibubi.create.foundation.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.simibubi.create.compat.trainmap.XaeroTrainMap;

import net.minecraft.client.Minecraft;
import xaero.lib.client.graphics.XaeroBufferProvider;
import xaero.map.element.HoveredMapElementHolder;
import xaero.map.element.MapElementRenderHandler;
import xaero.map.graphics.renderer.multitexture.MultiTextureRenderTypeRendererProvider;
import xaero.map.gui.GuiMap;

/**
 * Picks up the world map's camera and zoom as Xaero hands them to its own map elements each frame. Reading them
 * here, rather than off the map screen, keeps Create from transforming that screen class, whose main method is too
 * big for NeoForge to rewrite.
 */
@Mixin(MapElementRenderHandler.class)
public class XaeroMapElementRenderHandlerMixin {
	@Inject(method = "render(Lxaero/map/gui/GuiMap;Lxaero/lib/client/graphics/XaeroBufferProvider;Lxaero/map/graphics/renderer/multitexture/MultiTextureRenderTypeRendererProvider;DDIIDDDDDFZLxaero/map/element/HoveredMapElementHolder;Lnet/minecraft/client/Minecraft;F)Lxaero/map/element/HoveredMapElementHolder;", at = @At("HEAD"), require = 0)
	private void captureCamera(
		GuiMap map,
		XaeroBufferProvider buffers,
		MultiTextureRenderTypeRendererProvider renderers,
		double cameraX,
		double cameraZ,
		int width,
		int height,
		double screenSizeBasedScale,
		double scale,
		double playerDimDiv,
		double mouseX,
		double mouseZ,
		float brightness,
		boolean cave,
		HoveredMapElementHolder<?, ?> hovered,
		Minecraft minecraft,
		float partialTicks,
		CallbackInfoReturnable<HoveredMapElementHolder<?, ?>> cir
	) {
		XaeroTrainMap.captureCamera(map, cameraX, cameraZ, scale);
	}
}
