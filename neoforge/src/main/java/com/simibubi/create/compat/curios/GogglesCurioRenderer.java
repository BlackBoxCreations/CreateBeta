package com.simibubi.create.compat.curios;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.kinetics.base.Radians;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

/**
 * Draws goggles worn in a Curios slot on the player's head, lifted onto the brim when a helmet is worn too.
 */
public class GogglesCurioRenderer implements ICurioRenderer {
	public static void register() {
		ICurioRenderer.register(AllItems.GOGGLES.get(), GogglesCurioRenderer::new);
	}

	@Override
	public <S extends LivingEntityRenderState, M extends EntityModel<? super S>> void render(
		ItemStack stack,
		SlotContext slotContext,
		PoseStack matrices,
		SubmitNodeCollector queue,
		int light,
		S state,
		RenderLayerParent<S, M> renderLayerParent,
		EntityRendererProvider.Context context,
		float yRotation,
		float xRotation
	) {
		if (!(renderLayerParent.getModel() instanceof PlayerModel model) || !(state instanceof AvatarRenderState avatar)) {
			return;
		}
		matrices.pushPose();
		model.root().translateAndRotate(matrices);
		model.getHead().translateAndRotate(matrices);
		Pose pose = matrices.last();
		pose.translate(0.0F, -0.25F, 0.0F);
		pose.rotate(Axis.YP, Radians.DEG_180);
		pose.scale(0.625F, -0.625F, -0.625F);
		if (!avatar.headEquipment.isEmpty()) {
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
