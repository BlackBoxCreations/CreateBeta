package com.simibubi.create.infrastructure.packet.c2s;

import com.simibubi.create.AllPackets;
import com.simibubi.create.content.contraptions.ContraptionColliderLockPacket;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.net.base.ServerboundPacketPayload;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;

public record ContraptionColliderLockPacketRequest(int contraption,
												   double offset) implements ServerboundPacketPayload {
	public static final StreamCodec<ByteBuf, ContraptionColliderLockPacketRequest> STREAM_CODEC = StreamCodec.composite(
		ByteBufCodecs.VAR_INT,
		ContraptionColliderLockPacketRequest::contraption,
		ByteBufCodecs.DOUBLE,
		ContraptionColliderLockPacketRequest::offset,
		ContraptionColliderLockPacketRequest::new
	);

	@Override
	public void handle(ServerPlayer player) {
		CatnipServices.NETWORK.sendToClientsTrackingEntity(player, new ContraptionColliderLockPacket(this.contraption(), this.offset(), player.getId()));
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.CONTRAPTION_COLLIDER_LOCK_REQUEST;
	}
}
