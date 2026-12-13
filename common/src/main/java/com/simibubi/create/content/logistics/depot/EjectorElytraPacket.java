package com.simibubi.create.content.logistics.depot;

import com.simibubi.create.AllPackets;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.net.base.ServerboundPacketPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;

public record EjectorElytraPacket(BlockPos pos) implements ServerboundPacketPayload {
	public static final StreamCodec<ByteBuf, EjectorElytraPacket> STREAM_CODEC = BlockPos.STREAM_CODEC.map(
		EjectorElytraPacket::new,
		EjectorElytraPacket::pos
	);

	@Override
	public void handle(ServerPlayer player) {
		ServerLevel world = player.level();
		if (!world.isLoaded(this.pos()) || !isNearby(player, this.pos())) {
			return;
		}
		BlockEntity blockEntity = world.getBlockEntity(this.pos());
		if (blockEntity instanceof EjectorBlockEntity ejector && player.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA)) {
			ejector.deployElytra(player);
		}
	}

	private static boolean isNearby(ServerPlayer player, BlockPos pos) {
		return player.blockPosition().closerThan(pos, 24);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.EJECTOR_ELYTRA;
	}
}
