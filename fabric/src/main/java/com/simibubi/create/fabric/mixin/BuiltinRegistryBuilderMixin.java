package com.simibubi.create.fabric.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.Create;
import com.simibubi.create.fabric.FabricGameHelper;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.BuiltinRegistryBuilder;
import net.minecraft.core.registries.Registries;

/**
 * Hooks the moment the game's built-in registries freeze, after vanilla has filled them. Without Fabric API no mod
 * entrypoint has run by then, so Create registers its content here; with it, Create already did in its entrypoint
 * and Fabric API freezes later. Either way the registries Create made are baked right after.
 */
@Mixin(BuiltinRegistryBuilder.class)
public class BuiltinRegistryBuilderMixin {
	@Shadow
	@Final
	private WritableRegistry<WritableRegistry<?>> registry;

	@Inject(method = "freeze()V", at = @At("HEAD"))
	private void create$beforeFreeze(CallbackInfo ci) {
		if (create$isGameRoot() && !FabricLoader.getInstance().isModLoaded("fabric-api")) {
			Create.register();
		}
	}

	@Inject(method = "freeze()V", at = @At("TAIL"))
	private void create$afterFreeze(CallbackInfo ci) {
		if (create$isGameRoot()) {
			FabricGameHelper.bakeRegistries();
		}
	}

	@Unique
	private boolean create$isGameRoot() {
		return registry.key().identifier().equals(Registries.ROOT_REGISTRY_NAME);
	}
}
