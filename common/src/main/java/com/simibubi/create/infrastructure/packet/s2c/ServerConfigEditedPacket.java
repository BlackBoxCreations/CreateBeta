package com.simibubi.create.infrastructure.packet.s2c;

import java.util.Map;

import com.simibubi.create.AllPackets;
import com.simibubi.create.infrastructure.packet.c2s.EditServerConfigPacket;

import net.createmod.catnip.config.Builder;
import net.createmod.catnip.config.ConfigRegistry;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record ServerConfigEditedPacket(String modId, Map<String, String> values) implements ClientboundPacketPayload {
	public static final StreamCodec<RegistryFriendlyByteBuf, ServerConfigEditedPacket> STREAM_CODEC = StreamCodec.composite(
		ByteBufCodecs.stringUtf8(256),
		ServerConfigEditedPacket::modId,
		EditServerConfigPacket.VALUES_CODEC,
		ServerConfigEditedPacket::values,
		ServerConfigEditedPacket::new
	);

	@Override
	public void handle(LocalPlayer player) {
		if (player.connection.getConnection().isMemoryConnection()) {
			return;
		}
		Builder builder = ConfigRegistry.find(modId, ConfigRegistry.SERVER);
		if (builder != null) {
			values.forEach(builder::edit);
		}
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.SERVER_CONFIG_EDITED;
	}
}
