package com.simibubi.create.content.trains.entity;

import com.simibubi.create.AllHandleClient;
import com.simibubi.create.AllPackets;

import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record TrainPromptPacket(Component text, boolean shadow) implements ClientboundPacketPayload {
	public static final StreamCodec<RegistryFriendlyByteBuf, TrainPromptPacket> STREAM_CODEC = StreamCodec.composite(
		ComponentSerialization.TRUSTED_CONTEXT_FREE_STREAM_CODEC,
		TrainPromptPacket::text,
		ByteBufCodecs.BOOL,
		TrainPromptPacket::shadow,
		TrainPromptPacket::new
	);

	@Override
	public void handle(LocalPlayer player) {
		AllHandleClient.onTrainPrompt(this);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.S_TRAIN_PROMPT;
	}
}
