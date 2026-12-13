package com.simibubi.create.content.logistics.depot;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllPackets;
import com.simibubi.create.infrastructure.config.AllConfigs;

import net.createmod.catnip.net.base.ServerboundPacketPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public record EjectorPlacementPacket(int h, int v, BlockPos pos,
									 Direction facing) implements ServerboundPacketPayload {
	public static final StreamCodec<RegistryFriendlyByteBuf, EjectorPlacementPacket> STREAM_CODEC = StreamCodec.composite(
		ByteBufCodecs.INT,
		EjectorPlacementPacket::h,
		ByteBufCodecs.INT,
		EjectorPlacementPacket::v,
		BlockPos.STREAM_CODEC,
		EjectorPlacementPacket::pos,
		Direction.STREAM_CODEC,
		EjectorPlacementPacket::facing,
		EjectorPlacementPacket::new
	);

	@Override
	public void handle(ServerPlayer player) {
		ServerLevel world = player.level();
		BlockPos pos = this.pos();
		if (!world.isLoaded(pos) || !isNearby(player, pos)) {
			return;
		}
		BlockEntity blockEntity = world.getBlockEntity(pos);
		BlockState state = world.getBlockState(pos);
		if (blockEntity instanceof EjectorBlockEntity ejector) {
			int maxDistance = AllConfigs.server().kinetics.maxEjectorDistance.get();
			ejector.setTarget(Math.min(this.h(), maxDistance), Math.clamp(this.v(), -maxDistance, maxDistance));
		}
		if (AllBlocks.WEIGHTED_EJECTOR.has(state)) {
			world.setBlockAndUpdate(pos, state.setValue(EjectorBlock.HORIZONTAL_FACING, this.facing()));
		}
	}

	private static boolean isNearby(ServerPlayer player, BlockPos pos) {
		return player.blockPosition().closerThan(pos, 24);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.PLACE_EJECTOR;
	}
}
