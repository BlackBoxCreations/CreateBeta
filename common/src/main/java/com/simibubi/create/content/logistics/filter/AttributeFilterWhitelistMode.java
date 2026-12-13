package com.simibubi.create.content.logistics.filter;

import java.util.Locale;

import com.mojang.serialization.Codec;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.codecs.stream.CatnipStreamCodecBuilders;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

public enum AttributeFilterWhitelistMode implements StringRepresentable {
	WHITELIST_DISJ, WHITELIST_CONJ, BLACKLIST;

	public static final Codec<AttributeFilterWhitelistMode> CODEC = StringRepresentable.fromEnum(
		AttributeFilterWhitelistMode::values);
	public static final StreamCodec<ByteBuf, AttributeFilterWhitelistMode> STREAM_CODEC = CatnipStreamCodecBuilders.ofEnum(
		AttributeFilterWhitelistMode.class);

	@Override
	public String getSerializedName() {
		return name().toLowerCase(Locale.ROOT);
	}
}
