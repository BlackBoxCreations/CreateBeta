package com.simibubi.create.fabric;

import com.simibubi.create.Create;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record FabricVersionCheck() implements CustomPacketPayload {
	public static final Type<FabricVersionCheck> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Create.ID, "version/" + Create.VERSION));

	@Override
	public Type<FabricVersionCheck> type() {
		return TYPE;
	}

	static void register() {
		PayloadTypeRegistry.clientboundConfiguration().register(TYPE, StreamCodec.unit(new FabricVersionCheck()));
		ServerConfigurationConnectionEvents.CONFIGURE.register((listener, server) -> {
			if (!ServerConfigurationNetworking.canSend(listener, TYPE)) {
				listener.disconnect(Component.literal("This server runs Create " + Create.VERSION + ". Install that exact version to join."));
			}
		});
	}
}
