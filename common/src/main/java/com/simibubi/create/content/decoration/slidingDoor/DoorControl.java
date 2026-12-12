package com.simibubi.create.content.decoration.slidingDoor;

import java.util.Locale;

import com.mojang.serialization.Codec;
import com.simibubi.create.foundation.codec.EnumCodecs;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.codecs.stream.CatnipStreamCodecBuilders;
import net.minecraft.core.Direction;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

public enum DoorControl implements StringRepresentable {

	ALL, NORTH, EAST, SOUTH, WEST, NONE;

	public static final Codec<DoorControl> CODEC = EnumCodecs.caseInsensitive(DoorControl::values);
	public static final StreamCodec<ByteBuf, DoorControl> STREAM_CODEC = CatnipStreamCodecBuilders.ofEnum(DoorControl.class);

	@Override
	public String getSerializedName() {
		return name().toLowerCase(Locale.ROOT);
	}

	public boolean matches(Direction doorDirection) {
		return switch (this) {
			case ALL -> true;
			case NORTH -> doorDirection == Direction.NORTH;
			case EAST -> doorDirection == Direction.EAST;
			case SOUTH -> doorDirection == Direction.SOUTH;
			case WEST -> doorDirection == Direction.WEST;
			default -> false;
		};
	}
}
