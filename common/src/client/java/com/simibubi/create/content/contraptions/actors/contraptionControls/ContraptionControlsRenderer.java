package com.simibubi.create.content.contraptions.actors.contraptionControls;

import org.jetbrains.annotations.UnknownNullability;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.contraptions.actors.contraptionControls.ContraptionControlsBlock;
import com.simibubi.create.content.contraptions.actors.contraptionControls.ContraptionControlsBlockEntity;
import com.simibubi.create.content.contraptions.actors.contraptionControls.ContraptionControlsRenderer.ContraptionControlsRenderState;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringRenderer;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringRenderer.FilterRenderState;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;

import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.createmod.catnip.math.AngleHelper;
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
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class ContraptionControlsRenderer implements BlockEntityRenderer<ContraptionControlsBlockEntity, ContraptionControlsRenderState> {
	protected final ItemModelResolver itemModelManager;

	public ContraptionControlsRenderer(Context context) {
		itemModelManager = context.itemModelResolver();
	}

	@Override
	public ContraptionControlsRenderState createRenderState() {
		return new ContraptionControlsRenderState();
	}

	@Override
	public void extractRenderState(
		ContraptionControlsBlockEntity be,
		ContraptionControlsRenderState state,
		float tickProgress,
		Vec3 cameraPos,
		@Nullable CrumblingOverlay crumblingOverlay
	) {
		Level level = be.getLevel();
		if (VisualizationManager.supportsVisualization(level)) {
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
				state.lightCoords = SmartBlockEntityRenderer.getLightCoords(be.getLevel(), blockPos);
				state.blockEntityType = be.getType();
				Direction facing = blockState.getValue(ContraptionControlsBlock.FACING).getOpposite();
				Vec3 buttonMovementAxis = VecHelper.rotate(
					new Vec3(0, 1, -0.325),
					AngleHelper.horizontalAngle(facing),
					Axis.Y
				);
				state.buttonMovement = buttonMovementAxis.scale(-0.07f + -1 / 24.0f * be.button.getValue(tickProgress));
			}
			return;
		}
		SmartBlockEntityRenderer.extractBase(level, be, state, crumblingOverlay);
		state.filter = FilteringRenderer.getFilterRenderState(
			be,
			state.blockState,
			itemModelManager,
			be.isVirtual() ? -1 : cameraPos.distanceToSqr(VecHelper.getCenterOf(state.blockPos))
		);
		Direction facing = state.blockState.getValue(ContraptionControlsBlock.FACING).getOpposite();
		Vec3 buttonMovementAxis = VecHelper.rotate(new Vec3(0, 1, -0.325), AngleHelper.horizontalAngle(facing), Axis.Y);
		state.buttonMovement = buttonMovementAxis.scale(-0.07f + -1 / 24.0f * be.button.getValue(tickProgress));
		state.buttonOffset = buttonMovementAxis.scale(0.07f);
		CardinalLighting cardinalLighting = SmartBlockEntityRenderer.getCardinalLighting(level);
		state.button = CachedBuffers.partialFacing(
			AllPartialModels.CONTRAPTION_CONTROLS_BUTTON,
			state.blockState,
			facing
		).cardinalLighting(cardinalLighting).light(state.lightCoords).extractRenderState();
		int i = (int) be.indicator.getValue(tickProgress) / 45 % 8 + 8;
		state.indicator = CachedBuffers.partialFacing(
			AllPartialModels.CONTRAPTION_CONTROLS_INDICATOR.get(i % 8),
			state.blockState,
			facing
		).cardinalLighting(cardinalLighting).light(state.lightCoords).extractRenderState();
	}

	@Override
	public void submit(
		ContraptionControlsRenderState state,
		PoseStack matrices,
		SubmitNodeCollector queue,
		CameraRenderState cameraState
	) {
		if (state.button != null) {
			matrices.pushPose();
			Pose pose = matrices.last();
			Vec3 offset = state.buttonMovement;
			pose.translate((float) offset.x, (float) offset.y, (float) offset.z);
			if (state.filter != null) {
				state.filter.submit(state.blockState, queue, matrices, state.lightCoords);
			}
			offset = state.buttonOffset;
			pose.translate((float) offset.x, (float) offset.y, (float) offset.z);
			state.button.submit(matrices, queue);
			matrices.popPose();
			state.indicator.submit(matrices, queue);
		} else if (state.filter != null) {
			matrices.translate(state.buttonMovement);
			state.filter.submit(state.blockState, queue, matrices, state.lightCoords);
		}
	}

	public static class ContraptionControlsRenderState extends BlockEntityRenderState {
		public @Nullable FilterRenderState filter;
		public @UnknownNullability Vec3 buttonMovement;
		public @UnknownNullability Vec3 buttonOffset;
		public @Nullable SuperByteBufferRenderState button;
		public @UnknownNullability SuperByteBufferRenderState indicator;
	}
}
