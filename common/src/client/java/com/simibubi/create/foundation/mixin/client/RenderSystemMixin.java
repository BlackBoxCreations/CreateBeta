package com.simibubi.create.foundation.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;

import dev.engine_room.flywheel.backend.engine.uniform.FogUniforms;
import dev.engine_room.flywheel.backend.gl.GlCompat;

@Mixin(RenderSystem.class)
public class RenderSystemMixin {
	@Inject(method = "initRenderer(Lcom/mojang/renderpearl/api/device/GpuDevice;)V", at = @At("RETURN"), remap = false)
	private static void flywheel$onInitRenderer(CallbackInfo ci) {
		GlCompat.init();
	}

	@Inject(method = "setShaderFog(Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;)V", at = @At("RETURN"))
	private static void flywheel$onSetShaderFog(GpuBufferSlice fog, CallbackInfo ci) {
		FogUniforms.update(fog);
	}
}
