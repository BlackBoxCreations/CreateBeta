package com.simibubi.create.content.trains;

import java.util.UUID;

import com.simibubi.create.AllPackets;
import com.simibubi.create.Create;
import com.simibubi.create.content.trains.entity.Carriage;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.foundation.advancement.AllAdvancements;
import com.simibubi.create.infrastructure.packet.s2c.HonkReturnPacket;

import net.createmod.catnip.net.base.ServerboundPacketPayload;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.gameevent.GameEvent;

public record HonkPacket(UUID trainId, boolean isHonk) implements ServerboundPacketPayload {
	public static final StreamCodec<RegistryFriendlyByteBuf, HonkPacket> STREAM_CODEC = StreamCodec.composite(
		UUIDUtil.STREAM_CODEC,
		HonkPacket::trainId,
		ByteBufCodecs.BOOL,
		HonkPacket::isHonk,
		HonkPacket::new
	);

	public HonkPacket(Train train, boolean isHonk) {
		this(train.id, isHonk);
	}

	@Override
	public void handle(ServerPlayer player) {
		Train train = Create.RAILWAYS.sided(player.level()).trains.get(this.trainId());
		if (train == null) {
			return;
		}

		if (!isNearTrain(player, train)) {
			return;
		}
		AllAdvancements.TRAIN_WHISTLE.trigger(player);
		CatnipServices.NETWORK.sendToAllClients(new HonkReturnPacket(train, this.isHonk()));

		Entity entity = train.carriages.getFirst().anyAvailableEntity();
		player.level().gameEvent(entity == null ? player : entity, GameEvent.RESONATE_15, player.position());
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
		return AllPackets.C_TRAIN_HONK;
	}
}
