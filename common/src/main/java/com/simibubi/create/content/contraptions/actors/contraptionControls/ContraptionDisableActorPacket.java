package com.simibubi.create.content.contraptions.actors.contraptionControls;

import com.simibubi.create.AllHandleClient;
import com.simibubi.create.AllPackets;

import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

public record ContraptionDisableActorPacket(int entityId, ItemStack filter,
											boolean enable) implements ClientboundPacketPayload {
	public static final StreamCodec<RegistryFriendlyByteBuf, ContraptionDisableActorPacket> STREAM_CODEC = StreamCodec.composite(
		ByteBufCodecs.INT,
		ContraptionDisableActorPacket::entityId,
		ItemStack.OPTIONAL_STREAM_CODEC,
		ContraptionDisableActorPacket::filter,
		ByteBufCodecs.BOOL,
		ContraptionDisableActorPacket::enable,
		ContraptionDisableActorPacket::new
	);

	@Override
	public void handle(LocalPlayer player) {
		AllHandleClient.onContraptionDisableActor(this);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.CONTRAPTION_ACTOR_TOGGLE;
	}
}
