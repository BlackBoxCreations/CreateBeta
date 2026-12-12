package com.simibubi.create.infrastructure.packet.s2c;

import java.util.UUID;

import com.simibubi.create.AllHandleClient;
import com.simibubi.create.AllPackets;

import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

public record TrainEditReturnPacket(UUID id, String name, Identifier iconType,
									int mapColor) implements ClientboundPacketPayload {
	public static StreamCodec<RegistryFriendlyByteBuf, TrainEditReturnPacket> STREAM_CODEC = StreamCodec.composite(
		UUIDUtil.STREAM_CODEC,
		TrainEditReturnPacket::id,
		ByteBufCodecs.stringUtf8(256),
		TrainEditReturnPacket::name,
		Identifier.STREAM_CODEC,
		TrainEditReturnPacket::iconType,
		ByteBufCodecs.INT,
		TrainEditReturnPacket::mapColor,
		TrainEditReturnPacket::new
	);

	@Override
	public void handle(LocalPlayer player) {
		AllHandleClient.onTrainEditReturn(this);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.S_CONFIGURE_TRAIN;
	}
}
