package com.simibubi.create.content.logistics.box;

import com.simibubi.create.AllHandleClient;
import com.simibubi.create.AllPackets;

import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public record PackageDestroyPacket(Vec3 location, ItemStack box) implements ClientboundPacketPayload {
	public static final StreamCodec<RegistryFriendlyByteBuf, PackageDestroyPacket> STREAM_CODEC = StreamCodec.composite(
		Vec3.STREAM_CODEC,
		PackageDestroyPacket::location,
		ItemStack.STREAM_CODEC,
		PackageDestroyPacket::box,
		PackageDestroyPacket::new
	);

	@Override
	public void handle(LocalPlayer player) {
		AllHandleClient.onPackageDestroy(this);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.PACKAGE_DESTROYED;
	}
}
