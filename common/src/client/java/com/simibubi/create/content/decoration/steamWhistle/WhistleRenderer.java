package com.simibubi.create.content.decoration.steamWhistle;

import org.jetbrains.annotations.UnknownNullability;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.decoration.steamWhistle.WhistleBlock;
import com.simibubi.create.content.decoration.steamWhistle.WhistleBlock.WhistleSize;
import com.simibubi.create.content.decoration.steamWhistle.WhistleBlockEntity;
import com.simibubi.create.content.decoration.steamWhistle.WhistleRenderer.WhistleRenderState;
import com.simibubi.create.content.kinetics.base.Radians;
import com.simibubi.create.foundation.blockEntity.behaviour.animation.AnimationBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.animation.WhistleAnimationBehaviour;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBufferRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class WhistleRenderer implements BlockEntityRenderer<WhistleBlockEntity, WhistleRenderState> {
	public WhistleRenderer(Context context) {
	}

	@Override
	public WhistleRenderState createRenderState() {
		return new WhistleRenderState();
	}

	@Override
	public void extractRenderState(
		WhistleBlockEntity be,
		WhistleRenderState state,
		float tickProgress,
		Vec3 cameraPos,
		@Nullable CrumblingOverlay crumblingOverlay
	) {
		Level level = SmartBlockEntityRenderer.extractBase(be, state, crumblingOverlay);
		WhistleSize size = state.blockState.getValue(WhistleBlock.SIZE);
		WhistleAnimationBehaviour behaviour = (WhistleAnimationBehaviour) be.getBehaviour(AnimationBehaviour.TYPE);
		if (behaviour != null) {
			float offset = behaviour.animation.getValue(tickProgress);
			if (behaviour.animation.getChaseTarget() > 0 && behaviour.animation.getValue() > 0.5f) {
				float wiggleProgress = (AnimationTickHolder.getTicks(level) + tickProgress) / 8.0f;
				offset = (float) (offset - Math.sin(wiggleProgress * (2 * Mth.PI) * (4 - size.ordinal())) / 16.0f);
			}
			state.offset = offset * 0.25f;
		}
		state.model = CachedBuffers.partial(getMouthModel(size), state.blockState).cardinalLighting(level)
			.light(state.lightCoords).extractRenderState();
		state.yRadians = Radians.horizontal(state.blockState.getValue(WhistleBlock.FACING));
	}

	@Override
	public void submit(
		WhistleRenderState state,
		PoseStack matrices,
		SubmitNodeCollector queue,
		CameraRenderState cameraState
	) {
		Pose pose = matrices.last();
		if (state.yRadians != 0) {
			pose.rotateYCentered(state.yRadians);
		}
		pose.translate(0, state.offset, 0);
		state.model.submit(matrices, queue);
	}

	public static PartialModel getMouthModel(WhistleSize size) {
		return switch (size) {
			case LARGE -> AllPartialModels.WHISTLE_MOUTH_LARGE;
			case MEDIUM -> AllPartialModels.WHISTLE_MOUTH_MEDIUM;
			default -> AllPartialModels.WHISTLE_MOUTH_SMALL;
		};
	}

	public static class WhistleRenderState extends BlockEntityRenderState {
		public @UnknownNullability SuperByteBufferRenderState model;
		public float yRadians;
		public float offset;
	}
}
