package com.simibubi.create.content.kinetics.mechanicalArm;

import java.util.List;

import com.mojang.serialization.Codec;
import com.simibubi.create.AllPackets;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlockEntity;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPoint;

import net.createmod.catnip.codecs.stream.CatnipStreamCodecs;
import net.createmod.catnip.net.base.ServerboundPacketPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public record ArmPlacementPacket(ListTag tag, BlockPos pos) implements ServerboundPacketPayload {
	public static final StreamCodec<RegistryFriendlyByteBuf, ArmPlacementPacket> STREAM_CODEC = StreamCodec.composite(
		CatnipStreamCodecs.COMPOUND_LIST_TAG,
		ArmPlacementPacket::tag,
		BlockPos.STREAM_CODEC,
		ArmPlacementPacket::pos,
		ArmPlacementPacket::new
	);

	public ArmPlacementPacket(List<ArmInteractionPoint> points, BlockPos pos) {
		this(new ListTag(), pos);
		Codec<ArmInteractionPoint> codec = ArmInteractionPoint.getCodec(null, pos);
		ArmBlockEntity.appendEncodedPoints(points, codec, tag);
	}

	@Override
	public void handle(ServerPlayer player) {
		Level world = player.level();
		if (!world.isLoaded(this.pos()) || !isNearby(player, this.pos())) {
			return;
		}
		BlockEntity blockEntity = world.getBlockEntity(this.pos());
		if (!(blockEntity instanceof ArmBlockEntity arm)) {
			return;
		}

		arm.setPlacedInteractionPoints(this.tag());
	}

	private static boolean isNearby(ServerPlayer player, BlockPos pos) {
		return player.blockPosition().closerThan(pos, 24);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.PLACE_ARM;
	}
}
