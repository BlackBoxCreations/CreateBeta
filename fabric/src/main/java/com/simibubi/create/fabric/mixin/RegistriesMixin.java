package com.simibubi.create.fabric.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.simibubi.create.Create;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;


@Mixin(Registries.class)
public class RegistriesMixin {
	@Inject(method = "elementsDirPath(Lnet/minecraft/resources/ResourceKey;)Ljava/lang/String;", at = @At("HEAD"), cancellable = true)
	private static void getPath(ResourceKey<? extends Registry<?>> registryKey, CallbackInfoReturnable<String> cir) {
		Identifier id = registryKey.identifier();
		if (id.getNamespace().equals(Create.ID)) {
			cir.setReturnValue(id.getPath());
		}
	}

	@Inject(method = "tagsDirPath(Lnet/minecraft/resources/ResourceKey;)Ljava/lang/String;", at = @At("HEAD"), cancellable = true)
	private static void getTagPath(ResourceKey<? extends Registry<?>> registryKey, CallbackInfoReturnable<String> cir) {
		Identifier id = registryKey.identifier();
		if (id.getNamespace().equals(Create.ID)) {
			cir.setReturnValue("tags/" + id.getPath());
		}
	}
}
