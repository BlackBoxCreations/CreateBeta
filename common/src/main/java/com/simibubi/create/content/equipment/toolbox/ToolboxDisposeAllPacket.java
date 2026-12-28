package com.simibubi.create.content.equipment.toolbox;

import org.apache.commons.lang3.mutable.MutableBoolean;

import com.simibubi.create.AllPackets;
import com.simibubi.create.AllSynchedDatas;
import com.simibubi.create.foundation.codec.CreateCodecs;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.net.base.ServerboundPacketPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

public record ToolboxDisposeAllPacket(BlockPos toolboxPos) implements ServerboundPacketPayload {
	public static final StreamCodec<ByteBuf, ToolboxDisposeAllPacket> STREAM_CODEC = BlockPos.STREAM_CODEC.map(ToolboxDisposeAllPacket::new,
		ToolboxDisposeAllPacket::toolboxPos
	);

	@Override
	public void handle(ServerPlayer player) {
		ServerLevel world = player.level();
		BlockPos toolboxPos = this.toolboxPos();
		BlockEntity blockEntity = world.getBlockEntity(toolboxPos);

		double maxRange = ToolboxHandler.getMaxRange(player);
		if (player.distanceToSqr(
			toolboxPos.getX() + 0.5,
			toolboxPos.getY(),
			toolboxPos.getZ() + 0.5
		) > maxRange * maxRange) {
			return;
		}
		if (!(blockEntity instanceof ToolboxBlockEntity toolbox)) {
			return;
		}

		CompoundTag compound = AllSynchedDatas.TOOLBOX.get(player);
		MutableBoolean sendData = new MutableBoolean(false);

		Inventory playerInventory = player.getInventory();
		toolbox.inventory.inLimitedMode(inventory -> {
			for (int i = 0; i < 36; i++) {
				if (compound.getCompound(String.valueOf(i)).flatMap(nbt -> nbt.read("Pos", CreateCodecs.LENIENT_BLOCK_POS))
					.map(pos -> pos.equals(toolboxPos)).orElse(false)) {
					ToolboxHandler.unequip(player, i, true);
					sendData.setTrue();
				}

				ItemStack itemStack = playerInventory.getItem(i);
				int count = itemStack.getCount();
				if (count == 0) {
					continue;
				}
				int insert = toolbox.inventory.insertExist(itemStack, count);
				if (insert == count) {
					playerInventory.setItem(i, ItemStack.EMPTY);
				} else {
					itemStack.setCount(count - insert);
				}
			}
		});

		if (sendData.booleanValue()) {
			ToolboxHandler.syncData(player, compound);
		}
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.TOOLBOX_DISPOSE_ALL;
	}
}
