package com.simibubi.create.foundation.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.infrastructure.gui.OpenCreateMenuButton;

import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

@Mixin({TitleScreen.class, PauseScreen.class})
public abstract class CreateMenuButtonMixin extends Screen {
	protected CreateMenuButtonMixin(Component title) {
		super(title);
	}

	@Inject(method = "init()V", at = @At("TAIL"))
	private void create$addMenuButton(CallbackInfo ci) {
		OpenCreateMenuButton.addTo(this, children(), this::addRenderableWidget);
	}
}
