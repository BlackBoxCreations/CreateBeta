package com.simibubi.create;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;

import com.mojang.datafixers.DSL.TypeReference;
import com.mojang.serialization.Codec;
import com.simibubi.create.content.logistics.packagerLink.LogisticsNetworkSavedData;
import com.simibubi.create.content.trains.RailwaySavedData;
import com.simibubi.create.datafix.fixes.References;

import net.minecraft.resources.Identifier;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;


/**
 * Create's world saved data, each with the data fixer type that upgrades it between Minecraft versions.
 */
public class AllSavedDataType {
	private static final Map<SavedDataType<?>, TypeReference> FIXER_TYPES = new IdentityHashMap<>();

	public static final SavedDataType<LogisticsNetworkSavedData> LOGISTICS = register(
		"logistics",
		LogisticsNetworkSavedData::new,
		LogisticsNetworkSavedData.CODEC,
		References.LOGISTICS
	);
	public static final SavedDataType<RailwaySavedData> TRACKS = register(
		"tracks",
		RailwaySavedData::new,
		RailwaySavedData.CODEC,
		References.TRACKS
	);

	private static <T extends SavedData> SavedDataType<T> register(
		String name,
		Supplier<T> constructor,
		Codec<T> codec,
		TypeReference fixerType
	) {
		return register(Identifier.fromNamespaceAndPath(Create.ID, name), constructor, codec, fixerType);
	}

	/**
	 * Makes a saved data type that vanilla doesn't data fix itself, upgraded through {@code fixerType} instead.
	 */
	public static <T extends SavedData> SavedDataType<T> register(
		Identifier id,
		Supplier<T> constructor,
		Codec<T> codec,
		TypeReference fixerType
	) {
		SavedDataType<T> type = new SavedDataType<>(id, constructor, codec, null);
		FIXER_TYPES.put(type, fixerType);
		return type;
	}

	public static @Nullable TypeReference fixerType(SavedDataType<?> type) {
		return FIXER_TYPES.get(type);
	}

	public static void register() {
	}
}
