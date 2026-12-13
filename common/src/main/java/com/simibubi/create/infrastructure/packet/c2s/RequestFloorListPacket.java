package com.simibubi.create.infrastructure.packet.c2s;

import com.simibubi.create.AllPackets;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.elevator.ElevatorContraption;
import com.simibubi.create.content.contraptions.elevator.ElevatorFloorListPacket;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.net.base.ServerboundPacketPayload;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public record RequestFloorListPacket(int entityId) implements ServerboundPacketPayload {
	public static final StreamCodec<ByteBuf, RequestFloorListPacket> STREAM_CODEC = ByteBufCodecs.INT.map(RequestFloorListPacket::new,
		RequestFloorListPacket::entityId
	);

	public RequestFloorListPacket(AbstractContraptionEntity entity) {
		this(entity.getId());
	}

	@Override
	public void handle(ServerPlayer player) {
		Entity entityByID = player.level().getEntity(this.entityId());
		if (!(entityByID instanceof AbstractContraptionEntity ace)) {
			return;
		}
		if (!(ace.getContraption() instanceof ElevatorContraption ec)) {
			return;
		}
		CatnipServices.NETWORK.sendToClient(player, new ElevatorFloorListPacket(ace, ec.namesList));
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.REQUEST_FLOOR_LIST;
	}
}
