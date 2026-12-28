package com.simibubi.create.foundation.blockEntity.renderer;

import org.jetbrains.annotations.UnknownNullability;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.redstone.link.LinkRenderer;
import com.simibubi.create.content.redstone.link.LinkRenderer.LinkRenderState;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.renderer.LinkBlockEntityRenderer.LinkBlockEntityRenderState;

import net.createmod.catnip.math.VecHelper;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

public class LinkBlockEntityRenderer implements BlockEntityRenderer<SmartBlockEntity, LinkBlockEntityRenderState> {
	protected final ItemModelResolver itemModelManager;

	public LinkBlockEntityRenderer(Context context) {
		itemModelManager = context.itemModelResolver();
	}

	@Override
	public LinkBlockEntityRenderState createRenderState() {
		return new LinkBlockEntityRenderState();
	}

	@Override
	public void extractRenderState(
		SmartBlockEntity be,
		LinkBlockEntityRenderState state,
		float partialTicks,
		Vec3 cameraPos,
		@Nullable CrumblingOverlay breakProgress
	) {
		BlockPos blockPos = be.getBlockPos();
		state.link = LinkRenderer.getLinkRenderState(
			be,
			itemModelManager,
			be.isVirtual() ? -1 : cameraPos.distanceToSqr(VecHelper.getCenterOf(blockPos))
		);
		if (state.link != null) {
			state.blockPos = blockPos;
			state.blockState = be.getBlockState();
			state.lightCoords = SmartBlockEntityRenderer.getLightCoords(be.getLevel(), blockPos);
			state.blockEntityType = be.getType();
		}
	}

	@Override
	public void submit(
		LinkBlockEntityRenderState state,
		PoseStack matrices,
		SubmitNodeCollector queue,
		CameraRenderState camera
	) {
		state.link.render(state.blockState, queue, matrices, state.lightCoords);
	}

	public static class LinkBlockEntityRenderState extends BlockEntityRenderState {
		public @UnknownNullability LinkRenderState link;
	}
}
