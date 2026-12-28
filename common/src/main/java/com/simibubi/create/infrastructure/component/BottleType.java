package com.simibubi.create.infrastructure.component;

import java.util.Locale;

import com.mojang.serialization.Codec;
import com.simibubi.create.foundation.codec.EnumCodecs;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.codecs.stream.CatnipStreamCodecBuilders;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

public enum BottleType implements StringRepresentable {
	REGULAR, SPLASH, LINGERING;

	public static final Codec<BottleType> CODEC = EnumCodecs.caseInsensitive(BottleType::values);
	public static final StreamCodec<ByteBuf, BottleType> STREAM_CODEC = CatnipStreamCodecBuilders.ofEnum(BottleType.class);

	@Override
	public String getSerializedName() {
		return name().toLowerCase(Locale.ROOT);
	}
}