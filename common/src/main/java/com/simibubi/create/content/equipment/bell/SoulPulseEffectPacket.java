package com.simibubi.create.content.equipment.bell;

import com.simibubi.create.AllHandleClient;
import com.simibubi.create.AllPackets;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record SoulPulseEffectPacket(BlockPos pos, int distance,
									boolean canOverlap) implements ClientboundPacketPayload {
	public static final StreamCodec<ByteBuf, SoulPulseEffectPacket> STREAM_CODEC = StreamCodec.composite(
		BlockPos.STREAM_CODEC,
		SoulPulseEffectPacket::pos,
		ByteBufCodecs.INT,
		SoulPulseEffectPacket::distance,
		ByteBufCodecs.BOOL,
		SoulPulseEffectPacket::canOverlap,
		SoulPulseEffectPacket::new
	);

	@Override
	public void handle(LocalPlayer player) {
		AllHandleClient.onSoulPulseEffect(this);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.SOUL_PULSE;
	}
}
