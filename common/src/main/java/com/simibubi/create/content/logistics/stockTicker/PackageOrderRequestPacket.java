package com.simibubi.create.content.logistics.stockTicker;

import com.simibubi.create.AllPackets;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour.RequestType;
import com.simibubi.create.content.logistics.packagerLink.WiFiEffectPacket;
import com.simibubi.create.content.logistics.redstoneRequester.RedstoneRequesterBlock;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;
import com.simibubi.create.foundation.advancement.AllAdvancements;
import com.simibubi.create.foundation.networking.BlockEntityConfigurationPacket;

import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public class PackageOrderRequestPacket extends BlockEntityConfigurationPacket<StockTickerBlockEntity> {
	public static final StreamCodec<RegistryFriendlyByteBuf, PackageOrderRequestPacket> STREAM_CODEC = StreamCodec.composite(
		BlockPos.STREAM_CODEC,
		PackageOrderRequestPacket::pos,
		PackageOrderWithCrafts.STREAM_CODEC,
		PackageOrderRequestPacket::order,
		ByteBufCodecs.STRING_UTF8,
		PackageOrderRequestPacket::address,
		ByteBufCodecs.BOOL,
		PackageOrderRequestPacket::encodeRequester,
		PackageOrderRequestPacket::new
	);

	private final PackageOrderWithCrafts order;
	private final String address;
	private final boolean encodeRequester;

	public PackageOrderRequestPacket(BlockPos pos, PackageOrderWithCrafts order, String address, boolean encodeRequester) {
		super(pos);
		this.order = order;
		this.address = address;
		this.encodeRequester = encodeRequester;
	}

	public PackageOrderWithCrafts order() {
		return order;
	}

	public String address() {
		return address;
	}

	public boolean encodeRequester() {
		return encodeRequester;
	}

	@Override
	protected void applySettings(ServerPlayer player, StockTickerBlockEntity be) {
		ServerLevel world = player.level();
		PackageOrderWithCrafts order = this.order();
		if (order.stacks().stream().anyMatch(stack -> stack.count <= 0)) {
			return;
		}
		if (this.encodeRequester()) {
			if (!order.isEmpty()) {
				AllSoundEvents.CONFIRM.playOnServer(world, pos);
			}
			player.closeContainer();
			RedstoneRequesterBlock.programRequester(player, be, order, this.address());
			return;
		}

		if (!order.isEmpty()) {
			AllSoundEvents.STOCK_TICKER_REQUEST.playOnServer(world, pos);
			AllAdvancements.STOCK_TICKER.trigger(player);
			CatnipServices.NETWORK.sendToClientsAround(world, pos, 32, new WiFiEffectPacket(pos));
		}

		be.broadcastPackageRequest(RequestType.PLAYER, order, null, this.address());
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.LOGISTICS_PACKAGE_REQUEST;
	}
}
