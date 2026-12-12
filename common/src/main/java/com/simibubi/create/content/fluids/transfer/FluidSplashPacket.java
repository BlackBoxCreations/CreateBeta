package com.simibubi.create.content.fluids.transfer;

import com.simibubi.create.AllHandleClient;
import com.simibubi.create.AllPackets;

import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.material.Fluid;

public record FluidSplashPacket(BlockPos pos, Fluid fluid) implements ClientboundPacketPayload {
	public static final StreamCodec<RegistryFriendlyByteBuf, FluidSplashPacket> STREAM_CODEC = StreamCodec.composite(
		BlockPos.STREAM_CODEC,
		FluidSplashPacket::pos,
		ByteBufCodecs.registry(Registries.FLUID),
		FluidSplashPacket::fluid,
		FluidSplashPacket::new
	);

	@Override
	public void handle(LocalPlayer player) {
		AllHandleClient.onFluidSplash(this);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.FLUID_SPLASH;
	}
}
