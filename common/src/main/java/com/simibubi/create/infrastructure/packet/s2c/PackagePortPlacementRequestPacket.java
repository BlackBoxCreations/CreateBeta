package com.simibubi.create.infrastructure.packet.s2c;

import com.simibubi.create.AllHandleClient;
import com.simibubi.create.AllPackets;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;

public record PackagePortPlacementRequestPacket(BlockPos pos) implements ClientboundPacketPayload {
	public static final StreamCodec<ByteBuf, PackagePortPlacementRequestPacket> STREAM_CODEC = BlockPos.STREAM_CODEC.map(PackagePortPlacementRequestPacket::new,
		PackagePortPlacementRequestPacket::pos
	);

	@Override
	public void handle(LocalPlayer player) {
		AllHandleClient.onPackagePortPlacementRequest(this);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.S_PLACE_PACKAGE_PORT;
	}
}
