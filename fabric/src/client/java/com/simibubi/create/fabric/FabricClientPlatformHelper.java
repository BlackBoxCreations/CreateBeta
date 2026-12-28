package com.simibubi.create.fabric;

import java.util.List;
import java.util.OptionalInt;

import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

import com.simibubi.create.foundation.model.BakedModelHelper;
import com.simibubi.create.platform.IClientPlatformHelper;

import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.loader.api.FabricLoader;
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

public class FabricClientPlatformHelper implements IClientPlatformHelper {
	private static final boolean FLUID_RENDERING = FabricLoader.getInstance().isModLoaded("fabric-transfer-api-v1");

	@Override
	public OptionalInt fluidTint(
		Fluid fluid,
		DataComponentPatch components,
		@Nullable BlockAndTintGetter level,
		@Nullable BlockPos pos
	) {
		if (!FLUID_RENDERING) {
			return OptionalInt.empty();
		}
		return OptionalInt.of(FluidVariantRendering.getColor(FluidVariant.of(fluid, components), level, pos));
	}

	@Override
	public BakedQuad copyQuad(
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
	) {
		BakedQuad quad = new BakedQuad(
			position0,
			position1,
			position2,
			position3,
			packedUV0,
			packedUV1,
			packedUV2,
			packedUV3,
			direction,
			materialInfo
		);
		if (!rotated) {
			BakedModelHelper.setNormals(quad, template);
		}
		return quad;
	}

	@Override
	public MaterialInfo copyMaterial(
		MaterialInfo template,
		ChunkSectionLayer layer,
		RenderType itemRenderType,
		@Nullable Direction shadeDirectionOverride
	) {
		return new MaterialInfo(
			template.sprite(),
			layer,
			itemRenderType,
			template.itemGlintRenderType(),
			template.itemGlintSpecialRenderType(),
			template.tintIndex(),
			shadeDirectionOverride,
			template.lightEmission()
		);
	}

	@Override
	public void collectParts(
		BlockStateModel model,
		BlockAndTintGetter level,
		BlockPos pos,
		BlockState state,
		RandomSource random,
		List<BlockStateModelPart> parts
	) {
		model.collectParts(random, parts);
	}
}
