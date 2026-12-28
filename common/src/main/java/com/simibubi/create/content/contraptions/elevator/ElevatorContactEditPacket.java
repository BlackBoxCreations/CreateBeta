package com.simibubi.create.content.contraptions.elevator;

import com.simibubi.create.AllPackets;
import com.simibubi.create.content.decoration.slidingDoor.DoorControl;
import com.simibubi.create.foundation.networking.BlockEntityConfigurationPacket;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;

public class ElevatorContactEditPacket extends BlockEntityConfigurationPacket<ElevatorContactBlockEntity> {
	public static final StreamCodec<ByteBuf, ElevatorContactEditPacket> STREAM_CODEC = StreamCodec.composite(
		BlockPos.STREAM_CODEC,
		ElevatorContactEditPacket::pos,
		ByteBufCodecs.stringUtf8(4),
		ElevatorContactEditPacket::shortName,
		ByteBufCodecs.stringUtf8(90),
		ElevatorContactEditPacket::longName,
		DoorControl.STREAM_CODEC,
		ElevatorContactEditPacket::doorControl,
		ElevatorContactEditPacket::new
	);

	private final String shortName;
	private final String longName;
	private final DoorControl doorControl;

	public ElevatorContactEditPacket(BlockPos pos, String shortName, String longName, DoorControl doorControl) {
		super(pos);
		this.shortName = shortName;
		this.longName = longName;
		this.doorControl = doorControl;
	}

	public String shortName() {
		return shortName;
	}

	public String longName() {
		return longName;
	}

	public DoorControl doorControl() {
		return doorControl;
	}

	@Override
	protected void applySettings(ServerPlayer player, ElevatorContactBlockEntity be) {
		be.updateName(this.shortName(), this.longName());
		be.doorControls.set(this.doorControl());
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.CONFIGURE_ELEVATOR_CONTACT;
	}
}
