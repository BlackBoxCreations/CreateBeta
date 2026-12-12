package com.simibubi.create.neoforge.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.simibubi.create.infrastructure.model.WrapperBlockStateModel;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Hands NeoForge's level-aware model hooks to Create's models, which already know how to build themselves from the
 * block's surroundings. NeoForge's block renderer, block particles and breaking overlay all go through these.
 */
@Mixin(WrapperBlockStateModel.class)
public abstract class WrapperBlockStateModelMixin implements BlockStateModel {
	@Shadow
	public abstract void addPartsWithInfo(
		BlockAndTintGetter world,
		BlockPos pos,
		BlockState state,
		RandomSource random,
		List<BlockStateModelPart> parts
	);

	@Shadow
	public abstract boolean needUpdateTerrainParticle();

	@Shadow
	public abstract Material.Baked particleMaterialWithInfo(BlockAndTintGetter world, BlockPos pos, BlockState state);

	@Override
	public void collectParts(
		BlockAndTintGetter level,
		BlockPos pos,
		BlockState state,
		RandomSource random,
		List<BlockStateModelPart> parts
	) {
		addPartsWithInfo(level, pos, state, random, parts);
	}

	@Override
	public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) {
		if (needUpdateTerrainParticle()) {
			return particleMaterialWithInfo(level, WrapperBlockStateModel.findPos(level, pos, state), state);
		}
		return particleMaterial();
	}
}
