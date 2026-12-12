package com.simibubi.create.fabric.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.foundation.KeyInputHandler;

import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;

/**
 * The fifth return of {@code keyPress} ends the key release branch and its tail ends the press branch, both just after
 * the key mappings are updated. NeoForge sends its key input event from that same point instead.
 */
@Mixin(KeyboardHandler.class)
public class KeyboardHandlerMixin {
	@Shadow
	@Final
	private Minecraft minecraft;

	@Inject(method = "keyPress(JILnet/minecraft/client/input/KeyEvent;)V", at = @At(value = "RETURN", ordinal = 4))
	private void onKeyReleased(long handle, int action, KeyEvent event, CallbackInfo ci) {
		KeyInputHandler.onKey(minecraft, event, false);
	}

	@Inject(method = "keyPress(JILnet/minecraft/client/input/KeyEvent;)V", at = @At("TAIL"))
	private void onKey(long handle, int action, KeyEvent event, CallbackInfo ci) {
		KeyInputHandler.onKey(minecraft, event, true);
	}
}
