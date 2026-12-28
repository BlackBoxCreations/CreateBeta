package dev.engine_room.flywheel.lib.model.baked;

import java.util.function.BiFunction;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;

import dev.engine_room.flywheel.api.material.Material;
import dev.engine_room.flywheel.lib.internal.FlwLibXplat;
import dev.engine_room.flywheel.lib.model.ModelUtil;
import dev.engine_room.flywheel.lib.model.SimpleModel;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.core.BlockPos;

public final class BlockModelBuilder {
	final BlockAndTintGetter level;
	final @Nullable Iterable<BlockPos> positions;
	@Nullable PoseStack poseStack;
	boolean renderFluids;
	@Nullable BlockMaterialFunction materialFunc;

	public BlockModelBuilder(BlockAndTintGetter level, Iterable<BlockPos> positions) {
		this.level = level;
		this.positions = positions;
	}

	public BlockModelBuilder(BlockAndTintGetter level) {
		this.level = level;
		positions = null;
	}

	public BlockModelBuilder poseStack(@Nullable PoseStack poseStack) {
		this.poseStack = poseStack;
		return this;
	}

	public BlockModelBuilder renderFluids(boolean renderFluids) {
		this.renderFluids = renderFluids;
		return this;
	}

	@Deprecated(forRemoval = true)
	public BlockModelBuilder materialFunc(@Nullable BiFunction<ChunkSectionLayer, Boolean, @Nullable Material> materialFunc) {
		if (materialFunc != null) {
			this.materialFunc = (chunkRenderType, shaded, ambientOcclusion) -> materialFunc.apply(
				chunkRenderType,
				shaded
			);
		} else {
			this.materialFunc = null;
		}
		return this;
	}

	public BlockModelBuilder materialFunc(@Nullable BlockMaterialFunction materialFunc) {
		this.materialFunc = materialFunc;
		return this;
	}

	public SimpleModel build() {
		if (materialFunc == null) {
			materialFunc = ModelUtil::getMaterial;
		}
		if (positions == null) {
			FlwLibXplat.INSTANCE.buildSingleBlockModelBuilder(this);
		}
		return FlwLibXplat.INSTANCE.buildBlockModelBuilder(this);
	}
}