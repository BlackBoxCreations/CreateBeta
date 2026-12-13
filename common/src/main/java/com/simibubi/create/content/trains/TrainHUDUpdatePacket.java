package com.simibubi.create.content.trains;

import java.util.UUID;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllPackets;
import com.simibubi.create.Create;
import com.simibubi.create.content.trains.entity.Carriage;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.content.trains.entity.Train;

import net.createmod.catnip.codecs.stream.CatnipStreamCodecBuilders;
import net.createmod.catnip.net.base.ServerboundPacketPayload;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;

public record TrainHUDUpdatePacket(UUID trainId,
								   @Nullable Double throttle) implements ServerboundPacketPayload {
	@SuppressWarnings("DataFlowIssue")
	public static final StreamCodec<RegistryFriendlyByteBuf, TrainHUDUpdatePacket> STREAM_CODEC = StreamCodec.composite(
		UUIDUtil.STREAM_CODEC,
		TrainHUDUpdatePacket::trainId,
		CatnipStreamCodecBuilders.nullable(ByteBufCodecs.DOUBLE),
		TrainHUDUpdatePacket::throttle,
		TrainHUDUpdatePacket::new
	);

	public TrainHUDUpdatePacket(Train train, Double sendThrottle) {
		this(train.id, sendThrottle);
	}

	@Override
	public void handle(ServerPlayer player) {
		Train train = Create.RAILWAYS.sided(player.level()).trains.get(this.trainId());
		if (train == null) {
			return;
		}

		Double throttle = this.throttle();
		if (throttle != null && Double.isFinite(throttle) && isNearTrain(player, train)) {
			train.throttle = Math.clamp(throttle, 1 / 18.0, 1);
		}
	}

	private static boolean isNearTrain(ServerPlayer player, Train train) {
		for (Carriage carriage : train.carriages) {
			CarriageContraptionEntity entity = carriage.anyAvailableEntity();
			if (entity != null && entity.level() == player.level() && entity.distanceToSqr(player) < 64 * 64) {
				return true;
			}
		}
		return false;
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.C_TRAIN_HUD;
	}
}
