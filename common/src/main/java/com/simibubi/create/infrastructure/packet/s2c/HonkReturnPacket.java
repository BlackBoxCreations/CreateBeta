package com.simibubi.create.infrastructure.packet.s2c;

import java.util.UUID;

import com.simibubi.create.AllHandleClient;
import com.simibubi.create.AllPackets;
import com.simibubi.create.content.trains.entity.Train;

import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record HonkReturnPacket(UUID trainId, boolean isHonk) implements ClientboundPacketPayload {
	public static final StreamCodec<RegistryFriendlyByteBuf, HonkReturnPacket> STREAM_CODEC = StreamCodec.composite(
		UUIDUtil.STREAM_CODEC,
		HonkReturnPacket::trainId,
		ByteBufCodecs.BOOL,
		HonkReturnPacket::isHonk,
		HonkReturnPacket::new
	);

	public HonkReturnPacket(Train train, boolean isHonk) {
		this(train.id, isHonk);
	}

	@Override
	public void handle(LocalPlayer player) {
		AllHandleClient.onTrainHonkReturn(this);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.S_TRAIN_HONK;
	}
}
