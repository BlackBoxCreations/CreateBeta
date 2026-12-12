package com.simibubi.create.content.trains.signal;

import java.util.List;
import java.util.UUID;

import com.google.common.collect.ImmutableList;
import com.simibubi.create.AllHandleClient;
import com.simibubi.create.AllPackets;
import com.simibubi.create.content.trains.signal.EdgeGroupColor;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.codecs.stream.CatnipStreamCodecBuilders;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record SignalEdgeGroupPacket(List<UUID> ids, List<EdgeGroupColor> colors,
									boolean add) implements ClientboundPacketPayload {
	public static final StreamCodec<ByteBuf, SignalEdgeGroupPacket> STREAM_CODEC = StreamCodec.composite(
		CatnipStreamCodecBuilders.list(UUIDUtil.STREAM_CODEC),
		SignalEdgeGroupPacket::ids,
		CatnipStreamCodecBuilders.list(EdgeGroupColor.STREAM_CODEC),
		SignalEdgeGroupPacket::colors,
		ByteBufCodecs.BOOL,
		SignalEdgeGroupPacket::add,
		SignalEdgeGroupPacket::new
	);

	public SignalEdgeGroupPacket(UUID id, EdgeGroupColor color) {
		this(ImmutableList.of(id), ImmutableList.of(color), true);
	}

	@Override
	public void handle(LocalPlayer player) {
		AllHandleClient.onSignalEdgeGroup(this);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.SYNC_EDGE_GROUP;
	}
}
