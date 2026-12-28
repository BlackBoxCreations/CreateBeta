package com.simibubi.create.content.kinetics.chainConveyor;

import java.util.Map;
import java.util.UUID;

import com.simibubi.create.content.kinetics.chainConveyor.ClientboundChainConveyorRidingPacket;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Player;

public class ServerChainConveyorHandler {


	public static Object2IntMap<UUID> hangingPlayers = new Object2IntOpenHashMap<>();

	public static int ticks;

	public static void handleTTLPacket(Player player) {
		handleTTLPacket(player.level().getServer(), player);
	}

	public static void handleTTLPacket(MinecraftServer server, Player player) {
		int count = hangingPlayers.size();
		hangingPlayers.put(player.getUUID(), 20);

		if (hangingPlayers.size() != count) {
			sync(server);
		}
	}

	public static void handleStopRidingPacket(Player player) {
		handleStopRidingPacket(player.level().getServer(), player);
	}

	public static void handleStopRidingPacket(MinecraftServer server, Player player) {
		if (hangingPlayers.removeInt(player.getUUID()) != 0) {
			sync(server);
		}
	}

	public static void tick(MinecraftServer server) {
		ticks++;

		int before = hangingPlayers.size();

		ObjectIterator<Object2IntMap.Entry<UUID>> iterator = hangingPlayers.object2IntEntrySet().iterator();
		while (iterator.hasNext()) {
			Map.Entry<UUID, Integer> entry = iterator.next();
			int newTTL = entry.getValue() - 1;
			if (newTTL <= 0) {
				iterator.remove();
			} else {
				entry.setValue(newTTL);
			}
		}

		int after = hangingPlayers.size();

		if (ticks % 10 != 0 && before == after) {
			return;
		}

		sync(server);

	}

	public static void sync(MinecraftServer server) {
		CatnipServices.NETWORK.sendToAllClients(new ClientboundChainConveyorRidingPacket(hangingPlayers.keySet()));
	}

}
