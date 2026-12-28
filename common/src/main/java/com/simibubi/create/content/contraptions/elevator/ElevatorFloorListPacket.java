package com.simibubi.create.content.contraptions.elevator;

import java.util.List;

import com.simibubi.create.AllHandleClient;
import com.simibubi.create.AllPackets;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;

import net.createmod.catnip.codecs.stream.CatnipStreamCodecBuilders;
import net.createmod.catnip.data.Couple;
import net.createmod.catnip.data.IntAttached;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record ElevatorFloorListPacket(int entityId,
									  List<IntAttached<Couple<String>>> floors) implements ClientboundPacketPayload {
	public static final StreamCodec<RegistryFriendlyByteBuf, ElevatorFloorListPacket> STREAM_CODEC = StreamCodec.composite(
		ByteBufCodecs.INT,
		ElevatorFloorListPacket::entityId,
		CatnipStreamCodecBuilders.list(IntAttached.streamCodec(Couple.streamCodec(ByteBufCodecs.STRING_UTF8))),
		ElevatorFloorListPacket::floors,
		ElevatorFloorListPacket::new
	);

	public ElevatorFloorListPacket(AbstractContraptionEntity entity, List<IntAttached<Couple<String>>> floors) {
		this(entity.getId(), floors);
	}

	@Override
	public void handle(LocalPlayer player) {
		AllHandleClient.onElevatorFloorList(this);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.UPDATE_ELEVATOR_FLOORS;
	}
}
