package com.simibubi.create.content.contraptions.minecart;

import java.util.Optional;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllClientHandle;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllSynchedDatas;
import com.simibubi.create.content.contraptions.minecart.capability.MinecartController;

import net.createmod.catnip.data.Iterate;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class MinecartCouplingItem extends Item {

	public MinecartCouplingItem(Properties p_i48487_1_) {
		super(p_i48487_1_);
	}

	@Nullable
	public static InteractionResult handleInteractionWithMinecart(
		Player player,
		InteractionHand hand,
		Entity interacted
	) {
		if (!(interacted instanceof AbstractMinecart minecart)) {
			return null;
		}
		Optional<MinecartController> value = AllSynchedDatas.MINECART_CONTROLLER.get(minecart);
		if (value.isEmpty()) {
			return null;
		}
		MinecartController controller = value.get();
		if (!controller.isPresent()) {
			return null;
		}

		ItemStack heldItem = player.getItemInHand(hand);
		if (AllItems.MINECART_COUPLING.isIn(heldItem)) {
			onCouplingInteractOnMinecart(minecart, player, controller);
		} else if (AllItems.WRENCH.isIn(heldItem)) {
			if (!onWrenchInteractOnMinecart(player, controller)) {
				return null;
			}
		} else {
			return null;
		}

		return InteractionResult.SUCCESS;
	}

	protected static void onCouplingInteractOnMinecart(
		AbstractMinecart minecart,
		Player player,
		MinecartController controller
	) {
		Level world = player.level();
		if (controller.isFullyCoupled()) {
			if (!world.isClientSide()) {
				CouplingHandler.status(player, "two_couplings_max");
			}
		}
		if (world != null && world.isClientSide()) {
			AllClientHandle.INSTANCE.cartClicked(player, minecart);
		}
	}

	private static boolean onWrenchInteractOnMinecart(Player player, MinecartController controller) {
		Level world = player.level();
		int couplings = (controller.isConnectedToCoupling() ? 1 : 0) + (controller.isLeadingCoupling() ? 1 : 0);
		if (couplings == 0) {
			return false;
		}
		if (world.isClientSide()) {
			return true;
		}

		for (boolean forward : Iterate.trueAndFalse) {
			if (controller.hasContraptionCoupling(forward)) {
				couplings--;
			}
		}

		CouplingHandler.status(player, "removed");
		controller.decouple();
		if (!player.isCreative()) {
			player.getInventory()
				.placeItemBackInInventory(AllItems.MINECART_COUPLING.asStack(couplings), Prediction.SERVER_ONLY);
		}
		return true;
	}
}
