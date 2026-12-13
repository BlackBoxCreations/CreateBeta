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

/**
 * Client-side questions only the loader can answer. Each loader registers one implementation in
 * {@code META-INF/services}.
 */
public interface IClientPlatformHelper {
	IClientPlatformHelper INSTANCE = Services.load(IClientPlatformHelper.class);

	/**
	 * The tint the loader's fluid rendering API gives this fluid, so fluids from other mods keep their colour in
	 * Create's renderers. Empty when the loader has no opinion and Create should use the fluid model's tint.
	 */
	OptionalInt fluidTint(
		Fluid fluid,
		DataComponentPatch components,
		@Nullable BlockAndTintGetter level,
		@Nullable BlockPos pos
	);

	/**
	 * Whether the loader registers this fluid's model itself, so Create must not add one. NeoForge does that for its
	 * milk, which old worlds' {@code minecraft:milk} points at Create's milk.
	 */
	default boolean loaderRegistersFluidModel(Fluid fluid) {
		return false;
	}

	/**
	 * A copy of a baked quad with new corners, UVs and material. Whatever the loader adds to a quad on top of that,
	 * like baked normals and colours, is carried over from the template, except that the normals are worked out
	 * again when {@code rotated} is set.
	 */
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

	/**
	 * A copy of a quad's material with a new layer, item render type and shading direction, keeping anything else the
	 * loader stores in it.
	 */
	MaterialInfo copyMaterial(
		MaterialInfo template,
		ChunkSectionLayer layer,
		RenderType itemRenderType,
		@Nullable Direction shadeDirectionOverride
	);

	/**
	 * Collects the parts of another mod's block model for a block in the world, letting the model look at the block's
	 * surroundings where the loader supports that.
	 */
	void collectParts(
		BlockStateModel model,
		BlockAndTintGetter level,
		BlockPos pos,
		BlockState state,
		RandomSource random,
		List<BlockStateModelPart> parts
	);
}
