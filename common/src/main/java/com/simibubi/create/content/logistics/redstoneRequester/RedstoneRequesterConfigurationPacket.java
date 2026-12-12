package com.simibubi.create.content.logistics.redstoneRequester;

import java.util.List;

import com.simibubi.create.AllPackets;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;
import com.simibubi.create.foundation.networking.BlockEntityConfigurationPacket;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.codecs.stream.CatnipStreamCodecBuilders;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class RedstoneRequesterConfigurationPacket extends BlockEntityConfigurationPacket<RedstoneRequesterBlockEntity> {
	public static final StreamCodec<ByteBuf, RedstoneRequesterConfigurationPacket> STREAM_CODEC = StreamCodec.composite(
		BlockPos.STREAM_CODEC,
		RedstoneRequesterConfigurationPacket::pos,
		ByteBufCodecs.STRING_UTF8,
		RedstoneRequesterConfigurationPacket::address,
		ByteBufCodecs.BOOL,
		RedstoneRequesterConfigurationPacket::allowPartial,
		CatnipStreamCodecBuilders.list(ByteBufCodecs.INT),
		RedstoneRequesterConfigurationPacket::amounts,
		RedstoneRequesterConfigurationPacket::new
	);

	private final String address;
	private final boolean allowPartial;
	private final List<Integer> amounts;

	public RedstoneRequesterConfigurationPacket(BlockPos pos, String address, boolean allowPartial, List<Integer> amounts) {
		super(pos);
		this.address = address;
		this.allowPartial = allowPartial;
		this.amounts = amounts;
	}

	public String address() {
		return address;
	}

	public boolean allowPartial() {
		return allowPartial;
	}

	public List<Integer> amounts() {
		return amounts;
	}

	@Override
	protected void applySettings(ServerPlayer player, RedstoneRequesterBlockEntity be) {
		be.encodedTargetAdress = this.address();
		List<BigItemStack> stacks = be.encodedRequest.stacks();
		List<Integer> amounts = this.amounts();
		for (int i = 0; i < stacks.size() && i < amounts.size(); i++) {
			ItemStack stack = stacks.get(i).stack;
			if (!stack.isEmpty()) {
				stacks.set(i, new BigItemStack(stack, Math.max(1, amounts.get(i))));
			}
		}
		if (!be.encodedRequest.orderedStacksMatchOrderedRecipes()) {
			be.encodedRequest = PackageOrderWithCrafts.simple(be.encodedRequest.stacks());
		}
		be.allowPartialRequests = this.allowPartial();
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.CONFIGURE_REDSTONE_REQUESTER;
	}
}
