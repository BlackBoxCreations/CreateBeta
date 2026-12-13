package com.simibubi.create.content.logistics.funnel;

import com.simibubi.create.AllHandleClient;
import com.simibubi.create.AllPackets;
import com.simibubi.create.content.logistics.funnel.FunnelBlockEntity;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record FunnelFlapPacket(BlockPos pos, boolean inwards) implements ClientboundPacketPayload {
	public static final StreamCodec<ByteBuf, FunnelFlapPacket> STREAM_CODEC = StreamCodec.composite(
		BlockPos.STREAM_CODEC,
		FunnelFlapPacket::pos,
		ByteBufCodecs.BOOL,
		FunnelFlapPacket::inwards,
		FunnelFlapPacket::new
	);

	public FunnelFlapPacket(FunnelBlockEntity blockEntity, boolean inwards) {
		this(blockEntity.getBlockPos(), inwards);
	}

	@Override
	public void handle(LocalPlayer player) {
		AllHandleClient.onFunnelFlap(this);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.FUNNEL_FLAP;
	}
}
