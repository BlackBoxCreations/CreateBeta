package com.simibubi.create.content.equipment.zapper;

import com.simibubi.create.AllHandleClient;
import com.simibubi.create.AllPackets;

import net.createmod.catnip.codecs.stream.CatnipStreamCodecs;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;

public record ZapperBeamPacket(Vec3 location, InteractionHand hand, boolean self,
							   Vec3 target) implements ClientboundPacketPayload {
	public static final StreamCodec<RegistryFriendlyByteBuf, ZapperBeamPacket> STREAM_CODEC = StreamCodec.composite(
		Vec3.STREAM_CODEC,
		ZapperBeamPacket::location,
		CatnipStreamCodecs.HAND,
		ZapperBeamPacket::hand,
		ByteBufCodecs.BOOL,
		ZapperBeamPacket::self,
		Vec3.STREAM_CODEC,
		ZapperBeamPacket::target,
		ZapperBeamPacket::new
	);

	@Override
	public void handle(LocalPlayer player) {
		AllHandleClient.onZapperBeam(this);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.BEAM_EFFECT;
	}
}
