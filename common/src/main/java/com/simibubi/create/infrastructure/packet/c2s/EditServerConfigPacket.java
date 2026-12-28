package com.simibubi.create.infrastructure.packet.c2s;

import java.util.LinkedHashMap;
import java.util.Map;

import com.simibubi.create.AllPackets;
import com.simibubi.create.Create;
import com.simibubi.create.infrastructure.packet.s2c.ServerConfigEditedPacket;
import com.simibubi.create.infrastructure.packet.s2c.ServerConfigPacket;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.config.Builder;
import net.createmod.catnip.config.ConfigEntry;
import net.createmod.catnip.config.ConfigRegistry;
import net.createmod.catnip.net.base.ServerboundPacketPayload;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public record EditServerConfigPacket(String modId, Map<String, String> values) implements ServerboundPacketPayload {
	public static final int MAX_VALUES = 256;

	public static final StreamCodec<ByteBuf, Map<String, String>> VALUES_CODEC = ByteBufCodecs.map(
		LinkedHashMap::new, ByteBufCodecs.stringUtf8(512), ByteBufCodecs.stringUtf8(1024), MAX_VALUES
	);

	public static final StreamCodec<RegistryFriendlyByteBuf, EditServerConfigPacket> STREAM_CODEC = StreamCodec.composite(
		ByteBufCodecs.stringUtf8(256),
		EditServerConfigPacket::modId,
		VALUES_CODEC,
		EditServerConfigPacket::values,
		EditServerConfigPacket::new
	);

	public static boolean canEdit(Player player) {
		return CommandPermissionLevels.LEVEL_GAMEMASTERS.check(player.permissions());
	}

	public static boolean apply(Builder builder, Map<String, String> values) {
		boolean changed = false;
		for (Map.Entry<String, String> value : values.entrySet()) {
			changed |= builder.edit(value.getKey(), value.getValue());
		}
		if (changed) {
			builder.save();
		}
		return changed;
	}

	public static Map<String, String> current(Builder builder, Iterable<String> paths) {
		Map<String, String> current = new LinkedHashMap<>();
		for (String path : paths) {
			ConfigEntry<?> entry = builder.getEntry(path);
			if (entry != null) {
				current.put(path, format(entry));
			}
		}
		return current;
	}

	private static <T> String format(ConfigEntry<T> entry) {
		return entry.format(entry.get());
	}

	@Override
	public void handle(ServerPlayer player) {
		Builder builder = ConfigRegistry.find(modId, ConfigRegistry.SERVER);
		if (builder == null) {
			return;
		}

		boolean allowed = canEdit(player) || player.level().getServer().isSingleplayerOwner(player.nameAndId());
		boolean changed = allowed && apply(builder, values);
		ServerConfigEditedPacket reply = new ServerConfigEditedPacket(modId, current(builder, values.keySet()));
		if (changed) {
			if (modId.equals(Create.ID)) {
				ServerConfigPacket.CACHE = null;
			}
			Create.LOGGER.info("{} changed server settings of {}: {}", player.getPlainTextName(), modId, reply.values());
			CatnipServices.NETWORK.sendToAllClients(reply);
		} else {
			CatnipServices.NETWORK.sendToClient(player, reply);
		}
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.EDIT_SERVER_CONFIG;
	}
}
