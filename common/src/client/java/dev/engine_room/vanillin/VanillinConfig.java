package dev.engine_room.vanillin;

import static dev.engine_room.vanillin.Vanillin.MOD_ID;

import java.util.List;
import java.util.Map;

import dev.engine_room.vanillin.config.CClient;
import dev.engine_room.vanillin.config.Configurator;
import dev.engine_room.vanillin.config.ModOverrides;
import dev.engine_room.vanillin.config.VisualConfigValue;
import dev.engine_room.vanillin.config.VisualOverride;
import dev.engine_room.vanillin.config.VisualOverrideValue;
import net.createmod.catnip.config.Builder;
import net.createmod.catnip.config.ConfigBase;


public class VanillinConfig {
	/**
	 * The metadata key under which other mods ask for visual overrides.
	 */
	public static final String VANILLIN_OVERRIDES = "vanillin:overrides";
	private static ModOverrides overrides;
	private static CClient client;

	/**
	 * Reads one override another mod asked for and keeps it if the value makes sense.
	 *
	 * @param singular what is being overridden, for the warning, such as "block entity"
	 */
	public static void addOverride(
		List<VisualOverride> dst,
		String modid,
		String singular,
		String key,
		String valueString
	) {
		var parsed = VisualOverrideValue.parse(valueString);

		if (parsed == null) {
			Vanillin.CONFIG_LOGGER.warn(
				"Mod '{}' attempted to override {} '{}' with an invalid value '{}', ignoring",
				modid,
				singular,
				key,
				valueString
			);
			return;
		}

		dst.add(new VisualOverride(key, modid, parsed));
	}

	public static CClient client() {
		return client;
	}

	public static ModOverrides overrides() {
		return overrides;
	}

	public static void register() {
		client = Builder.create(CClient::new, MOD_ID, "client", true);
		overrides = VanillinXplat.INSTANCE.modOverrides();
	}

	public static void apply(Configurator configurator) {
		var blockEntities = client.blockEntities;
		var blockEntityOverrides = overrides.blockEntities();
		for (Configurator.ConfiguredVisual configured : configurator.blockEntities.values()) {
			apply(configured, blockEntities, blockEntityOverrides);
		}

		var entities = client.entities;
		var entityOverrides = overrides.entities();
		for (Configurator.ConfiguredVisual configured : configurator.entities.values()) {
			apply(configured, entities, entityOverrides);
		}
	}

	private static void apply(
		Configurator.ConfiguredVisual configured,
		Map<String, ConfigBase.ConfigEnum<VisualConfigValue>> config,
		Map<String, List<VisualOverride>> overrides
	) {
		String key = configured.configKey();
		VisualConfigValue enabled = config.get(key).get();
		configured.set(enabled, overrides.get(key));
	}
}
