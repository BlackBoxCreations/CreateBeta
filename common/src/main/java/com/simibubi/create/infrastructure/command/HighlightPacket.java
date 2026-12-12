package com.simibubi.create.infrastructure.command;

import com.simibubi.create.AllHandleClient;
import com.simibubi.create.AllPackets;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;

public record HighlightPacket(BlockPos pos) implements ClientboundPacketPayload {
	public static final StreamCodec<ByteBuf, HighlightPacket> STREAM_CODEC = BlockPos.STREAM_CODEC.map(
		HighlightPacket::new,
		HighlightPacket::pos
	);

	@Override
	public void handle(LocalPlayer player) {
		AllHandleClient.onHighlight(this);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.BLOCK_HIGHLIGHT;
	}
}
