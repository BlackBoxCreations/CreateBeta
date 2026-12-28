package com.simibubi.create.content.trains.station;

import java.util.UUID;

import com.simibubi.create.AllPackets;
import com.simibubi.create.Create;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.entity.TrainIconType;
import com.simibubi.create.infrastructure.packet.s2c.TrainEditReturnPacket;

import net.createmod.catnip.net.base.ServerboundPacketPayload;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public record TrainEditPacket(UUID id, String name, Identifier iconType,
							  int mapColor) implements ServerboundPacketPayload {
	public static StreamCodec<RegistryFriendlyByteBuf, TrainEditPacket> STREAM_CODEC = StreamCodec.composite(
		UUIDUtil.STREAM_CODEC,
		TrainEditPacket::id,
		ByteBufCodecs.stringUtf8(256),
		TrainEditPacket::name,
		Identifier.STREAM_CODEC,
		TrainEditPacket::iconType,
		ByteBufCodecs.INT,
		TrainEditPacket::mapColor,
		TrainEditPacket::new
	);

	@Override
	public void handle(ServerPlayer player) {
		ServerPlayer sender = player;
		ServerLevel world = sender.level();
		Train train = Create.RAILWAYS.sided(world).trains.get(this.id());
		if (train == null) {
			return;
		}
		if (!this.name().isBlank()) {
			train.name = Component.literal(this.name());
		}
		train.icon = TrainIconType.byId(this.iconType());
		train.mapColorIndex = Math.clamp(this.mapColor(), 0, 15);
		CatnipServices.NETWORK.sendToAllClients(new TrainEditReturnPacket(this.id(), this.name(), this.iconType(), train.mapColorIndex));
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.C_CONFIGURE_TRAIN;
	}
}
