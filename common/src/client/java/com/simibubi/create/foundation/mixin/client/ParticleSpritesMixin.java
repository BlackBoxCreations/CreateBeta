package com.simibubi.create.foundation.mixin.client;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.data.AtlasIds;

@Mixin(targets = "net.minecraft.client.particle.ParticleResources$MutableSpriteSet")
public class ParticleSpritesMixin {
	@Shadow
	private List<TextureAtlasSprite> sprites;

	@Inject(method = {
		"get(II)Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;",
		"get(Lnet/minecraft/util/RandomSource;)Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;",
		"first()Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;"
	}, at = @At("HEAD"))
	private void create$useMissingTexture(CallbackInfoReturnable<TextureAtlasSprite> cir) {
		if (sprites == null) {
			sprites = List.of(Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.PARTICLES).missingSprite());
		}
	}
}
