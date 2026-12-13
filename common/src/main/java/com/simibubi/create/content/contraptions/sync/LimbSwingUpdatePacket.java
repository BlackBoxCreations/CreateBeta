package com.simibubi.create.content.contraptions.sync;

import com.simibubi.create.AllHandleClient;
import com.simibubi.create.AllPackets;

import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.phys.Vec3;

public record LimbSwingUpdatePacket(int entityId, Vec3 position,
									float limbSwing) implements ClientboundPacketPayload {
	public static final StreamCodec<RegistryFriendlyByteBuf, LimbSwingUpdatePacket> STREAM_CODEC = StreamCodec.composite(
		ByteBufCodecs.INT,
		LimbSwingUpdatePacket::entityId,
		Vec3.STREAM_CODEC,
		LimbSwingUpdatePacket::position,
		ByteBufCodecs.FLOAT,
		LimbSwingUpdatePacket::limbSwing,
		LimbSwingUpdatePacket::new
	);

	@Override
	public void handle(LocalPlayer player) {
		AllHandleClient.onLimbSwingUpdate(this);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.LIMBSWING_UPDATE;
	}
}
