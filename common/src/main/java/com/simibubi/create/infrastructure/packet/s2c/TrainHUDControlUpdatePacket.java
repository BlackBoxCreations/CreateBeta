package com.simibubi.create.infrastructure.packet.s2c;

import java.util.UUID;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllHandleClient;
import com.simibubi.create.AllPackets;
import com.simibubi.create.content.trains.entity.Train;

import net.createmod.catnip.codecs.stream.CatnipStreamCodecBuilders;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record TrainHUDControlUpdatePacket(UUID trainId, @Nullable Double throttle, double speed,
										  int fuelTicks) implements ClientboundPacketPayload {
	@SuppressWarnings("DataFlowIssue")
	public static final StreamCodec<RegistryFriendlyByteBuf, TrainHUDControlUpdatePacket> STREAM_CODEC = StreamCodec.composite(
		UUIDUtil.STREAM_CODEC,
		TrainHUDControlUpdatePacket::trainId,
		CatnipStreamCodecBuilders.nullable(ByteBufCodecs.DOUBLE),
		TrainHUDControlUpdatePacket::throttle,
		ByteBufCodecs.DOUBLE,
		TrainHUDControlUpdatePacket::speed,
		ByteBufCodecs.VAR_INT,
		TrainHUDControlUpdatePacket::fuelTicks,
		TrainHUDControlUpdatePacket::new
	);

	public TrainHUDControlUpdatePacket(Train train) {
		this(train.id, train.throttle, nonStalledSpeed(train), train.fuelTicks);
	}

	private static double nonStalledSpeed(Train train) {
		return train.speedBeforeStall == null ? train.speed : train.speedBeforeStall;
	}

	@Override
	public void handle(LocalPlayer player) {
		AllHandleClient.onTrainHUDControlUpdate(this);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.S_TRAIN_HUD;
	}
}
