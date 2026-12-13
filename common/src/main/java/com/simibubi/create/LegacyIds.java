package com.simibubi.create;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

/**
 * Ids that older versions of Create saved under another name, mapped to what is registered now.
 * Only consulted for ids the registry doesn't know, so current saves never touch it.
 */
public final class LegacyIds {
	private static final Map<ResourceKey<? extends Registry<?>>, Map<Identifier, Identifier>> ALIASES = build();

	private LegacyIds() {
	}

	public static Map<ResourceKey<? extends Registry<?>>, Map<Identifier, Identifier>> all() {
		return ALIASES;
	}

	public static Map<Identifier, Identifier> of(ResourceKey<? extends Registry<?>> registry) {
		return ALIASES.getOrDefault(registry, Map.of());
	}

	private static Map<ResourceKey<? extends Registry<?>>, Map<Identifier, Identifier>> build() {
		Map<String, Identifier> blocksAndItems = new HashMap<>();
		blockAndItemRenames(blocksAndItems);
		Map<Identifier, Identifier> blocks = create(blocksAndItems);
		Map<Identifier, Identifier> items = create(blocksAndItems);
		items.put(create("copper_nugget"), vanilla("copper_nugget"));
		items.put(create("copper_backtank_placeable"), create("copper_backtank"));
		items.put(create("netherite_backtank_placeable"), create("netherite_backtank"));

		Map<Identifier, Identifier> blockEntities = new HashMap<>();
		blockEntities.put(create("simple_kinetic"), create("bracketed_kinetic"));
		blockEntities.put(create("copper_backtank"), create("backtank"));
		blockEntities.put(create("adjustable_pulley"), create("adjustable_chain_gearshift"));

		Map<Identifier, Identifier> fluids = new HashMap<>();
		fluids.put(vanilla("milk"), create("milk"));
		fluids.put(vanilla("flowing_milk"), create("milk"));
		for (String name : List.of("potion", "tea", "milk", "honey", "chocolate")) {
			fluids.put(create("flowing_" + name), create(name));
		}

		return Map.of(
			Registries.BLOCK, Map.copyOf(blocks),
			Registries.ITEM, Map.copyOf(items),
			Registries.BLOCK_ENTITY_TYPE, Map.copyOf(blockEntities),
			Registries.FLUID, Map.copyOf(fluids)
		);
	}

	private static Map<Identifier, Identifier> create(Map<String, Identifier> table) {
		Map<Identifier, Identifier> map = new HashMap<>();
		table.forEach((from, to) -> map.put(create(from), to));
		return map;
	}

	private static Identifier create(String path) {
		return Identifier.fromNamespaceAndPath(Create.ID, path);
	}

	private static Identifier vanilla(String path) {
		return Identifier.withDefaultNamespace(path);
	}

	private static void blockAndItemRenames(Map<String, Identifier> map) {
		String[][] renames = {
			{"toggle_latch", "powered_toggle_latch"}, {"encased_shaft", "andesite_encased_shaft"},
			{"encased_belt", "encased_chain_drive"}, {"adjustable_pulley", "adjustable_chain_gearshift"},
			{"stockswitch", "threshold_switch"}, {"redstone_latch", "powered_latch"}, {"contact", "redstone_contact"},
			{"belt_funnel", "brass_belt_funnel"}, {"entity_detector", "smart_observer"}, {"saw", "mechanical_saw"},
			{"flexpulsepeater", "pulse_repeater"}, {"stress_gauge", "stressometer"},
			{"harvester", "mechanical_harvester"}, {"plough", "mechanical_plough"}, {"drill", "mechanical_drill"},
			{"flexpeater", "pulse_extender"}, {"rotation_chassis", "radial_chassis"}, {"belt_tunnel", "brass_tunnel"},
			{"redstone_bridge", "redstone_link"}, {"speed_gauge", "speedometer"},
			{"translation_chassis", "linear_chassis"}, {"translation_chassis_secondary", "secondary_linear_chassis"},
			{"piston_pole", "piston_extension_pole"}, {"adjustable_pulse_repeater", "pulse_repeater"},
			{"adjustable_repeater", "pulse_repeater"},
			{"acacia_glass", "acacia_window"}, {"acacia_glass_pane", "acacia_window_pane"},
			{"birch_glass", "birch_window"}, {"birch_glass_pane", "birch_window_pane"},
			{"dark_oak_glass", "dark_oak_window"}, {"dark_oak_glass_pane", "dark_oak_window_pane"},
			{"jungle_glass", "jungle_window"}, {"jungle_glass_pane", "jungle_window_pane"},
			{"oak_glass", "oak_window"}, {"oak_glass_pane", "oak_window_pane"},
			{"iron_glass", "ornate_iron_window"}, {"iron_glass_pane", "ornate_iron_window_pane"},
			{"spruce_glass", "spruce_window"}, {"spruce_glass_pane", "spruce_window_pane"},
			{"limestone_stairs", "cut_limestone_stairs"}, {"weathered_limestone_layers", "layered_tuff"},
			{"indented_gabbro_slab", "polished_cut_dripstone_slab"}, {"andesite_layers", "layered_andesite"},
			{"scoria_layers", "layered_scoria"}, {"dark_scoria_tiles_stairs", "cut_scorchia_brick_stairs"},
			{"dolomite_stairs", "polished_cut_calcite_stairs"}, {"paved_gabbro_bricks", "cut_dripstone_bricks"},
			{"slightly_mossy_gabbro_bricks", "cut_dripstone_bricks"}, {"limestone_wall", "polished_cut_limestone_wall"},
			{"dark_scoria_tiles", "cut_scorchia_bricks"}, {"dark_scoria_tiles_slab", "cut_scorchia_brick_slab"},
			{"weathered_limestone_stairs", "polished_cut_tuff_stairs"}, {"limestone_slab", "polished_cut_limestone_slab"},
			{"scoria_slab", "polished_cut_scoria_slab"}, {"dolomite_wall", "polished_cut_calcite_wall"},
			{"gabbro_layers", "layered_dripstone"}, {"scoria_wall", "polished_cut_scoria_wall"},
			{"gabbro_slab", "polished_cut_dripstone_slab"}, {"dolomite_slab", "polished_cut_calcite_slab"},
			{"mossy_gabbro_bricks", "cut_dripstone_bricks"}, {"paved_gabbro_bricks_slab", "cut_dripstone_brick_slab"},
			{"gabbro_wall", "cut_gabbro_wall"}, {"granite_layers", "layered_granite"},
			{"indented_gabbro", "polished_cut_dripstone"}, {"scoria_stairs", "polished_cut_scoria_stairs"},
			{"weathered_limestone_wall", "polished_cut_tuff_wall"}, {"diorite_layers", "layered_diorite"},
			{"weathered_limestone_slab", "polished_cut_tuff_slab"}, {"gabbro_stairs", "polished_cut_dripstone_stairs"},
			{"limestone_layers", "layered_limestone"}, {"dark_scoria", "scorchia"}
		};
		for (String[] rename : renames) {
			map.put(rename[0], create(rename[1]));
		}
		map.put("copper_block", vanilla("copper_block"));
		map.put("copper_ore", vanilla("copper_ore"));
		map.put("gabbro", vanilla("dripstone_block"));
		map.put("dolomite", vanilla("calcite"));
		map.put("weathered_limestone", vanilla("tuff"));
		map.put("gabbro_cobblestone", vanilla("dripstone_block"));
		map.put("andesite_cobblestone", vanilla("andesite"));
		map.put("diorite_cobblestone", vanilla("diorite"));
		map.put("granite_cobblestone", vanilla("granite"));

		palette(map, "andesite", "andesite", true);
		palette(map, "diorite", "diorite", true);
		palette(map, "granite", "granite", true);
		palette(map, "limestone", "limestone", false);
		palette(map, "gabbro", "dripstone", false);
		palette(map, "scoria", "scoria", false);
		palette(map, "dark_scoria", "scorchia", false);
		palette(map, "dolomite", "calcite", false);
		palette(map, "weathered_limestone", "tuff", false);

		map.put("natural_scoria", create("scoria"));
		map.put("empty_blueprint", create("schematic"));
		map.put("gold_sheet", create("golden_sheet"));
		map.put("flour", create("wheat_flour"));
		map.put("blueprint_and_quill", create("schematic_and_quill"));
		map.put("slot_cover", create("crafter_slot_cover"));
		map.put("blueprint", create("schematic"));
		map.put("symmetry_wand", create("wand_of_symmetry"));
		map.put("terrain_zapper", create("worldshaper"));
		map.put("property_filter", create("attribute_filter"));
		map.put("obsidian_dust", create("powdered_obsidian"));
		map.put("diving_helmet", create("copper_diving_helmet"));
		map.put("diving_boots", create("copper_diving_boots"));

		List<String> metals = List.of(
			"iron", "gold", "copper", "zinc", "brass", "aluminum", "lead", "nickel", "osmium", "platinum",
			"quicksilver", "silver", "tin", "uranium", "constantan", "electrum", "steel"
		);
		for (String metal : metals) {
			map.put("crushed_" + metal + "_ore", create("crushed_raw_" + metal));
		}
	}

	private static void palette(Map<String, Identifier> map, String type, String newType, boolean vanilla) {
		map.put(type + "_cobblestone_stairs", create("cut_" + newType + "_stairs"));
		map.put(type + "_cobblestone_slab", create("cut_" + newType + "_slab"));
		map.put(type + "_cobblestone_wall", create("cut_" + newType + "_wall"));
		if (!vanilla) {
			if (!type.equals("gabbro")) {
				map.put(type + "_cobblestone", create(newType));
			}
			map.put("polished_" + type, create("polished_cut_" + newType));
			map.put("polished_" + type + "_stairs", create("polished_cut_" + newType + "_stairs"));
			map.put("polished_" + type + "_slab", create("polished_cut_" + newType + "_slab"));
			map.put("polished_" + type + "_wall", create("polished_cut_" + newType + "_wall"));
		}
		map.put(type + "_bricks", create("cut_" + newType + "_bricks"));
		map.put(type + "_bricks_stairs", create("cut_" + newType + "_brick_stairs"));
		map.put(type + "_bricks_slab", create("cut_" + newType + "_brick_slab"));
		map.put(type + "_bricks_wall", create("cut_" + newType + "_brick_wall"));
		map.put("fancy_" + type + "_bricks", create("small_" + newType + "_bricks"));
		map.put("fancy_" + type + "_bricks_stairs", create("small_" + newType + "_brick_stairs"));
		map.put("fancy_" + type + "_bricks_slab", create("small_" + newType + "_brick_slab"));
		map.put("fancy_" + type + "_bricks_wall", create("small_" + newType + "_brick_wall"));
		map.put("paved_" + type, create("small_" + newType + "_bricks"));
		map.put("paved_" + type + "_stairs", create("small_" + newType + "_brick_stairs"));
		map.put("paved_" + type + "_slab", create("small_" + newType + "_brick_slab"));
		map.put("paved_" + type + "_wall", create("small_" + newType + "_brick_wall"));
		if (!vanilla) {
			map.put("chiseled_" + type, create("polished_cut_" + newType));
		}
		map.put("mossy_" + type, create("cut_" + newType + "_bricks"));
		map.put("overgrown_" + type, create("cut_" + newType + "_bricks"));
		if (!type.equals(newType)) {
			map.put("layered_" + type, create("layered_" + newType));
			map.put(type + "_pillar", create(newType + "_pillar"));
		}
	}
}
