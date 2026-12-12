package com.simibubi.create.content.logistics.funnel;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.logistics.FlapStuffs;
import com.simibubi.create.content.logistics.FlapStuffs.FlapsRenderState;
import com.simibubi.create.content.logistics.funnel.AbstractFunnelBlock;
import com.simibubi.create.content.logistics.funnel.FunnelBlock;
import com.simibubi.create.content.logistics.funnel.FunnelBlockEntity;
import com.simibubi.create.content.logistics.funnel.FunnelRenderer.FunnelRenderState;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringRenderer;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringRenderer.FilterRenderState;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;

import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.math.VecHelper;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBufferRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class FunnelRenderer implements BlockEntityRenderer<FunnelBlockEntity, FunnelRenderState> {
	protected final ItemModelResolver itemModelManager;

	public FunnelRenderer(Context context) {
		itemModelManager = context.itemModelResolver();
	}

	@Override
	public FunnelRenderState createRenderState() {
		return new FunnelRenderState();
	}

	@Override
	public void extractRenderState(
		FunnelBlockEntity be,
		FunnelRenderState state,
		float tickProgress,
		Vec3 cameraPos,
		@Nullable CrumblingOverlay crumblingOverlay
	) {
		Level level = be.getLevel();
		if (!be.hasFlap() || VisualizationManager.supportsVisualization(level)) {
			BlockPos blockPos = be.getBlockPos();
			BlockState blockState = be.getBlockState();
			state.filter = FilteringRenderer.getFilterRenderState(
				be,
				blockState,
				itemModelManager,
				be.isVirtual() ? -1 : cameraPos.distanceToSqr(VecHelper.getCenterOf(blockPos))
			);
			if (state.filter != null) {
				state.blockPos = blockPos;
				state.blockState = blockState;
				state.blockEntityType = be.getType();
				state.lightCoords = SmartBlockEntityRenderer.getLightCoords(level, state.blockPos);
			}
			return;
		}
		SmartBlockEntityRenderer.extractBase(level, be, state, crumblingOverlay);
		AbstractFunnelBlock block = (AbstractFunnelBlock) state.blockState.getBlock();
		PartialModel partialModel =
			block instanceof FunnelBlock ? AllPartialModels.FUNNEL_FLAP : AllPartialModels.BELT_FUNNEL_FLAP;
		SuperByteBufferRenderState flapBuffer = CachedBuffers.partial(partialModel, state.blockState)
			.cardinalLighting(level).light(state.lightCoords).extractRenderState();
		state.flap = FlapStuffs.getFlapsRenderState(
			flapBuffer,
			FlapStuffs.FUNNEL_PIVOT,
			block.getFacing(state.blockState),
			be.flap.getValue(tickProgress),
			-be.getFlapOffset()
		);
		state.filter = FilteringRenderer.getFilterRenderState(
			be,
			state.blockState,
			itemModelManager,
			be.isVirtual() ? -1 : cameraPos.distanceToSqr(VecHelper.getCenterOf(state.blockPos))
		);
	}

	@Override
	public void submit(
		FunnelRenderState state,
		PoseStack matrices,
		SubmitNodeCollector queue,
		CameraRenderState cameraState
	) {
		if (state.filter != null) {
			state.filter.submit(state.blockState, queue, matrices, state.lightCoords);
		}
		if (state.flap != null) {
			state.flap.submit(matrices, queue);
		}
	}

	public static class FunnelRenderState extends BlockEntityRenderState {
		public @Nullable FilterRenderState filter;
		public @Nullable FlapsRenderState flap;
	}
}
