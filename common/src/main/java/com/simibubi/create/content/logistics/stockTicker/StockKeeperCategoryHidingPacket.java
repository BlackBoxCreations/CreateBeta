package com.simibubi.create.content.logistics.stockTicker;

import java.util.List;

import com.simibubi.create.AllPackets;
import com.simibubi.create.foundation.networking.BlockEntityConfigurationPacket;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.codecs.stream.CatnipStreamCodecBuilders;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;

public class StockKeeperCategoryHidingPacket extends BlockEntityConfigurationPacket<StockTickerBlockEntity> {
	public static final StreamCodec<ByteBuf, StockKeeperCategoryHidingPacket> STREAM_CODEC = StreamCodec.composite(
		BlockPos.STREAM_CODEC,
		StockKeeperCategoryHidingPacket::pos,
		CatnipStreamCodecBuilders.list(ByteBufCodecs.INT),
		StockKeeperCategoryHidingPacket::indices,
		StockKeeperCategoryHidingPacket::new
	);

	private final List<Integer> indices;

	public StockKeeperCategoryHidingPacket(BlockPos pos, List<Integer> indices) {
		super(pos);
		this.indices = indices;
	}

	public List<Integer> indices() {
		return indices;
	}

	@Override
	protected void applySettings(ServerPlayer player, StockTickerBlockEntity be) {
		if (this.indices().isEmpty()) {
			be.hiddenCategoriesByPlayer.remove(player.getUUID());
			return;
		}
		be.hiddenCategoriesByPlayer.put(player.getUUID(), this.indices());
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.STOCK_KEEPER_HIDE_CATEGORY;
	}
}
