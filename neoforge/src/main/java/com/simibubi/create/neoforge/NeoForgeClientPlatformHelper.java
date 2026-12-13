package com.simibubi.create.neoforge;

import java.util.List;
import java.util.OptionalInt;

import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

import com.simibubi.create.infrastructure.fluids.FluidUnits;
import com.simibubi.create.platform.IClientPlatformHelper;

import net.minecraft.client.Minecraft;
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
import net.minecraft.world.level.material.FluidState;

import net.neoforged.neoforge.client.fluid.FluidTintSource;
import net.neoforged.neoforge.client.model.quad.BakedNormals;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.FluidStack;

public class NeoForgeClientPlatformHelper implements IClientPlatformHelper {
	/**
	 * NeoForge keeps a fluid's tint on its fluid model, and lets it depend on the stack's components.
	 */
	@Override
	public OptionalInt fluidTint(
		Fluid fluid,
		DataComponentPatch components,
		@Nullable BlockAndTintGetter level,
		@Nullable BlockPos pos
	) {
		FluidState state = fluid.defaultFluidState();
		FluidTintSource tint = Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(state).fluidTintSource();
		if (tint == null) {
			return OptionalInt.empty();
		}
		if (level != null && pos != null) {
			return OptionalInt.of(tint.colorInWorld(state, state.createLegacyBlock(), level, pos));
		}
		return OptionalInt.of(tint.colorAsStack(new FluidStack(fluid, FluidUnits.BUCKET, components)));
	}

	@Override
	public boolean loaderRegistersFluidModel(Fluid fluid) {
		return NeoForgeMod.MILK.asOptional().filter(milk -> milk == fluid).isPresent();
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
		BakedNormals normals = rotated ? BakedNormals.of(BakedNormals.computeQuadNormal(
			position0,
			position1,
			position2,
			position3
		)) : template.bakedNormals();
		return new BakedQuad(
			position0,
			position1,
			position2,
			position3,
			packedUV0,
			packedUV1,
			packedUV2,
			packedUV3,
			direction,
			materialInfo,
			normals,
			template.bakedColors()
		);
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
			template.lightEmission(),
			template.ambientOcclusion()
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
		model.collectParts(level, pos, state, random, parts);
	}
}
