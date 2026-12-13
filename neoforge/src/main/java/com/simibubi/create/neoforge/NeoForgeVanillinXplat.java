package com.simibubi.create.neoforge;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import com.electronwill.nightconfig.core.UnmodifiableConfig;

import dev.engine_room.vanillin.Vanillin;
import dev.engine_room.vanillin.VanillinConfig;
import dev.engine_room.vanillin.VanillinXplat;
import dev.engine_room.vanillin.config.ModOverrides;
import dev.engine_room.vanillin.config.VisualOverride;

import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.neoforgespi.language.IModInfo;

/**
 * Vanillin on NeoForge. Other mods ask for visual overrides under {@code vanillin:overrides} in the
 * {@code modproperties} of their {@code neoforge.mods.toml}.
 */
public class NeoForgeVanillinXplat implements VanillinXplat {
	@Override
	public boolean isDevelopmentEnvironment() {
		return !FMLLoader.getCurrent().isProduction();
	}

	@Override
	public boolean isModLoaded(String modId) {
		return ModList.get().isLoaded(modId);
	}

	@Override
	public ModOverrides modOverrides() {
		List<VisualOverride> blockEntities = new ArrayList<>();
		List<VisualOverride> entities = new ArrayList<>();
		for (IModInfo mod : ModList.get().getMods()) {
			Object value = mod.getModProperties().get(VanillinConfig.VANILLIN_OVERRIDES);
			if (value == null) {
				continue;
			}
			String modId = mod.getModId();
			Map<?, ?> overrides = asMap(value);
			if (overrides == null) {
				Vanillin.CONFIG_LOGGER.warn("Mod '{}' attempted to override options with an invalid value, ignoring", modId);
				continue;
			}
			readSection(blockEntities, modId, overrides, "block_entities", "block entity");
			readSection(entities, modId, overrides, "entities", "entity");
		}
		return new ModOverrides(blockEntities, entities);
	}

	private static void readSection(
		List<VisualOverride> dst,
		String modId,
		Map<?, ?> overrides,
		String sectionName,
		String singular
	) {
		Object section = overrides.get(sectionName);
		if (section == null) {
			return;
		}
		Map<?, ?> entries = asMap(section);
		if (entries == null) {
			Vanillin.CONFIG_LOGGER.warn(
				"Mod '{}' attempted to override {} with an invalid value, ignoring",
				modId,
				sectionName
			);
			return;
		}
		for (Map.Entry<?, ?> entry : entries.entrySet()) {
			String key = String.valueOf(entry.getKey());
			if (!(entry.getValue() instanceof String value)) {
				Vanillin.CONFIG_LOGGER.warn(
					"Mod '{}' attempted to override {} '{}' with an invalid value, ignoring",
					modId,
					singular,
					key
				);
				continue;
			}
			VanillinConfig.addOverride(dst, modId, singular, key, value);
		}
	}

	/**
	 * FML turns the top {@code modproperties} table into a map, but tables inside it stay as config objects.
	 */
	private static @Nullable Map<?, ?> asMap(Object value) {
		if (value instanceof Map<?, ?> map) {
			return map;
		}
		if (value instanceof UnmodifiableConfig config) {
			return config.valueMap();
		}
		return null;
	}
}
