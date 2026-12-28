package com.simibubi.create.content.logistics.factoryBoard;

import com.simibubi.create.AllPackets;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelPosition;
import com.simibubi.create.foundation.networking.BlockEntityConfigurationPacket;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;

public class FactoryPanelConnectionPacket extends BlockEntityConfigurationPacket<FactoryPanelBlockEntity> {
	public static final StreamCodec<ByteBuf, FactoryPanelConnectionPacket> STREAM_CODEC = StreamCodec.composite(
		FactoryPanelPosition.PACKET_CODEC,
		FactoryPanelConnectionPacket::fromPos,
		FactoryPanelPosition.PACKET_CODEC,
		FactoryPanelConnectionPacket::toPos,
		ByteBufCodecs.BOOL,
		FactoryPanelConnectionPacket::relocate,
		FactoryPanelConnectionPacket::new
	);

	private final FactoryPanelPosition fromPos;
	private final FactoryPanelPosition toPos;
	private final boolean relocate;

	public FactoryPanelConnectionPacket(FactoryPanelPosition fromPos, FactoryPanelPosition toPos, boolean relocate) {
		super(toPos.pos());
		this.fromPos = fromPos;
		this.toPos = toPos;
		this.relocate = relocate;
	}

	public FactoryPanelPosition fromPos() {
		return fromPos;
	}

	public FactoryPanelPosition toPos() {
		return toPos;
	}

	public boolean relocate() {
		return relocate;
	}

	@Override
	protected int maxRange() {
		return 40;
	}

	@Override
	protected void applySettings(ServerPlayer player, FactoryPanelBlockEntity be) {
		ServerFactoryPanelBehaviour behaviour = ServerFactoryPanelBehaviour.at(
			be.getLevel(),
			this.toPos()
		);
		if (behaviour != null) {
			if (this.relocate()) {
				behaviour.moveTo(this.fromPos(), player);
			} else {
				behaviour.addConnection(this.fromPos());
			}
		}
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.CONNECT_FACTORY_PANEL;
	}
}
