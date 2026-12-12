package com.simibubi.create.content.contraptions;

import com.simibubi.create.AllHandleClient;
import com.simibubi.create.AllPackets;
import com.simibubi.create.content.contraptions.StructureTransform;

import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record ContraptionDisassemblyPacket(int entityId,
										   StructureTransform transform) implements ClientboundPacketPayload {
	public static final StreamCodec<RegistryFriendlyByteBuf, ContraptionDisassemblyPacket> STREAM_CODEC = StreamCodec.composite(
		ByteBufCodecs.INT,
		ContraptionDisassemblyPacket::entityId,
		StructureTransform.STREAM_CODEC,
		ContraptionDisassemblyPacket::transform,
		ContraptionDisassemblyPacket::new
	);

	@Override
	public void handle(LocalPlayer player) {
		AllHandleClient.onContraptionDisassembly(this);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.CONTRAPTION_DISASSEMBLE;
	}
}
