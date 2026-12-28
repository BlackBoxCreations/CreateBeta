package com.simibubi.create.content.kinetics.base;

import static com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer.*;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class SingleAxisRotatingRenderer implements BlockEntityRenderer<KineticBlockEntity, SingleKineticRenderState> {
	private final PartialModel model;

	public SingleAxisRotatingRenderer(Context context, PartialModel model) {
		this.model = model;
	}

	public static BlockEntityRendererProvider<KineticBlockEntity, SingleKineticRenderState> of(PartialModel model) {
		return context -> new SingleAxisRotatingRenderer(context, model);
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
		Axis axis = getRotationAxisOf(state.blockState);
		state.model = CachedBuffers.partialFacingVertical(model, state.blockState, axis.getPositive())
			.cardinalLighting(level).light(state.lightCoords).color(getTintColor(be)).extractRenderState();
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
