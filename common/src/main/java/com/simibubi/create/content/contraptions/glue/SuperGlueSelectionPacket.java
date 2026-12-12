package com.simibubi.create.content.contraptions.glue;

import java.util.Set;

import com.simibubi.create.AllPackets;
import com.simibubi.create.foundation.advancement.AllAdvancements;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.net.base.ServerboundPacketPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public record SuperGlueSelectionPacket(BlockPos from, BlockPos to) implements ServerboundPacketPayload {
	public static final StreamCodec<ByteBuf, SuperGlueSelectionPacket> STREAM_CODEC = StreamCodec.composite(
		BlockPos.STREAM_CODEC,
		SuperGlueSelectionPacket::from,
		BlockPos.STREAM_CODEC,
		SuperGlueSelectionPacket::to,
		SuperGlueSelectionPacket::new
	);

	@Override
	public void handle(ServerPlayer player) {
		ServerLevel world = player.level();
		double range = player.getAttributeValue(Attributes.BLOCK_INTERACTION_RANGE) + 2;
		BlockPos to = this.to();
		if (player.distanceToSqr(Vec3.atCenterOf(to)) > range * range) {
			return;
		}
		BlockPos from = this.from();
		if (!to.closerThan(from, 25)) {
			return;
		}

		Set<BlockPos> group = SuperGlueSelectionHelper.searchGlueGroup(world, from, to, false);
		if (group == null) {
			return;
		}
		if (!group.contains(to)) {
			return;
		}
		if (!SuperGlueSelectionHelper.collectGlueFromInventory(player, 1, true)) {
			return;
		}

		AABB bb = SuperGlueEntity.span(from, to);
		SuperGlueSelectionHelper.collectGlueFromInventory(player, 1, false);
		SuperGlueEntity entity = new SuperGlueEntity(world, bb);
		world.addFreshEntity(entity);
		entity.spawnParticles();

		AllAdvancements.SUPER_GLUE.trigger(player);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.GLUE_IN_AREA;
	}
}
