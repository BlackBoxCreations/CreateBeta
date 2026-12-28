package com.simibubi.create.content.equipment.potatoCannon;

import com.simibubi.create.AllHandleClient;
import com.simibubi.create.AllPackets;

import net.createmod.catnip.codecs.stream.CatnipStreamCodecs;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public record PotatoCannonPacket(Vec3 location, Vec3 motion, ItemStack item, InteractionHand hand, float pitch,
								 boolean self) implements ClientboundPacketPayload {
	public static final StreamCodec<RegistryFriendlyByteBuf, PotatoCannonPacket> STREAM_CODEC = StreamCodec.composite(
		Vec3.STREAM_CODEC,
		PotatoCannonPacket::location,
		Vec3.STREAM_CODEC,
		PotatoCannonPacket::motion,
		ItemStack.OPTIONAL_STREAM_CODEC,
		PotatoCannonPacket::item,
		CatnipStreamCodecs.HAND,
		PotatoCannonPacket::hand,
		ByteBufCodecs.FLOAT,
		PotatoCannonPacket::pitch,
		ByteBufCodecs.BOOL,
		PotatoCannonPacket::self,
		PotatoCannonPacket::new
	);

	@Override
	public void handle(LocalPlayer player) {
		AllHandleClient.onPotatoCannon(this);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.POTATO_CANNON;
	}
}
