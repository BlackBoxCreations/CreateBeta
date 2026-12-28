package com.simibubi.create.content.equipment.zapper.terrainzapper;

import java.util.Locale;

import com.mojang.serialization.Codec;
import com.simibubi.create.foundation.codec.EnumCodecs;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.codecs.stream.CatnipStreamCodecBuilders;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

public enum PlacementOptions implements StringRepresentable {
	Merged, Attached, Inserted;

	public static final Codec<PlacementOptions> CODEC = EnumCodecs.caseInsensitive(PlacementOptions::values);
	public static final StreamCodec<ByteBuf, PlacementOptions> STREAM_CODEC = CatnipStreamCodecBuilders.ofEnum(
		PlacementOptions.class);

	public final String translationKey;

	PlacementOptions() {
		translationKey = name().toLowerCase(Locale.ROOT);
	}

	@Override
	public String getSerializedName() {
		return translationKey;
	}
}
