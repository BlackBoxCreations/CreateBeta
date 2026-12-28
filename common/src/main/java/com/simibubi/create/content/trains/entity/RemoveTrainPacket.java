package com.simibubi.create.content.trains.entity;

import java.util.UUID;

import com.simibubi.create.AllHandleClient;
import com.simibubi.create.AllPackets;
import com.simibubi.create.content.trains.entity.Train;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.StreamCodec;

public record RemoveTrainPacket(UUID id) implements ClientboundPacketPayload {
	public static final StreamCodec<ByteBuf, RemoveTrainPacket> STREAM_CODEC = UUIDUtil.STREAM_CODEC.map(
		RemoveTrainPacket::new,
		RemoveTrainPacket::id
	);

	public RemoveTrainPacket(Train train) {
		this(train.id);
	}

	@Override
	public void handle(LocalPlayer player) {
		AllHandleClient.onRemoveTrain(this);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.REMOVE_TRAIN;
	}
}
