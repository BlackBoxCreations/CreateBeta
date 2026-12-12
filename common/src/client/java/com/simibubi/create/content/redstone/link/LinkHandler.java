package com.simibubi.create.content.redstone.link;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllItems;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.infrastructure.packet.c2s.LinkSettingsPacket;

import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

public class LinkHandler {
	@Nullable
	public static InteractionResult onBlockActivated(
		Level world,
		LocalPlayer player,
		InteractionHand hand,
		BlockHitResult ray
	) {
		if (player.isShiftKeyDown() || player.isSpectator()) {
			return null;
		}

		ItemStack heldItem = player.getItemInHand(hand);
		if (AllItems.LINKED_CONTROLLER.isIn(heldItem)) {
			return null;
		}
		if (AllItems.WRENCH.isIn(heldItem)) {
			return null;
		}

		BlockPos pos = ray.getBlockPos();
		LinkBehaviour behaviour = BlockEntityBehaviour.get(world, pos, LinkBehaviour.TYPE);
		if (behaviour == null) {
			return null;
		}

		for (boolean first : Iterate.trueAndFalse) {
			if (behaviour.testHit(first, ray.getLocation())) {
				behaviour.setFrequency(first, heldItem);
				world.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.25f, 0.1f);
				CatnipServices.NETWORK.sendToServer(new LinkSettingsPacket(pos, first, hand));
				return InteractionResult.SUCCESS;
			}
		}
		return null;
	}
}
