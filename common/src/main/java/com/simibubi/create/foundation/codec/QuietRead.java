package com.simibubi.create.foundation.codec;

import java.util.Optional;

import com.mojang.serialization.Codec;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.ValueInput;

public final class QuietRead {
	private QuietRead() {
	}

	public static <T> Optional<T> read(ValueInput view, String key, Codec<T> codec) {
		return view.read(key, Codec.PASSTHROUGH).flatMap(value -> codec.parse(value).result());
	}

	public static Optional<ValueInput> child(ValueInput view, String key) {
		boolean compound = view.read(key, Codec.PASSTHROUGH).map(value -> value.getValue() instanceof CompoundTag)
			.orElse(false);
		return compound ? view.child(key) : Optional.empty();
	}
}
