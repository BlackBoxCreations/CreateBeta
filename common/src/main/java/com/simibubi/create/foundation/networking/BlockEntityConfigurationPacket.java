package com.simibubi.create.foundation.networking;

import com.simibubi.create.foundation.blockEntity.SyncedBlockEntity;

import net.createmod.catnip.net.base.ServerboundPacketPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * A client asking to change a block entity it is looking at. The checks every such packet needs run here: the player
 * may build, stands within {@link #maxRange()} and the chunk is loaded.
 */
public abstract class BlockEntityConfigurationPacket<BE extends SyncedBlockEntity> implements ServerboundPacketPayload {
	protected final BlockPos pos;

	public BlockEntityConfigurationPacket(BlockPos pos) {
		this.pos = pos;
	}

	public BlockPos pos() {
		return pos;
	}

	@SuppressWarnings("unchecked")
	@Override
	public void handle(ServerPlayer player) {
		if (player == null || player.isSpectator() || !player.mayBuild())
			return;
		ServerLevel world = player.level();
		if (!world.isLoaded(this.pos))
			return;
		if (!this.pos.closerThan(player.blockPosition(), maxRange()))
			return;
		BlockEntity blockEntity = world.getBlockEntity(this.pos);
		if (!(blockEntity instanceof SyncedBlockEntity))
			return;
		try {
			applySettings(player, (BE) blockEntity);
		} catch (ClassCastException e) {
			return;
		}
		if (!causeUpdate())
			return;
		world.getChunkSource().blockChanged(this.pos);
		blockEntity.setChanged();
	}

	protected int maxRange() {
		return 20;
	}

	protected boolean causeUpdate() {
		return true;
	}

	/**
	 * Applies the change. A packet aimed at a different kind of block entity is ignored.
	 */
	protected abstract void applySettings(ServerPlayer player, BE be);
}
