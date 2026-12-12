package com.simibubi.create.foundation.networking;

import com.simibubi.create.foundation.blockEntity.SyncedBlockEntity;

import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * The server to client counterpart of {@link BlockEntityConfigurationPacket}.
 */
public abstract class BlockEntityDataPacket<BE extends SyncedBlockEntity> implements ClientboundPacketPayload {
	protected final BlockPos pos;

	public BlockEntityDataPacket(BlockPos pos) {
		this.pos = pos;
	}

	public BlockPos pos() {
		return pos;
	}

	@SuppressWarnings("unchecked")
	@Override
	public void handle(LocalPlayer player) {
		BlockEntity blockEntity = player.level().getBlockEntity(pos);
		if (!(blockEntity instanceof SyncedBlockEntity))
			return;
		try {
			handlePacket((BE) blockEntity);
		} catch (ClassCastException e) {
			return;
		}
	}

	protected abstract void handlePacket(BE blockEntity);
}
