package com.simibubi.create.foundation.blockEntity;

import com.simibubi.create.AllHandleClient;
import com.simibubi.create.AllPackets;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;

public record RemoveBlockEntityPacket(BlockPos pos) implements ClientboundPacketPayload {
	public static final StreamCodec<ByteBuf, RemoveBlockEntityPacket> STREAM_CODEC = BlockPos.STREAM_CODEC.map(RemoveBlockEntityPacket::new,
		RemoveBlockEntityPacket::pos
	);

	@Override
	public void handle(LocalPlayer player) {
		AllHandleClient.onRemoveBlockEntity(this);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.REMOVE_TE;
	}
}
