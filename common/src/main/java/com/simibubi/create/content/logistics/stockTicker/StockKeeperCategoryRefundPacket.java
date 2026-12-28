package com.simibubi.create.content.logistics.stockTicker;

import com.simibubi.create.AllPackets;
import com.simibubi.create.foundation.networking.BlockEntityConfigurationPacket;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class StockKeeperCategoryRefundPacket extends BlockEntityConfigurationPacket<StockTickerBlockEntity> {
	public static final StreamCodec<RegistryFriendlyByteBuf, StockKeeperCategoryRefundPacket> STREAM_CODEC = StreamCodec.composite(
		BlockPos.STREAM_CODEC,
		StockKeeperCategoryRefundPacket::pos,
		ItemStack.STREAM_CODEC,
		StockKeeperCategoryRefundPacket::filter,
		StockKeeperCategoryRefundPacket::new
	);

	private final ItemStack filter;

	public StockKeeperCategoryRefundPacket(BlockPos pos, ItemStack filter) {
		super(pos);
		this.filter = filter;
	}

	public ItemStack filter() {
		return filter;
	}

	@Override
	protected void applySettings(ServerPlayer player, StockTickerBlockEntity be) {
		be.categoryEdits.refund(player, be, this.filter());
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.REFUND_STOCK_KEEPER_CATEGORY;
	}
}
