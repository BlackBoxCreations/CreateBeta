package com.simibubi.create.content.contraptions.wrench;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllPackets;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.equipment.wrench.RadialWrenchRules;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.codecs.stream.CatnipStreamCodecs;
import net.createmod.catnip.net.base.ServerboundPacketPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public record RadialWrenchMenuSubmitPacket(BlockPos blockPos,
										   BlockState newState) implements ServerboundPacketPayload {
	public static final StreamCodec<ByteBuf, RadialWrenchMenuSubmitPacket> STREAM_CODEC = StreamCodec.composite(
		BlockPos.STREAM_CODEC,
		RadialWrenchMenuSubmitPacket::blockPos,
		CatnipStreamCodecs.BLOCK_STATE,
		RadialWrenchMenuSubmitPacket::newState,
		RadialWrenchMenuSubmitPacket::new
	);

	@Override
	public void handle(ServerPlayer player) {
		ServerLevel world = player.level();
		BlockPos blockPos = this.blockPos();
		BlockState newState = this.newState();
		if (player.isSpectator() || !player.mayBuild() || !world.isLoaded(blockPos) || !player.isWithinBlockInteractionRange(blockPos, 2.0) || !AllItems.WRENCH.isIn(player.getMainHandItem())) {
			return;
		}
		if (!world.mayInteract(player, blockPos) || !RadialWrenchRules.isAllowedChange(world.getBlockState(blockPos), newState)) {
			return;
		}

		BlockState updatedState = Block.updateFromNeighbourShapes(newState, world, blockPos);
		KineticBlockEntity.switchToBlockState(world, blockPos, updatedState);

		IWrenchable.playRotateSound(world, blockPos);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.RADIAL_WRENCH_MENU_SUBMIT;
	}
}
