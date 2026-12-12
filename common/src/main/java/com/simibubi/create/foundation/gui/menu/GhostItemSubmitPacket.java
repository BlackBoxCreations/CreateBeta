package com.simibubi.create.foundation.gui.menu;

import com.simibubi.create.AllPackets;
import com.simibubi.create.content.logistics.stockTicker.StockKeeperCategoryMenu;

import net.createmod.catnip.net.base.ServerboundPacketPayload;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

public record GhostItemSubmitPacket(ItemStack item, int slot) implements ServerboundPacketPayload {
	public static final StreamCodec<RegistryFriendlyByteBuf, GhostItemSubmitPacket> STREAM_CODEC = StreamCodec.composite(
		ItemStack.OPTIONAL_STREAM_CODEC,
		GhostItemSubmitPacket::item,
		ByteBufCodecs.INT,
		GhostItemSubmitPacket::slot,
		GhostItemSubmitPacket::new
	);

	@Override
	public void handle(ServerPlayer player) {
		AbstractContainerMenu containerMenu = player.containerMenu;
		int slot = this.slot();
		ItemStack item = this.item();
		if (containerMenu instanceof GhostItemMenu<?> menu && slot >= 0 && slot < menu.ghostInventory.getContainerSize()) {
			menu.ghostInventory.setItem(slot, item);
			menu.getSlot(36 + slot).setChanged();
		} else if (containerMenu instanceof StockKeeperCategoryMenu menu && slot == 0 && menu.stillValid(player)) {
			menu.contentHolder.categoryEdits.submitToSlot(player, menu.contentHolder, menu, item);
			menu.getSlot(0).setChanged();
		}
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.SUBMIT_GHOST_ITEM;
	}
}
