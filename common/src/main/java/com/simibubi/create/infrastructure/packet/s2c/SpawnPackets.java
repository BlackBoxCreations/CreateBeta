package com.simibubi.create.infrastructure.packet.s2c;

import java.util.LinkedHashMap;
import java.util.Map;

import com.simibubi.create.Create;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.protocol.game.ClientGamePacketListener;

/**
 * Entity spawn packets that extend the vanilla add-entity packet with extra data. They stay in the game protocol, so
 * the entity and its data arrive in one packet.
 */
public final class SpawnPackets {
	public static final Map<PacketType<Packet<ClientGamePacketListener>>, StreamCodec<? super RegistryFriendlyByteBuf, Packet<ClientGamePacketListener>>> S2C = new LinkedHashMap<>();

	public static final PacketType<SuperGlueSpawnPacket> SUPER_GLUE_SPAWN = s2c("super_glue_spawn", SuperGlueSpawnPacket.CODEC);
	public static final PacketType<NbtSpawnPacket> NBT_SPAWN = s2c("nbt_spawn", NbtSpawnPacket.CODEC);
	public static final PacketType<EjectorItemSpawnPacket> EJECTOR_ITEM_SPAWN = s2c("ejector_item_spawn", EjectorItemSpawnPacket.CODEC);
	public static final PacketType<PackageSpawnPacket> PACKAGE_SPAWN = s2c("package_spawn", PackageSpawnPacket.CODEC);

	private SpawnPackets() {
	}

	@SuppressWarnings("unchecked")
	private static <T extends Packet<ClientGamePacketListener>> PacketType<T> s2c(String id, StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
		PacketType<T> type = new PacketType<>(PacketFlow.CLIENTBOUND, Create.asResource(id));
		S2C.put(
			(PacketType<Packet<ClientGamePacketListener>>) type,
			(StreamCodec<? super RegistryFriendlyByteBuf, Packet<ClientGamePacketListener>>) codec
		);
		return type;
	}
}
