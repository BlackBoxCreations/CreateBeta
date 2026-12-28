package com.simibubi.create.infrastructure.config;

import java.util.function.Consumer;

import com.simibubi.create.Create;
import com.simibubi.create.infrastructure.packet.s2c.AddonConfigPacket;
import com.simibubi.create.infrastructure.packet.s2c.ServerConfigPacket;

import net.minecraft.network.protocol.Packet;
import net.minecraft.server.network.ConfigurationTask;


public record SyncConfigTask(Consumer<Type> callback) implements ConfigurationTask {
	public static Type KEY = new Type(Create.ID);

	@Override
	public void start(Consumer<Packet<?>> sender) {
		Packet<?> packet = ServerConfigPacket.create();
		if (packet != null) {
			sender.accept(packet);
		}
		Packet<?> addons = AddonConfigPacket.create();
		if (addons != null) {
			sender.accept(addons);
		}
		callback.accept(KEY);
	}

	@Override
	public Type type() {
		return KEY;
	}
}
