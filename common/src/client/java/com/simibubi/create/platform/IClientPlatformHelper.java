package com.simibubi.create.platform;

import java.util.List;
import java.util.OptionalInt;

import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

import com.simibubi.create.platform.Services;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.BakedQuad.MaterialInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;

public interface IClientPlatformHelper {
	IClientPlatformHelper INSTANCE = Services.load(IClientPlatformHelper.class);

	OptionalInt fluidTint(
		Fluid fluid,
		DataComponentPatch components,
		@Nullable BlockAndTintGetter level,
		@Nullable BlockPos pos
	);

	default boolean loaderRegistersFluidModel(Fluid fluid) {
		return false;
	}

	BakedQuad copyQuad(
		BakedQuad template,
		Vector3fc position0,
		Vector3fc position1,
		Vector3fc position2,
		Vector3fc position3,
		long packedUV0,
		long packedUV1,
		long packedUV2,
		long packedUV3,
		Direction direction,
		MaterialInfo materialInfo,
		boolean rotated
	);

	MaterialInfo copyMaterial(
		MaterialInfo template,
		ChunkSectionLayer layer,
		RenderType itemRenderType,
		@Nullable Direction shadeDirectionOverride
	);

	void collectParts(
		BlockStateModel model,
		BlockAndTintGetter level,
		BlockPos pos,
		BlockState state,
		RandomSource random,
		List<BlockStateModelPart> parts
	);
}
