package com.simibubi.create.content.logistics.factoryBoard;

import com.simibubi.create.AllHandleClient;
import com.simibubi.create.AllPackets;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelPosition;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record FactoryPanelEffectPacket(FactoryPanelPosition fromPos, FactoryPanelPosition toPos,
									   boolean success) implements ClientboundPacketPayload {
	public static final StreamCodec<ByteBuf, FactoryPanelEffectPacket> STREAM_CODEC = StreamCodec.composite(
		FactoryPanelPosition.PACKET_CODEC,
		FactoryPanelEffectPacket::fromPos,
		FactoryPanelPosition.PACKET_CODEC,
		FactoryPanelEffectPacket::toPos,
		ByteBufCodecs.BOOL,
		FactoryPanelEffectPacket::success,
		FactoryPanelEffectPacket::new
	);

	@Override
	public void handle(LocalPlayer player) {
		AllHandleClient.onFactoryPanelEffect(this);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.FACTORY_PANEL_EFFECT;
	}
}
