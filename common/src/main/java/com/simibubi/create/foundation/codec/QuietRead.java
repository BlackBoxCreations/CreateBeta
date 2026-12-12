package com.simibubi.create.foundation.codec;

import java.util.Optional;

import com.mojang.serialization.Codec;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.ValueInput;

/**
 * Reads a field without reporting a problem when it has another shape. {@link ValueInput} logs every mismatch, so
 * trying the current format first and Create 6's old one second would log an error for each old block entity.
 */
public final class QuietRead {
	private QuietRead() {
	}

	/**
	 * The field decoded with {@code codec}, or empty when it's missing or doesn't fit.
	 */
	public static <T> Optional<T> read(ValueInput view, String key, Codec<T> codec) {
		return view.read(key, Codec.PASSTHROUGH).flatMap(value -> codec.parse(value).result());
	}

	/**
	 * The field as a child input, or empty when it's missing or isn't a compound.
	 */
	public static Optional<ValueInput> child(ValueInput view, String key) {
		boolean compound = view.read(key, Codec.PASSTHROUGH).map(value -> value.getValue() instanceof CompoundTag)
			.orElse(false);
		return compound ? view.child(key) : Optional.empty();
	}
}
