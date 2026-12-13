package com.simibubi.create.content.kinetics.base;

import static com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer.*;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class EncasedShaftRenderer implements BlockEntityRenderer<KineticBlockEntity, SingleKineticRenderState> {
	public EncasedShaftRenderer(Context context) {
	}

	public static EncasedShaftRenderer defaultShaft(
		Context context
	) {
		return new EncasedShaftRenderer.Default(context);
	}

	@Override
	public SingleKineticRenderState createRenderState() {
		return new SingleKineticRenderState();
	}

	@Override
	public void extractRenderState(
		KineticBlockEntity be,
		SingleKineticRenderState state,
		float partialTicks,
		Vec3 cameraPosition,
		@Nullable CrumblingOverlay breakProgress
	) {
		Level level = SmartBlockEntityRenderer.extractBase(be, state, breakProgress);
		BlockState blockState = state.blockState;
		Axis axis = getRotationAxisOf(blockState);
		state.model = CachedBuffers.partialFacingVertical(getShaftModel(blockState), blockState, axis.getPositive())
			.cardinalLighting(level).light(state.lightCoords).color(getTintColor(be)).extractRenderState();
		state.axis = axis;
		state.angle = getDegreesWithoutBeOffset(axis, be, state, level);
	}

	public PartialModel getShaftModel(BlockState state) {
		return AllBlocks.METAL_GIRDER_ENCASED_SHAFT.has(state) ? AllPartialModels.METAL_GIRDER_ENCASED_SHAFT :
			AllPartialModels.ENCASED_SHAFT;
	}

	@Override
	public void submit(
		SingleKineticRenderState state,
		PoseStack matrices,
		SubmitNodeCollector queue,
		CameraRenderState camera
	) {
		state.submit(matrices, queue);
	}

	private static class Default extends EncasedShaftRenderer {
		public Default(Context context) {
			super(context);
		}

		@Override
		public PartialModel getShaftModel(BlockState state) {
			return AllPartialModels.ENCASED_SHAFT;
		}
	}
}
