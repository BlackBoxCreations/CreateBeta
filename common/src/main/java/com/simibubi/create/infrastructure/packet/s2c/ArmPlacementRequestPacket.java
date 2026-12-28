package com.simibubi.create.infrastructure.packet.s2c;

import com.simibubi.create.AllHandleClient;
import com.simibubi.create.AllPackets;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;

public record ArmPlacementRequestPacket(BlockPos pos) implements ClientboundPacketPayload {
	public static final StreamCodec<ByteBuf, ArmPlacementRequestPacket> STREAM_CODEC = BlockPos.STREAM_CODEC.map(ArmPlacementRequestPacket::new,
		ArmPlacementRequestPacket::pos
	);

	@Override
	public void handle(LocalPlayer player) {
		AllHandleClient.onArmPlacementRequest(this);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.S_PLACE_ARM;
	}
}
