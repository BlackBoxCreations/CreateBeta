package com.simibubi.create.content.equipment.toolbox;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllPackets;
import com.simibubi.create.AllSynchedDatas;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.codecs.stream.CatnipStreamCodecBuilders;
import net.createmod.catnip.net.base.ServerboundPacketPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

public record ToolboxEquipPacket(@Nullable BlockPos toolboxPos, int slot,
								 int hotbarSlot) implements ServerboundPacketPayload {
	@SuppressWarnings("DataFlowIssue")
	public static final StreamCodec<ByteBuf, ToolboxEquipPacket> STREAM_CODEC = StreamCodec.composite(
		CatnipStreamCodecBuilders.nullable(BlockPos.STREAM_CODEC),
		ToolboxEquipPacket::toolboxPos,
		ByteBufCodecs.VAR_INT,
		ToolboxEquipPacket::slot,
		ByteBufCodecs.VAR_INT,
		ToolboxEquipPacket::hotbarSlot,
		ToolboxEquipPacket::new
	);

	@Override
	public void handle(ServerPlayer player) {
		BlockPos toolboxPos = this.toolboxPos();
		int slot = this.slot();
		int hotbarSlot = this.hotbarSlot();
		if (hotbarSlot < 0 || hotbarSlot >= Inventory.getSelectionSize()) {
			return;
		}
		if (toolboxPos == null) {
			ToolboxHandler.unequip(player, hotbarSlot, false);
			ToolboxHandler.syncData(player, AllSynchedDatas.TOOLBOX.get(player));
			return;
		}
		ServerLevel world = player.level();
		BlockEntity blockEntity = world.getBlockEntity(toolboxPos);
		double maxRange = ToolboxHandler.getMaxRange(player);
		if (player.distanceToSqr(
			toolboxPos.getX() + 0.5,
			toolboxPos.getY(),
			toolboxPos.getZ() + 0.5
		) > maxRange * maxRange) {
			return;
		}
		if (!(blockEntity instanceof ToolboxBlockEntity toolboxBlockEntity)) {
			return;
		}

		ToolboxHandler.unequip(player, hotbarSlot, false);

		if (slot < 0 || slot >= 8) {
			ToolboxHandler.syncData(player, AllSynchedDatas.TOOLBOX.get(player));
			return;
		}

		Inventory playerInventory = player.getInventory();
		ItemStack playerStack = playerInventory.getItem(hotbarSlot);
		if (!playerStack.isEmpty() && !ToolboxInventory.canItemsShareCompartment(
			playerStack,
			toolboxBlockEntity.inventory.filters.get(slot)
		)) {
			toolboxBlockEntity.inventory.inLimitedMode(inventory -> {
				int count = playerStack.getCount();
				int insert = inventory.insertExist(playerStack);
				if (insert != count) {
					count -= insert;
					insert = playerInventory.insert(
						playerStack,
						count,
						Inventory.getSelectionSize(),
						Inventory.INVENTORY_SIZE
					);
				}
				if (insert == count) {
					playerInventory.setItem(hotbarSlot, ItemStack.EMPTY);
				} else {
					playerStack.setCount(count - insert);
				}
			});
		}

		CompoundTag compound = AllSynchedDatas.TOOLBOX.get(player);
		String key = String.valueOf(hotbarSlot);

		CompoundTag data = new CompoundTag();
		data.putInt("Slot", slot);
		data.store("Pos", BlockPos.CODEC, toolboxPos);
		compound.put(key, data);

		toolboxBlockEntity.connectPlayer(slot, player, hotbarSlot);
		ToolboxHandler.syncData(player, compound);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.TOOLBOX_EQUIP;
	}
}
