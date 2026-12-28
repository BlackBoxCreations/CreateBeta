package com.simibubi.create.content.kinetics.transmission.sequencer;

import java.util.Locale;

import com.mojang.serialization.Codec;
import com.simibubi.create.foundation.codec.EnumCodecs;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.codecs.stream.CatnipStreamCodecBuilders;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

public enum SequencerInstructions implements StringRepresentable {
	TURN_ANGLE, TURN_DISTANCE, DELAY, AWAIT, END;

	public static final Codec<SequencerInstructions> CODEC = EnumCodecs.caseInsensitive(SequencerInstructions::values);
	public static final StreamCodec<ByteBuf, SequencerInstructions> STREAM_CODEC = CatnipStreamCodecBuilders.ofEnum(
		SequencerInstructions.class);

	@Override
	public String getSerializedName() {
		return name().toLowerCase(Locale.ROOT);
	}

	public boolean needsPropagation() {
		return this == TURN_ANGLE || this == TURN_DISTANCE;
	}
}
