package com.simibubi.create.fabric.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.CreateClient;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.BuiltinRegistryBuilder;

/**
 * Without Fabric API the client registries freeze in the game's main method, before any client entrypoint runs, so
 * Create fills them here, after vanilla's entries. With Fabric API they stay open until the client entrypoints are
 * done and Create fills them from its own.
 */
@Mixin(BuiltinRegistryBuilder.class)
public class ClientRegistryBuilderMixin {
	@Shadow
	@Final
	private WritableRegistry<WritableRegistry<?>> registry;

	@Inject(method = "freeze()V", at = @At("HEAD"))
	private void create$beforeClientFreeze(CallbackInfo ci) {
		if (create$isClientRoot() && !FabricLoader.getInstance().isModLoaded("fabric-api")) {
			CreateClient.registerClientContent();
		}
	}

	@Unique
	private boolean create$isClientRoot() {
		return registry.key().identifier().equals(ClientRegistries.ROOT_REGISTRY_NAME);
	}
}
