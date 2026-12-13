package com.simibubi.create.neoforge.mixin;

import org.spongepowered.asm.mixin.Mixin;

import com.simibubi.create.foundation.blockEntity.SyncedBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.Connection;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;

/**
 * NeoForge passes the connection along with a block entity's data packet; Create only needs the data.
 */
@Mixin(SyncedBlockEntity.class)
public abstract class SyncedBlockEntityMixin extends BlockEntity {
	private SyncedBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	@Override
	public void onDataPacket(Connection connection, ValueInput input) {
		((SyncedBlockEntity) (Object) this).onDataPacket(input);
	}
}
