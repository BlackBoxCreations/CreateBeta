package com.simibubi.create.fabric;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import dev.engine_room.vanillin.Vanillin;
import dev.engine_room.vanillin.VanillinConfig;
import dev.engine_room.vanillin.VanillinXplat;
import dev.engine_room.vanillin.config.ModOverrides;
import dev.engine_room.vanillin.config.VisualOverride;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.metadata.CustomValue;
import net.fabricmc.loader.api.metadata.ModMetadata;

/**
 * Vanillin on Fabric. Mods ask for visual overrides under {@code custom."vanillin:overrides"} in their
 * {@code fabric.mod.json}.
 */
public class FabricVanillinXplat implements VanillinXplat {
	@Override
	public boolean isDevelopmentEnvironment() {
		return FabricLoader.getInstance().isDevelopmentEnvironment();
	}

	@Override
	public boolean isModLoaded(String modId) {
		return FabricLoader.getInstance().isModLoaded(modId);
	}

	@Override
	public ModOverrides modOverrides() {
		var blockEntities = new ArrayList<VisualOverride>();
		var entities = new ArrayList<VisualOverride>();

		for (ModContainer container : FabricLoader.getInstance().getAllMods()) {
			ModMetadata meta = container.getMetadata();
			var modid = meta.getId();

			if (meta.containsCustomValue(VanillinConfig.VANILLIN_OVERRIDES)) {
				CustomValue overridesValue = meta.getCustomValue(VanillinConfig.VANILLIN_OVERRIDES);

				if (overridesValue.getType() != CustomValue.CvType.OBJECT) {
					Vanillin.CONFIG_LOGGER.warn(
						"Mod '{}' attempted to override options with an invalid value, ignoring",
						modid
					);
					continue;
				}

				var overrides = overridesValue.getAsObject();

				readSection(blockEntities, modid, overrides, "block_entities", "block entity");
				readSection(entities, modid, overrides, "entities", "entity");
			}
		}

		return new ModOverrides(blockEntities, entities);
	}

	private static void readSection(
		List<VisualOverride> dst,
		String modid,
		CustomValue.CvObject overrides,
		String sectionName,
		String singular
	) {
		if (!overrides.containsKey(sectionName)) {
			return;
		}

		var section = overrides.get(sectionName);

		if (section.getType() != CustomValue.CvType.OBJECT) {
			Vanillin.CONFIG_LOGGER.warn(
				"Mod '{}' attempted to override {} with an invalid value, ignoring",
				modid,
				sectionName
			);
			return;
		}

		for (Map.Entry<String, CustomValue> entry : section.getAsObject()) {
			var value = entry.getValue();
			var key = entry.getKey();
			if (value.getType() != CustomValue.CvType.STRING) {
				Vanillin.CONFIG_LOGGER.warn(
					"Mod '{}' attempted to override {} '{}' with an invalid value, ignoring",
					modid,
					singular,
					key
				);
				continue;
			}

			VanillinConfig.addOverride(dst, modid, singular, key, value.getAsString());
		}
	}
}
