package com.simibubi.create.content.trains.graph;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.AllHandleClient;
import com.simibubi.create.AllPackets;
import com.simibubi.create.Create;
import com.simibubi.create.content.trains.graph.TrackGraph;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.codecs.stream.CatnipStreamCodecBuilders;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record TrackGraphRollCallPacket(List<Entry> entries) implements ClientboundPacketPayload {
	public static final StreamCodec<ByteBuf, TrackGraphRollCallPacket> STREAM_CODEC = CatnipStreamCodecBuilders.list(Entry.STREAM_CODEC)
		.map(TrackGraphRollCallPacket::new, TrackGraphRollCallPacket::entries);

	public static TrackGraphRollCallPacket ofServer() {
		List<Entry> entries = new ArrayList<>();
		for (TrackGraph graph : Create.RAILWAYS.trackNetworks.values()) {
			entries.add(new Entry(graph.netId, graph.getChecksum()));
		}
		return new TrackGraphRollCallPacket(entries);
	}

	@Override
	public void handle(LocalPlayer player) {
		AllHandleClient.onTrackGraphRollCall(this);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.TRACK_GRAPH_ROLL_CALL;
	}

	public record Entry(int netId, int checksum) {
		public static final StreamCodec<ByteBuf, Entry> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT,
			Entry::netId,
			ByteBufCodecs.INT,
			Entry::checksum,
			Entry::new
		);
	}
}
