package com.simibubi.create.infrastructure.component;

import java.util.Locale;

import com.mojang.serialization.Codec;
import com.simibubi.create.foundation.codec.EnumCodecs;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.codecs.stream.CatnipStreamCodecBuilders;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

public enum ClipboardType implements StringRepresentable {
	EMPTY, WRITTEN, EDITING;

	public static final Codec<ClipboardType> CODEC = EnumCodecs.caseInsensitive(ClipboardType::values);
	public static final StreamCodec<ByteBuf, ClipboardType> STREAM_CODEC = CatnipStreamCodecBuilders.ofEnum(
		ClipboardType.class);

	@Override
	public String getSerializedName() {
		return name().toLowerCase(Locale.ROOT);
	}
}
