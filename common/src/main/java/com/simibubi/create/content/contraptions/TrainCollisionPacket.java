package com.simibubi.create.content.contraptions;

import com.simibubi.create.AllDamageSources;
import com.simibubi.create.AllPackets;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.net.base.ServerboundPacketPayload;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;

public record TrainCollisionPacket(int damage, int contraptionEntityId) implements ServerboundPacketPayload {
	public static final StreamCodec<ByteBuf, TrainCollisionPacket> STREAM_CODEC = StreamCodec.composite(
		ByteBufCodecs.INT,
		TrainCollisionPacket::damage,
		ByteBufCodecs.INT,
		TrainCollisionPacket::contraptionEntityId,
		TrainCollisionPacket::new
	);

	@Override
	public void handle(ServerPlayer player) {
		ServerLevel world = player.level();
		Entity entity = world.getEntity(this.contraptionEntityId());
		if (!(entity instanceof CarriageContraptionEntity cce)) {
			return;
		}

		if (this.damage() <= 0) {
			return;
		}
		player.hurtServer(world, AllDamageSources.get(world).runOver(cce), this.damage());
		world.playSound(player, entity.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.NEUTRAL, 1, 0.75f);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.TRAIN_COLLISION;
	}
}
