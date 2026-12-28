package com.simibubi.create.foundation.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.simibubi.create.foundation.render.CustomRenderPipeline;

@Mixin(RenderPipeline.class)
public class RenderPipelineMixin implements CustomRenderPipeline {
	@Unique
	private boolean solidBlend;

	@Override
	public boolean create$isSolidBlend() {
		return solidBlend;
	}

	@Override
	public void create$markSolidBlend() {
		solidBlend = true;
	}
}
