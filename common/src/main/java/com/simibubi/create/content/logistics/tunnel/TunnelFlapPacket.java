package com.simibubi.create.content.logistics.tunnel;

import java.util.ArrayList;
import java.util.List;

import com.mojang.datafixers.util.Pair;
import com.simibubi.create.AllHandleClient;
import com.simibubi.create.AllPackets;
import com.simibubi.create.content.logistics.tunnel.BeltTunnelBlockEntity;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.codecs.stream.CatnipStreamCodecBuilders;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record TunnelFlapPacket(BlockPos pos,
							   List<Pair<Direction, Boolean>> flaps) implements ClientboundPacketPayload {
	public static final StreamCodec<ByteBuf, TunnelFlapPacket> STREAM_CODEC = StreamCodec.composite(
		BlockPos.STREAM_CODEC,
		TunnelFlapPacket::pos,
		CatnipStreamCodecBuilders.list(CatnipStreamCodecBuilders.pair(Direction.STREAM_CODEC, ByteBufCodecs.BOOL)),
		TunnelFlapPacket::flaps,
		TunnelFlapPacket::new
	);

	public TunnelFlapPacket(BeltTunnelBlockEntity blockEntity, List<Pair<Direction, Boolean>> flaps) {
		this(blockEntity.getBlockPos(), new ArrayList<>(flaps));
	}

	@Override
	public void handle(LocalPlayer player) {
		AllHandleClient.onTunnelFlap(this);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.TUNNEL_FLAP;
	}
}
