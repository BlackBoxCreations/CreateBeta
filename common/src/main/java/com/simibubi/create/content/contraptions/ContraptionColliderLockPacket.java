package com.simibubi.create.content.contraptions;

import com.simibubi.create.AllHandleClient;
import com.simibubi.create.AllPackets;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record ContraptionColliderLockPacket(int contraption, double offset,
											int sender) implements ClientboundPacketPayload {
	public static final StreamCodec<ByteBuf, ContraptionColliderLockPacket> STREAM_CODEC = StreamCodec.composite(
		ByteBufCodecs.VAR_INT,
		ContraptionColliderLockPacket::contraption,
		ByteBufCodecs.DOUBLE,
		ContraptionColliderLockPacket::offset,
		ByteBufCodecs.VAR_INT,
		ContraptionColliderLockPacket::sender,
		ContraptionColliderLockPacket::new
	);

	@Override
	public void handle(LocalPlayer player) {
		AllHandleClient.onContraptionColliderLock(this);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.CONTRAPTION_COLLIDER_LOCK;
	}
}
