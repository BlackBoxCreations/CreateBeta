package com.simibubi.create.infrastructure.player;

import org.jspecify.annotations.Nullable;

import io.netty.channel.ChannelFutureListener;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;

public final class FakePlayerNetworkHandler extends ServerGamePacketListenerImpl {
	private static final Connection FAKE_CONNECTION = new FakeClientConnection();

	public FakePlayerNetworkHandler(MinecraftServer server, ServerPlayer player) {
		super(server, FAKE_CONNECTION, player, CommonListenerCookie.createInitial(player.getGameProfile(), false));
	}

	@Override
	public void send(Packet<?> packet, @Nullable ChannelFutureListener callbacks) {
	}

	private static final class FakeClientConnection extends Connection {
		private FakeClientConnection() {
			super(PacketFlow.CLIENTBOUND);
		}
	}
}
