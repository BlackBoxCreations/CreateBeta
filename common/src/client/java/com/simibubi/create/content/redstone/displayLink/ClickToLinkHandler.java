package com.simibubi.create.content.redstone.displayLink;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.api.behaviour.display.ClickToLinkSelection;
import com.simibubi.create.api.behaviour.display.DisplayTarget;
import com.simibubi.create.content.redstone.displayLink.ClickToLinkBlockItem;

import net.createmod.catnip.outliner.Outliner;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ClickToLinkHandler {
	private static @Nullable BlockPos lastShownPos;
	private static @Nullable AABB lastShownAABB;

	public static void clientTick(Minecraft mc) {
		Player player = mc.player;
		if (player == null) {
			return;
		}
		ItemStack heldItemMainhand = player.getMainHandItem();
		if (!(heldItemMainhand.getItem() instanceof ClickToLinkBlockItem blockItem)) {
			return;
		}
		if (!heldItemMainhand.has(AllDataComponents.CLICK_TO_LINK_DATA)) {
			return;
		}

		BlockPos selectedPos = heldItemMainhand.get(AllDataComponents.CLICK_TO_LINK_DATA).selectedPos();

		if (!selectedPos.equals(lastShownPos)) {
			if (blockItem instanceof ClickToLinkSelection item) {
				lastShownAABB = item.getSelectionBounds(mc.level, selectedPos);
			} else {
				lastShownAABB = getSelectionBounds(mc.level, selectedPos);
			}
			lastShownPos = selectedPos;
		}

		Outliner.getInstance().showAABB("target", lastShownAABB).colored(0xffcb74).lineWidth(1 / 16.0f);
	}

	public static AABB getSelectionBounds(Level world, BlockPos pos) {
		DisplayTarget target = DisplayTarget.get(world, pos);
		if (target != null) {
			return target.getMultiblockBounds(world, pos);
		}
		VoxelShape shape = world.getBlockState(pos).getShape(world, pos);
		return shape.isEmpty() ? new AABB(BlockPos.ZERO) : shape.bounds().move(pos);
	}
}
