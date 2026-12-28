package com.simibubi.create.content.contraptions.sync;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.simibubi.create.AllHandleClient;
import com.simibubi.create.AllPackets;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record ContraptionSeatMappingPacket(int entityId, Map<UUID, Integer> mapping,
										   int dismountedId) implements ClientboundPacketPayload {
	public static final StreamCodec<ByteBuf, ContraptionSeatMappingPacket> STREAM_CODEC = StreamCodec.composite(
		ByteBufCodecs.INT,
		ContraptionSeatMappingPacket::entityId,
		ByteBufCodecs.map(HashMap::new, UUIDUtil.STREAM_CODEC, ByteBufCodecs.INT),
		ContraptionSeatMappingPacket::mapping,
		ByteBufCodecs.INT,
		ContraptionSeatMappingPacket::dismountedId,
		ContraptionSeatMappingPacket::new
	);

	public ContraptionSeatMappingPacket {
		mapping = Map.copyOf(mapping);
	}

	public ContraptionSeatMappingPacket(int entityID, Map<UUID, Integer> mapping) {
		this(entityID, mapping, -1);
	}

	@Override
	public void handle(LocalPlayer player) {
		AllHandleClient.onContraptionSeatMapping(this);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.CONTRAPTION_SEAT_MAPPING;
	}
}
