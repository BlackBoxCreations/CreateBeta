package com.simibubi.create.compat.trinkets;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.equipment.goggles.GogglesItem;
import com.simibubi.create.content.kinetics.base.Radians;

import eu.pb4.trinkets.api.TrinketSlotAccess;
import eu.pb4.trinkets.api.TrinketsApi;
import eu.pb4.trinkets.api.client.TrinketRenderer;
import eu.pb4.trinkets.api.client.TrinketRendererRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class GoggleTrinketRenderer implements TrinketRenderer {
	public static void register() {
		GogglesItem.addIsWearingPredicate(player -> TrinketsApi.getAttachment(player).isEquipped(AllItems.GOGGLES.get()));
		TrinketRendererRegistry.registerRenderer(AllItems.GOGGLES.get(), new GoggleTrinketRenderer());
	}

	@Override
	public void submit(
		ItemStack stack,
		TrinketSlotAccess slotReference,
		EntityModel<? extends LivingEntityRenderState> contextModel,
		PoseStack matrices,
		SubmitNodeCollector queue,
		int light,
		LivingEntityRenderState state,
		float limbAngle,
		float limbDistance
	) {
		if (AllItems.GOGGLES.isIn(stack) && contextModel instanceof PlayerModel entityModel) {
			matrices.pushPose();
			entityModel.root().translateAndRotate(matrices);
			entityModel.getHead().translateAndRotate(matrices);
			Pose pose = matrices.last();
			pose.translate(0.0F, -0.25F, 0.0F);
			pose.rotate(Axis.YP, Radians.DEG_180);
			pose.scale(0.625F, -0.625F, -0.625F);
			if (!((AvatarRenderState) state).headEquipment.isEmpty()) {
				pose.rotate(Axis.ZP, Radians.DEG_180);
				pose.translate(0.0F, -0.25F, 0.0F);
			}
			ItemStackRenderState item = new ItemStackRenderState();
			item.displayContext = ItemDisplayContext.HEAD;
			Minecraft mc = Minecraft.getInstance();
			mc.getItemModelResolver().appendItemLayers(item, stack, item.displayContext, mc.level, null, 0);
			item.submit(matrices, queue, light, OverlayTexture.NO_OVERLAY, 0);
			matrices.popPose();
		}
	}
}
