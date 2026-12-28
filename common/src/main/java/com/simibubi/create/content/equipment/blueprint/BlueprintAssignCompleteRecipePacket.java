package com.simibubi.create.content.equipment.blueprint;

import java.util.List;

import com.simibubi.create.AllPackets;

import net.createmod.catnip.net.base.ServerboundPacketPayload;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

public record BlueprintAssignCompleteRecipePacket(List<ItemStack> input,
												  ItemStack output) implements ServerboundPacketPayload {
	public static final StreamCodec<RegistryFriendlyByteBuf, BlueprintAssignCompleteRecipePacket> STREAM_CODEC = StreamCodec.composite(
		ItemStack.OPTIONAL_STREAM_CODEC.apply(ByteBufCodecs.list()),
		BlueprintAssignCompleteRecipePacket::input,
		ItemStack.STREAM_CODEC,
		BlueprintAssignCompleteRecipePacket::output,
		BlueprintAssignCompleteRecipePacket::new
	);

	@Override
	public void handle(ServerPlayer player) {
		if (player.containerMenu instanceof BlueprintMenu menu) {
			Container inventory = menu.ghostInventory;
			List<ItemStack> input = this.input();
			int size = Math.min(input.size(), 9);
			for (int i = 0; i < size; i++) {
				inventory.setItem(i, input.get(i));
			}
			inventory.setItem(9, this.output());
		}
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.BLUEPRINT_COMPLETE_RECIPE;
	}
}
