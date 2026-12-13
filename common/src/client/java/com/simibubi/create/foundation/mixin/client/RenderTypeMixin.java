package com.simibubi.create.foundation.mixin.client;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.simibubi.create.foundation.render.CustomRenderPipeline;

import net.createmod.catnip.render.CustomRenderType;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;

@Mixin(RenderType.class)
public class RenderTypeMixin implements CustomRenderType {
	@Shadow
	@Final
	private RenderPipeline nonOitPipeline;
	@Unique
	private boolean solidBlend;
	@Unique
	private boolean priority;

	@Inject(method = "<init>", at = @At("TAIL"))
	private void init(String name, RenderSetup state, CallbackInfo ci) {
		solidBlend = ((CustomRenderPipeline) nonOitPipeline).create$isSolidBlend();
	}

	@Inject(method = "hasBlending()Z", at = @At("HEAD"), cancellable = true)
	private void skipBlendCheck(CallbackInfoReturnable<Boolean> cir) {
		if (solidBlend) {
			cir.setReturnValue(false);
		}
	}

	@Override
	public boolean create$isPriority() {
		return priority;
	}

	@Override
	public void create$markPriority() {
		priority = true;
	}
}
