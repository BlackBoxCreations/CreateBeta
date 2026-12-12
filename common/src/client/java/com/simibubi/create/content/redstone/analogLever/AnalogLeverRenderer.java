package com.simibubi.create.content.redstone.analogLever;

import org.jetbrains.annotations.UnknownNullability;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.Radians;
import com.simibubi.create.content.redstone.analogLever.AnalogLeverBlock;
import com.simibubi.create.content.redstone.analogLever.AnalogLeverBlockEntity;
import com.simibubi.create.content.redstone.analogLever.AnalogLeverRenderer.AnalogLeverRenderState;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;

import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBufferRenderState;
import net.createmod.catnip.theme.Color;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.phys.Vec3;

public class AnalogLeverRenderer implements BlockEntityRenderer<AnalogLeverBlockEntity, AnalogLeverRenderState> {
	public AnalogLeverRenderer(Context context) {
	}

	@Override
	public AnalogLeverRenderState createRenderState() {
		return new AnalogLeverRenderState();
	}

	@Override
	public void extractRenderState(
		AnalogLeverBlockEntity be,
		AnalogLeverRenderState state,
		float tickProgress,
		Vec3 cameraPos,
		@Nullable CrumblingOverlay crumblingOverlay
	) {
		Level world = SmartBlockEntityRenderer.extractBase(be, state, crumblingOverlay);
		CardinalLighting cardinalLighting = SmartBlockEntityRenderer.getCardinalLighting(world);
		float level = be.clientState.getValue(tickProgress) / 15;
		state.level = level;
		int lightCoords = state.lightCoords;
		BlockState blockState = state.blockState;
		state.handle = CachedBuffers.partial(AllPartialModels.ANALOG_LEVER_HANDLE, blockState)
			.cardinalLighting(cardinalLighting).light(lightCoords).extractRenderState();
		AttachFace face = blockState.getValue(AnalogLeverBlock.FACE);
		if (face != AttachFace.FLOOR) {
			state.xRadians = face == AttachFace.WALL ? Radians.DEG_90 : Radians.DEG_180;
		}
		state.yRadians = Radians.horizontal(blockState.getValue(AnalogLeverBlock.FACING));
		int color = Color.mixColors(0xFF2C0300, 0xFFCD0000, level);
		state.indicator = CachedBuffers.partial(AllPartialModels.ANALOG_LEVER_INDICATOR, blockState)
			.cardinalLighting(cardinalLighting).light(lightCoords).color(color).extractRenderState();
	}

	@Override
	public void submit(
		AnalogLeverRenderState state,
		PoseStack matrices,
		SubmitNodeCollector queue,
		CameraRenderState cameraState
	) {
		Pose pose = matrices.last();
		if (state.yRadians != 0) {
			pose.rotateYCentered(state.yRadians);
		}
		if (state.xRadians != 0) {
			pose.rotateXCentered(state.xRadians);
		}
		state.indicator.submit(matrices, queue);
		if (state.level != 0) {
			pose.rotateXAround(state.level * Radians.DEG_90, 0.5f, 0.0625f, 0.5f);
		}
		state.handle.submit(matrices, queue);
	}

	public static class AnalogLeverRenderState extends BlockEntityRenderState {
		public @UnknownNullability SuperByteBufferRenderState handle;
		public @UnknownNullability SuperByteBufferRenderState indicator;
		public float level;
		public float xRadians;
		public float yRadians;
	}
}
