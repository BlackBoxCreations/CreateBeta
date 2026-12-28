package com.simibubi.create.api.contraption;

import java.util.function.Supplier;

import com.mojang.serialization.Codec;
import com.simibubi.create.api.registry.CreateBuiltInRegistries;
import com.simibubi.create.content.contraptions.Contraption;

import net.minecraft.core.Holder;
import net.minecraft.tags.TagKey;

public final class ContraptionType {
	public static final Codec<ContraptionType> CODEC = CreateBuiltInRegistries.CONTRAPTION_TYPE.byNameCodec();
	public final Supplier<? extends Contraption> factory;
	public final Holder.Reference<ContraptionType> holder = CreateBuiltInRegistries.CONTRAPTION_TYPE.createIntrusiveHolder(this);

	public ContraptionType(Supplier<? extends Contraption> factory) {
		this.factory = factory;
	}

	public boolean is(TagKey<ContraptionType> tag) {
		return holder.is(tag);
	}
}
