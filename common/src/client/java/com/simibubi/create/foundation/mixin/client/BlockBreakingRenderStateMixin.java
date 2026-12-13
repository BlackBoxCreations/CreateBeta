package com.simibubi.create.foundation.mixin.client;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import com.simibubi.create.infrastructure.render.BreakingRenderStateInfo;

import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.state.level.BlockBreakingRenderState;

@Mixin(BlockBreakingRenderState.class)
public class BlockBreakingRenderStateMixin implements BreakingRenderStateInfo {
	@Unique
	private @Nullable BlockStateModel model;

	@Override
	public void create$setRenderModel(@Nullable BlockStateModel model) {
		this.model = model;
	}

	@Override
	public @Nullable BlockStateModel create$getRenderModel() {
		return model;
	}
}
