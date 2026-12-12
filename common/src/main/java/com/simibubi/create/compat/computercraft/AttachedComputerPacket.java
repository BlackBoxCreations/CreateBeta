package com.simibubi.create.compat.computercraft;

import com.simibubi.create.AllHandleClient;
import com.simibubi.create.AllPackets;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record AttachedComputerPacket(BlockPos pos,
									 boolean hasAttachedComputer) implements ClientboundPacketPayload {
	public static final StreamCodec<ByteBuf, AttachedComputerPacket> STREAM_CODEC = StreamCodec.composite(
		BlockPos.STREAM_CODEC,
		AttachedComputerPacket::pos,
		ByteBufCodecs.BOOL,
		AttachedComputerPacket::hasAttachedComputer,
		AttachedComputerPacket::new
	);

	@Override
	public void handle(LocalPlayer player) {
		AllHandleClient.onAttachedComputer(this);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.ATTACHED_COMPUTER;
	}
}
