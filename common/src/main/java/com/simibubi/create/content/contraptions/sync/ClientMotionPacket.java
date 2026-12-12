package com.simibubi.create.content.contraptions.sync;

import com.simibubi.create.AllPackets;

import net.createmod.catnip.net.base.ServerboundPacketPayload;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

public record ClientMotionPacket(Vec3 motion, boolean onGround,
								 float limbSwing) implements ServerboundPacketPayload {
	public static final StreamCodec<RegistryFriendlyByteBuf, ClientMotionPacket> STREAM_CODEC = StreamCodec.composite(
		Vec3.STREAM_CODEC,
		ClientMotionPacket::motion,
		ByteBufCodecs.BOOL,
		ClientMotionPacket::onGround,
		ByteBufCodecs.FLOAT,
		ClientMotionPacket::limbSwing,
		ClientMotionPacket::new
	);

	@Override
	public void handle(ServerPlayer player) {
		ServerPlayer sender = player;
		sender.setDeltaMovement(this.motion());
		sender.setOnGround(this.onGround());
		if (this.onGround()) {
			sender.causeFallDamage(sender.fallDistance, 1, sender.damageSources().fall());
			sender.fallDistance = 0;
			sender.connection.aboveGroundTickCount = 0;
			sender.connection.aboveGroundVehicleTickCount = 0;
		}
		CatnipServices.NETWORK.sendToClientsTrackingEntity(sender, new LimbSwingUpdatePacket(sender.getId(), sender.position(), this.limbSwing()));
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.CLIENT_MOTION;
	}
}
