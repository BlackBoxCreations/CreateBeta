package net.createmod.catnip.platform;

import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

import net.createmod.catnip.net.base.CatnipPacketRegistry;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.createmod.catnip.net.base.ServerboundPacketPayload;
import net.createmod.catnip.platform.services.NetworkHelper;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientCommonPacketListener;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;

public class FabricNetworkHelper implements NetworkHelper {
	/**
	 * The most the server sends in one payload, the same as the game's own limit for a decompressed packet.
	 */
	public static final int MAX_CLIENTBOUND_BYTES = 8388608;

	@Nullable
	private static MinecraftServer server;

	@ApiStatus.Internal
	public static void setServer(@Nullable MinecraftServer current) {
		server = current;
	}

	@ApiStatus.Internal
	@Override
	@SuppressWarnings("unchecked")
	public void registerPackets(CatnipPacketRegistry packetRegistry) {
		boolean client = FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT;
		for (CatnipPacketRegistry.PacketType<?> type : packetRegistry.packetsView) {
			boolean clientbound = ClientboundPacketPayload.class.isAssignableFrom(type.clazz());
			boolean serverbound = ServerboundPacketPayload.class.isAssignableFrom(type.clazz());
			if (clientbound && serverbound) {
				throw new IllegalStateException("Packet class is both clientbound and serverbound: " + type.clazz());
			} else if (clientbound) {
				CatnipPacketRegistry.PacketType<ClientboundPacketPayload> casted = (CatnipPacketRegistry.PacketType<ClientboundPacketPayload>) type;
				PayloadTypeRegistry.clientboundPlay().registerLarge(casted.type(), casted.codec(), MAX_CLIENTBOUND_BYTES);
				if (client)
					ClientPlayNetworking.registerGlobalReceiver(casted.type(), (payload, ctx) -> payload.handle(ctx.player()));
			} else if (serverbound) {
				CatnipPacketRegistry.PacketType<ServerboundPacketPayload> casted = (CatnipPacketRegistry.PacketType<ServerboundPacketPayload>) type;
				PayloadTypeRegistry.serverboundPlay().registerLarge(casted.type(), CatnipPacketRegistry.limited(casted.type(), casted.codec()),
					CatnipPacketRegistry.MAX_SERVERBOUND_BYTES);
				ServerPlayNetworking.registerGlobalReceiver(casted.type(), (payload, ctx) -> payload.handle(ctx.player()));
			}
		}
	}

	@Override
	public void sendToServer(CustomPacketPayload payload) {
		ClientPlayNetworking.send(payload);
	}

	@Override
	public void sendToClient(ServerPlayer player, CustomPacketPayload payload) {
		ServerPlayNetworking.send(player, payload);
	}

	@Override
	public void sendToAllClients(CustomPacketPayload payload) {
		if (server == null)
			throw new IllegalStateException("Cannot send clientbound payloads while no server is running");
		server.getPlayerList().broadcastAll(toClientboundPacket(payload));
	}

	@Override
	public void sendToClientsTrackingAndSelf(Entity entity, CustomPacketPayload payload) {
		if (entity.level().getChunkSource() instanceof ServerChunkCache chunkCache) {
			chunkCache.sendToTrackingPlayersAndSelf(entity, toClientboundPacket(payload));
		} else {
			throw new IllegalStateException("Cannot send clientbound payloads on the client");
		}
	}

	@Override
	public void sendToClientsTrackingEntity(Entity entity, CustomPacketPayload payload) {
		if (entity.level().getChunkSource() instanceof ServerChunkCache chunkCache) {
			chunkCache.sendToTrackingPlayers(entity, toClientboundPacket(payload));
		} else {
			throw new IllegalStateException("Cannot send clientbound payloads on the client");
		}
	}

	@Override
	public void sendToClientsTrackingChunk(ServerLevel serverLevel, ChunkPos chunk, CustomPacketPayload payload) {
		for (ServerPlayer player : serverLevel.getChunkSource().chunkMap.getPlayers(chunk, false)) {
			sendToClient(player, payload);
		}
	}

	@Override
	public void sendToClientsAround(ServerLevel serverLevel, Vec3 pos, double radius, CustomPacketPayload payload) {
		serverLevel.getServer().getPlayerList().broadcast(null, pos.x(), pos.y(), pos.z(), radius, serverLevel.dimension(), toClientboundPacket(payload));
	}

	private static Packet<ClientCommonPacketListener> toClientboundPacket(CustomPacketPayload payload) {
		return ServerPlayNetworking.createClientboundPacket(payload);
	}
}
