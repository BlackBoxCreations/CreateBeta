package com.simibubi.create.infrastructure.render;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.renderer.block.dispatch.BlockStateModel;

public interface BreakingRenderStateInfo {
	void create$setRenderModel(@Nullable BlockStateModel model);

	@Nullable BlockStateModel create$getRenderModel();
}
