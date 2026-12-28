package com.simibubi.create.content.logistics.filter;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllPackets;
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttribute;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.codecs.stream.CatnipStreamCodecBuilders;
import net.createmod.catnip.net.base.ServerboundPacketPayload;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public record FilterScreenPacket(Option option,
								 @Nullable CompoundTag data) implements ServerboundPacketPayload {
	@SuppressWarnings("DataFlowIssue")
	public static final StreamCodec<RegistryFriendlyByteBuf, FilterScreenPacket> STREAM_CODEC = StreamCodec.composite(
		Option.STREAM_CODEC,
		FilterScreenPacket::option,
		CatnipStreamCodecBuilders.nullable(ByteBufCodecs.COMPOUND_TAG),
		FilterScreenPacket::data,
		FilterScreenPacket::new
	);

	public FilterScreenPacket(Option option) {
		this(option, null);
	}

	@Override
	public void handle(ServerPlayer player) {
		CompoundTag tag = this.data() == null ? new CompoundTag() : this.data();
		FilterScreenPacket.Option option = this.option();

		if (player.containerMenu instanceof FilterMenu c) {
			if (option == FilterScreenPacket.Option.WHITELIST) {
				c.blacklist = false;
			}
			if (option == FilterScreenPacket.Option.BLACKLIST) {
				c.blacklist = true;
			}
			if (option == FilterScreenPacket.Option.RESPECT_DATA) {
				c.respectNBT = true;
			}
			if (option == FilterScreenPacket.Option.IGNORE_DATA) {
				c.respectNBT = false;
			}
			int slot = tag.getIntOr("Slot", 0);
			if (option == FilterScreenPacket.Option.UPDATE_FILTER_ITEM && slot >= 0 && slot < c.ghostInventory.getContainerSize()) {
				c.ghostInventory.setItem(slot, tag.read("Item", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY));
			}
		} else if (player.containerMenu instanceof AttributeFilterMenu c) {
			if (option == FilterScreenPacket.Option.WHITELIST) {
				c.whitelistMode = AttributeFilterWhitelistMode.WHITELIST_DISJ;
			}
			if (option == FilterScreenPacket.Option.WHITELIST2) {
				c.whitelistMode = AttributeFilterWhitelistMode.WHITELIST_CONJ;
			}
			if (option == FilterScreenPacket.Option.BLACKLIST) {
				c.whitelistMode = AttributeFilterWhitelistMode.BLACKLIST;
			}
			if (option == FilterScreenPacket.Option.ADD_TAG) {
				c.appendSelectedAttribute(ItemAttribute.loadStatic(this.data(), player.registryAccess()), false);
			}
			if (option == FilterScreenPacket.Option.ADD_INVERTED_TAG) {
				c.appendSelectedAttribute(ItemAttribute.loadStatic(this.data(), player.registryAccess()), true);
			}
		} else if (player.containerMenu instanceof PackageFilterMenu c) {
			if (option == FilterScreenPacket.Option.UPDATE_ADDRESS) {
				c.address = tag.getStringOr("Address", "");
			}
		}
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.CONFIGURE_FILTER;
	}

	public enum Option {
		WHITELIST,
		WHITELIST2,
		BLACKLIST,
		RESPECT_DATA,
		IGNORE_DATA,
		UPDATE_FILTER_ITEM,
		ADD_TAG,
		ADD_INVERTED_TAG,
		UPDATE_ADDRESS;

		public static final StreamCodec<ByteBuf, Option> STREAM_CODEC = CatnipStreamCodecBuilders.ofEnum(Option.class);
	}
}
