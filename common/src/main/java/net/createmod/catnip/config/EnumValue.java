package net.createmod.catnip.config;

import java.util.Arrays;
import java.util.stream.Collectors;

import com.google.gson.JsonObject;

public class EnumValue<T extends Enum<T>> extends ConfigValue<T> {
	EnumValue(Builder builder, JsonObject parent, String name, T def) {
		super(
			builder.comment("Allowed Values: " + Arrays.stream(def.getDeclaringClass().getEnumConstants())
				.map(Enum::name).collect(Collectors.joining(", "))), parent, name, def
		);
	}
}
