package com.simibubi.create.content.contraptions.glue;

import com.simibubi.create.AllHandleClient;
import com.simibubi.create.AllPackets;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record GlueEffectPacket(BlockPos pos, Direction direction,
							   boolean fullBlock) implements ClientboundPacketPayload {
	public static final StreamCodec<ByteBuf, GlueEffectPacket> STREAM_CODEC = StreamCodec.composite(
		BlockPos.STREAM_CODEC,
		GlueEffectPacket::pos,
		Direction.STREAM_CODEC,
		GlueEffectPacket::direction,
		ByteBufCodecs.BOOL,
		GlueEffectPacket::fullBlock,
		GlueEffectPacket::new
	);

	@Override
	public void handle(LocalPlayer player) {
		AllHandleClient.onGlueEffect(this);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.GLUE_EFFECT;
	}
}
