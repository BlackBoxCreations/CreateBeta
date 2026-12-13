package com.simibubi.create.content.equipment.symmetryWand;

import java.util.List;

import com.simibubi.create.AllHandleClient;
import com.simibubi.create.AllPackets;

import net.createmod.catnip.codecs.stream.CatnipStreamCodecBuilders;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record SymmetryEffectPacket(BlockPos mirror,
								   List<BlockPos> positions) implements ClientboundPacketPayload {
	public static final StreamCodec<RegistryFriendlyByteBuf, SymmetryEffectPacket> STREAM_CODEC = StreamCodec.composite(
		BlockPos.STREAM_CODEC,
		SymmetryEffectPacket::mirror,
		CatnipStreamCodecBuilders.list(BlockPos.STREAM_CODEC),
		SymmetryEffectPacket::positions,
		SymmetryEffectPacket::new
	);

	@Override
	public void handle(LocalPlayer player) {
		AllHandleClient.onSymmetryEffect(this);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.SYMMETRY_EFFECT;
	}
}
