package com.simibubi.create.content.kinetics.gantry;

import static com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer.*;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.SingleKineticRenderState;
import com.simibubi.create.content.kinetics.gantry.GantryShaftBlockEntity;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;

import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class GantryShaftRenderer implements BlockEntityRenderer<GantryShaftBlockEntity, SingleKineticRenderState> {
	public GantryShaftRenderer(Context context) {
	}

	@Override
	public SingleKineticRenderState createRenderState() {
		return new SingleKineticRenderState();
	}

	@Override
	public void extractRenderState(
		GantryShaftBlockEntity be,
		SingleKineticRenderState state,
		float partialTicks,
		Vec3 cameraPosition,
		@Nullable CrumblingOverlay breakProgress
	) {
		Level level = SmartBlockEntityRenderer.extractBase(be, state, breakProgress);
		state.model = CachedBuffers.block(KINETIC_BLOCK, state.blockState).cardinalLighting(level)
			.light(state.lightCoords).color(getTintColor(be)).extractRenderState();
		Axis axis = getRotationAxisOf(state.blockState);
		state.axis = axis;
		state.angle = getDegreesWithoutBeOffset(axis, be, state, level);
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
}
