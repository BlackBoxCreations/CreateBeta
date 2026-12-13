package com.simibubi.create.infrastructure.packet.c2s;

import com.simibubi.create.AllPackets;
import com.simibubi.create.content.redstone.link.ServerLinkBehaviour;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.networking.BlockEntityConfigurationPacket;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.codecs.stream.CatnipStreamCodecs;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;

public class LinkSettingsPacket extends BlockEntityConfigurationPacket<SmartBlockEntity> {
	public static final StreamCodec<ByteBuf, LinkSettingsPacket> STREAM_CODEC = StreamCodec.composite(
		BlockPos.STREAM_CODEC,
		LinkSettingsPacket::pos,
		ByteBufCodecs.BOOL,
		LinkSettingsPacket::first,
		CatnipStreamCodecs.HAND,
		LinkSettingsPacket::hand,
		LinkSettingsPacket::new
	);

	private final boolean first;
	private final InteractionHand hand;

	public LinkSettingsPacket(BlockPos pos, boolean first, InteractionHand hand) {
		super(pos);
		this.first = first;
		this.hand = hand;
	}

	public boolean first() {
		return first;
	}

	public InteractionHand hand() {
		return hand;
	}

	@Override
	protected void applySettings(ServerPlayer player, SmartBlockEntity be) {
		ServerLinkBehaviour behaviour = be.getBehaviour(ServerLinkBehaviour.TYPE);
		if (behaviour != null) {
			behaviour.setFrequency(this.first(), player.getItemInHand(this.hand()));
			return;
		}
	
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.LINK_SETTINGS;
	}
}
