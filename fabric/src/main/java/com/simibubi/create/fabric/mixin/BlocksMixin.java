package com.simibubi.create.fabric.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.api.registry.CreateRegisterPlugin;

import net.minecraft.world.level.block.Blocks;

@Mixin(Blocks.class)
public class BlocksMixin {
	@Inject(method = "lambda$static$435()V", at = @At("HEAD"))
	private static void register(CallbackInfo ci) {
		CreateRegisterPlugin.registerBlock();
	}
}
