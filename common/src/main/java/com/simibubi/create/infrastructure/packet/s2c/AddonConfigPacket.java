package com.simibubi.create.infrastructure.packet.s2c;

import java.util.LinkedHashMap;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.simibubi.create.AllPackets;
import com.simibubi.create.Create;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.config.Builder;
import net.createmod.catnip.config.ConfigRegistry;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.protocol.configuration.ClientConfigurationPacketListener;

public record AddonConfigPacket(Map<String, String> settings) implements Packet<ClientConfigurationPacketListener> {
	private static final int MAX_MODS = 1024;
	private static final int MAX_LENGTH = 1 << 20;

	public static final StreamCodec<ByteBuf, AddonConfigPacket> CODEC = ByteBufCodecs.<ByteBuf, String, String, Map<String, String>>map(
		LinkedHashMap::new, ByteBufCodecs.stringUtf8(256), ByteBufCodecs.stringUtf8(MAX_LENGTH), MAX_MODS
	).map(AddonConfigPacket::new, AddonConfigPacket::settings);

	public static @Nullable Packet<?> create() {
		Map<String, String> settings = new LinkedHashMap<>();
		ConfigRegistry.forEach(ConfigRegistry.SERVER, (modId, builder) -> {
			if (!modId.equals(Create.ID)) {
				settings.put(modId, ServerConfigPacket.GSON.toJson(builder.getRoot()));
			}
		});
		return settings.isEmpty() ? null : new AddonConfigPacket(settings);
	}

	@Override
	public void handle(ClientConfigurationPacketListener listener) {
		settings.forEach((modId, json) -> {
			Builder builder = ConfigRegistry.find(modId, ConfigRegistry.SERVER);
			if (builder == null) {
				return;
			}
			try {
				builder.reload(ServerConfigPacket.GSON.fromJson(json, JsonObject.class));
			} catch (JsonParseException | ClassCastException | IllegalStateException e) {
				Create.LOGGER.error("Could not read the server settings of {}", modId, e);
			}
		});
	}

	@Override
	public PacketType<AddonConfigPacket> type() {
		return AllPackets.ADDON_CONFIG;
	}
}
