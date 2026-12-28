package com.simibubi.create.infrastructure.packet.s2c;

import com.simibubi.create.AllHandleClient;
import com.simibubi.create.AllPackets;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record ServerSpeedPacket(int speed) implements ClientboundPacketPayload {
	public static final StreamCodec<ByteBuf, ServerSpeedPacket> STREAM_CODEC = ByteBufCodecs.INT.map(
		ServerSpeedPacket::new,
		ServerSpeedPacket::speed
	);

	@Override
	public void handle(LocalPlayer player) {
		AllHandleClient.onServerSpeed(this);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.SERVER_SPEED;
	}
}
