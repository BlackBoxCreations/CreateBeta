package com.simibubi.create.foundation.codec;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;

public final class EnumCodecs {
	/**
	 * A direction by name in any case or by its 3D data value, the way older versions saved most of them.
	 * Writes the name. Kept here, free of other Create classes, so any codec can use it during class init.
	 */
	public static final Codec<Direction> LENIENT_DIRECTION = Codec.withAlternative(
		caseInsensitive(Direction::values),
		Codec.INT.xmap(Direction::from3DDataValue, Direction::get3DDataValue)
	);

	private EnumCodecs() {
	}

	/**
	 * Reads an enum by name in any case, so worlds and schematics from older versions (which saved
	 * {@code "TURN_DISTANCE"}) load next to our own lowercase {@code "turn_distance"}. Always writes the
	 * serialized name.
	 */
	public static <E extends Enum<E> & StringRepresentable> Codec<E> caseInsensitive(Supplier<E[]> values) {
		Map<String, E> byName = new HashMap<>();
		for (E value : values.get()) {
			byName.put(value.name().toLowerCase(Locale.ROOT), value);
			byName.put(value.getSerializedName().toLowerCase(Locale.ROOT), value);
		}
		return Codec.STRING.comapFlatMap(
			name -> {
				E value = byName.get(name.toLowerCase(Locale.ROOT));
				return value != null ? DataResult.success(value) : DataResult.error(() -> "Unknown element name:" + name);
			}, StringRepresentable::getSerializedName
		);
	}
}
