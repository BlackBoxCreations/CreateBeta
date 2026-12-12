package com.simibubi.create.content.logistics.tableCloth;

import com.simibubi.create.AllHandleClient;
import com.simibubi.create.AllPackets;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;

public record ShopUpdatePacket(BlockPos pos) implements ClientboundPacketPayload {
	public static final StreamCodec<ByteBuf, ShopUpdatePacket> STREAM_CODEC = StreamCodec.composite(
		BlockPos.STREAM_CODEC,
		ShopUpdatePacket::pos,
		ShopUpdatePacket::new
	);

	@Override
	public void handle(LocalPlayer player) {
		AllHandleClient.onShopUpdate(this);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.SHOP_UPDATE;
	}
}
