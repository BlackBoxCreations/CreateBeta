package net.createmod.catnip.config;

import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;

import org.jspecify.annotations.Nullable;

/**
 * All config files made with {@link Builder#create}, by the mod they belong to and their type. This is what the config
 * screens list, and what decides which settings a server sends to its players.
 */
public class ConfigRegistry {
	public static final String CLIENT = "client";
	public static final String COMMON = "common";
	public static final String SERVER = "server";

	private static final Map<String, Map<String, Builder>> CONFIGS = new ConcurrentHashMap<>();

	private ConfigRegistry() {
	}

	static void add(String modId, String type, Builder builder) {
		CONFIGS.computeIfAbsent(modId, $ -> new ConcurrentHashMap<>()).put(type, builder);
	}

	public static @Nullable Builder find(String modId, String type) {
		return CONFIGS.getOrDefault(modId, Map.of()).get(type);
	}

	/**
	 * The ids of all mods with at least one config file, sorted.
	 */
	public static Set<String> getModIds() {
		return new TreeSet<>(CONFIGS.keySet());
	}

	public static void forEach(String type, BiConsumer<String, Builder> consumer) {
		for (String modId : getModIds()) {
			Builder builder = find(modId, type);
			if (builder != null) {
				consumer.accept(modId, builder);
			}
		}
	}
}
