package com.simibubi.create.content.logistics.box;

import org.jetbrains.annotations.UnknownNullability;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.logistics.box.PackageEntity;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.box.PackageRenderer.PackageState;

import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.createmod.catnip.render.SuperByteBufferRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

public class PackageRenderer extends EntityRenderer<PackageEntity, PackageState> {
	public PackageRenderer(Context pContext) {
		super(pContext);
		shadowRadius = 0.5f;
	}

	@Override
	public PackageState createRenderState() {
		return new PackageState();
	}

	@Override
	public void extractRenderState(PackageEntity entity, PackageState state, float tickProgress) {
		super.extractRenderState(entity, state, tickProgress);
		if (VisualizationManager.supportsVisualization(entity.level())) {
			return;
		}
		ItemStack box = entity.box;
		if (box.isEmpty() || !PackageItem.isPackage(box)) {
			box = AllItems.CARDBOARD_BLOCK.get().getDefaultInstance();
		}
		PartialModel model = AllPartialModels.PACKAGES.get(BuiltInRegistries.ITEM.getKey(box.getItem()));
		if (model == null) {
			return;
		}
		int id = entity.getId();
		float yaw = entity.getYRot(tickProgress);
		state.box = getBoxRenderState(id, yaw, state.lightCoords, model);
	}

	@Override
	public void submit(PackageState state, PoseStack ms, SubmitNodeCollector queue, CameraRenderState cameraState) {
		if (state.box != null) {
			state.box.submit(ms, queue);
		}
		super.submit(state, ms, queue, cameraState);
	}

	public static BoxRenderState getBoxRenderState(int id, float yaw, int light, PartialModel model) {
		BoxRenderState state = new BoxRenderState();
		state.model = CachedBuffers.partial(model, Blocks.AIR.defaultBlockState()).light(light).extractRenderState();
		state.angle = -90 - yaw;
		state.id = id;
		return state;
	}

	public static class PackageState extends EntityRenderState {
		public @Nullable BoxRenderState box;
	}

	public static class BoxRenderState {
		public @UnknownNullability SuperByteBufferRenderState model;
		public float angle;
		public int id;

		public void submit(PoseStack ms, SubmitNodeCollector queue) {
			ms.pushPose();
			Pose pose = ms.last();
			pose.translate(-0.5f, 0, -0.5f);
			if (angle != 0) {
				pose.rotateYCentered(Mth.DEG_TO_RAD * angle);
			}
			SuperByteBuffer.nudge(pose, id);
			model.submit(ms, queue);
			ms.popPose();
		}
	}
}
