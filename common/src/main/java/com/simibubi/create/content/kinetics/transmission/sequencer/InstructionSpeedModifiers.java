package com.simibubi.create.content.kinetics.transmission.sequencer;

import java.util.Arrays;
import java.util.Locale;

import com.mojang.serialization.Codec;
import com.simibubi.create.foundation.codec.EnumCodecs;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.codecs.stream.CatnipStreamCodecBuilders;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

public enum InstructionSpeedModifiers implements StringRepresentable {
	FORWARD_FAST(2), FORWARD(1), BACK(-1), BACK_FAST(-2);

	public static final Codec<InstructionSpeedModifiers> CODEC = EnumCodecs.caseInsensitive(InstructionSpeedModifiers::values);
	public static final StreamCodec<ByteBuf, InstructionSpeedModifiers> STREAM_CODEC = CatnipStreamCodecBuilders.ofEnum(
		InstructionSpeedModifiers.class);

	public final int value;

	InstructionSpeedModifiers(int modifier) {
		value = modifier;
	}

	@Override
	public String getSerializedName() {
		return name().toLowerCase(Locale.ROOT);
	}

	public static InstructionSpeedModifiers getByModifier(int modifier) {
		return Arrays.stream(values()).filter(speedModifier -> speedModifier.value == modifier).findAny()
			.orElse(FORWARD);
	}
}