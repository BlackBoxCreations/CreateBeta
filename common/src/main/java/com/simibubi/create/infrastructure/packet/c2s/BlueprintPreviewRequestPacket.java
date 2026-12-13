package com.simibubi.create.infrastructure.packet.c2s;

import com.simibubi.create.AllPackets;
import com.simibubi.create.content.equipment.blueprint.BlueprintEntity;
import com.simibubi.create.infrastructure.packet.s2c.BlueprintPreviewPacket;

import net.createmod.catnip.net.base.ServerboundPacketPayload;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public record BlueprintPreviewRequestPacket(int entityId, int index,
											boolean sneaking) implements ServerboundPacketPayload {
	public static final StreamCodec<RegistryFriendlyByteBuf, BlueprintPreviewRequestPacket> STREAM_CODEC = StreamCodec.composite(
		ByteBufCodecs.INT,
		BlueprintPreviewRequestPacket::entityId,
		ByteBufCodecs.VAR_INT,
		BlueprintPreviewRequestPacket::index,
		ByteBufCodecs.BOOL,
		BlueprintPreviewRequestPacket::sneaking,
		BlueprintPreviewRequestPacket::new
	);

	@Override
	public void handle(ServerPlayer player) {
		Entity entity = player.level().getEntity(this.entityId());
		if (!(entity instanceof BlueprintEntity blueprint)) {
			CatnipServices.NETWORK.sendToClient(player, BlueprintPreviewPacket.EMPTY);
			return;
		}
		CatnipServices.NETWORK.sendToClient(player, BlueprintEntity.getPreview(blueprint, this.index(), player, this.sneaking()));
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.REQUEST_BLUEPRINT_PREVIEW;
	}
}
