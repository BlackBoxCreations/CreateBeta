package com.simibubi.create.content.trains.graph;

import java.util.UUID;

import net.createmod.catnip.net.base.ClientboundPacketPayload;

public abstract class TrackGraphPacket implements ClientboundPacketPayload {
	public UUID graphId;
	public int netId;
	public boolean packetDeletesGraph;
}
