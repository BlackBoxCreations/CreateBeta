package com.simibubi.create.content.logistics.packagerLink;

import com.simibubi.create.AllHandleClient;
import com.simibubi.create.AllPackets;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;

public record WiFiEffectPacket(BlockPos pos) implements ClientboundPacketPayload {
	public static final StreamCodec<ByteBuf, WiFiEffectPacket> STREAM_CODEC = BlockPos.STREAM_CODEC.map(
		WiFiEffectPacket::new,
		WiFiEffectPacket::pos
	);

	@Override
	public void handle(LocalPlayer player) {
		AllHandleClient.onWiFiEffect(this);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.PACKAGER_LINK_EFFECT;
	}
}
