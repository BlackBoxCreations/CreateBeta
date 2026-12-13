package com.simibubi.create.infrastructure.packet.s2c;

import com.simibubi.create.AllHandleClient;
import com.simibubi.create.AllPackets;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.foundation.codec.CreateStreamCodecs;
import com.simibubi.create.foundation.gui.menu.MenuType;

import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record OpenScreenPacket(int id, MenuType<?> menu, Component name,
							   byte[] data) implements ClientboundPacketPayload {
	public static final StreamCodec<RegistryFriendlyByteBuf, OpenScreenPacket> STREAM_CODEC = StreamCodec.composite(
		ByteBufCodecs.CONTAINER_ID,
		OpenScreenPacket::id,
		ByteBufCodecs.registry(CreateRegistries.MENU_TYPE),
		OpenScreenPacket::menu,
		ComponentSerialization.TRUSTED_STREAM_CODEC,
		OpenScreenPacket::name,
		CreateStreamCodecs.UNBOUNDED_BYTE_ARRAY,
		OpenScreenPacket::data,
		OpenScreenPacket::new
	);

	@Override
	public void handle(LocalPlayer player) {
		AllHandleClient.onOpenScreen(this);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.OPEN_SCREEN;
	}
}
