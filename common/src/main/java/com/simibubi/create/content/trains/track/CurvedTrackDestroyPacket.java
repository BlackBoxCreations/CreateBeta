package com.simibubi.create.content.trains.track;

import com.simibubi.create.AllPackets;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.Create;
import com.simibubi.create.foundation.networking.BlockEntityConfigurationPacket;
import com.simibubi.create.infrastructure.config.AllConfigs;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;

public class CurvedTrackDestroyPacket extends BlockEntityConfigurationPacket<TrackBlockEntity> {
	public static final StreamCodec<ByteBuf, CurvedTrackDestroyPacket> STREAM_CODEC = StreamCodec.composite(
		BlockPos.STREAM_CODEC,
		CurvedTrackDestroyPacket::pos,
		BlockPos.STREAM_CODEC,
		CurvedTrackDestroyPacket::targetPos,
		BlockPos.STREAM_CODEC,
		CurvedTrackDestroyPacket::soundSource,
		ByteBufCodecs.BOOL,
		CurvedTrackDestroyPacket::wrench,
		CurvedTrackDestroyPacket::new
	);

	private final BlockPos targetPos;
	private final BlockPos soundSource;
	private final boolean wrench;

	public CurvedTrackDestroyPacket(BlockPos pos, BlockPos targetPos, BlockPos soundSource, boolean wrench) {
		super(pos);
		this.targetPos = targetPos;
		this.soundSource = soundSource;
		this.wrench = wrench;
	}

	public BlockPos targetPos() {
		return targetPos;
	}

	public BlockPos soundSource() {
		return soundSource;
	}

	public boolean wrench() {
		return wrench;
	}

	@Override
	protected int maxRange() {
		return AllConfigs.server().trains.maxTrackPlacementLength.get() + 16;
	}

	@Override
	protected void applySettings(ServerPlayer player, TrackBlockEntity be) {
		ServerLevel world = player.level();
		int verifyDistance = AllConfigs.server().trains.maxTrackPlacementLength.get() * 4;
		if (!be.getBlockPos().closerThan(player.blockPosition(), verifyDistance)) {
			Create.LOGGER.warn(player.getScoreboardName() + " too far away from destroyed Curve track");
			return;
		}

		BlockPos targetPos = this.targetPos();
		BezierConnection bezierConnection = be.getConnections().get(targetPos);
		if (bezierConnection == null) {
			return;
		}

		be.removeConnection(targetPos);
		if (world.getBlockEntity(targetPos) instanceof TrackBlockEntity other) {
			other.removeConnection(pos);
		}

		BlockState blockState = be.getBlockState();
		TrackPropagator.onRailRemoved(world, pos, blockState);

		if (this.wrench()) {
			AllSoundEvents.WRENCH_REMOVE.playOnServer(
				world,
				this.soundSource(),
				1,
				world.getRandom().nextFloat() * 0.5f + 0.5f
			);
			if (!player.isCreative() && bezierConnection != null) {
				bezierConnection.addItemsToPlayer(player);
			}
		} else if (!player.isCreative() && bezierConnection != null) {
			bezierConnection.spawnItems(world);
		}

		bezierConnection.spawnDestroyParticles(world);
		BlockSoundSet soundtype = blockState.getSounds(world);
		soundtype.breakSound().ifPresent(sound -> world.playSound(
			null,
			this.soundSource(),
			sound,
			SoundSource.BLOCKS,
			(soundtype.volume() + 1.0F) / 2.0F,
			soundtype.pitch() * 0.8F
		));
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.DESTROY_CURVED_TRACK;
	}
}
