package com.simibubi.create.fabric.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.fabricmc.fabric.api.client.model.loading.v1.wrapper.WrapperBlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;

@Mixin(WrapperBlockStateModel.class)
public interface WrapperBlockStateModelAccessor {
	@Accessor(value = "wrapped", remap = false)
	BlockStateModel getWrapped();
}
