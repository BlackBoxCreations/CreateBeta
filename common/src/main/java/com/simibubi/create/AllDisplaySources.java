package com.simibubi.create;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateBuiltInRegistries;
import com.simibubi.create.content.redstone.displayLink.source.AccumulatedItemCountDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.BoilerDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.CurrentFloorDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.DeathCounterDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.EnchantPowerDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.EntityNameDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.FactoryGaugeDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.FillLevelDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.FluidAmountDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.FluidListDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.ItemCountDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.ItemListDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.ItemNameDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.ItemThroughputDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.KineticSpeedDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.KineticStressDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.NixieTubeDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.ObservedTrainNameSource;
import com.simibubi.create.content.redstone.displayLink.source.PackageAddressDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.RedstonePowerDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.ScoreboardDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.StationSummaryDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.StopWatchDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.TimeOfDayDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.TrainStatusDisplaySource;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ColorCollection;
import net.minecraft.world.level.block.entity.BlockEntityType;


public class AllDisplaySources {
	public static final ItemNameDisplaySource ITEM_NAMES = register("item_names", ItemNameDisplaySource::new);
	public static final TimeOfDayDisplaySource TIME_OF_DAY = register("time_of_day", TimeOfDayDisplaySource::new);
	public static final StopWatchDisplaySource STOPWATCH = register("stopwatch", StopWatchDisplaySource::new);
	public static final KineticSpeedDisplaySource KINETIC_SPEED = register(
		"kinetic_speed",
		KineticSpeedDisplaySource::new
	);
	public static final KineticStressDisplaySource KINETIC_STRESS = register(
		"kinetic_stress",
		KineticStressDisplaySource::new
	);
	public static final BoilerDisplaySource BOILER = register("boiler", BoilerDisplaySource::new);
	public static final CurrentFloorDisplaySource CURRENT_FLOOR = register(
		"current_floor",
		CurrentFloorDisplaySource::new
	);
	public static final StationSummaryDisplaySource STATION_SUMMARY = register(
		"station_summary",
		StationSummaryDisplaySource::new
	);
	public static final TrainStatusDisplaySource TRAIN_STATUS = register("train_status", TrainStatusDisplaySource::new);
	public static final ObservedTrainNameSource OBSERVED_TRAIN_NAME = register(
		"observed_train_name",
		ObservedTrainNameSource::new
	);
	public static final AccumulatedItemCountDisplaySource ACCUMULATE_ITEMS = register(
		"accumulate_items",
		AccumulatedItemCountDisplaySource::new
	);
	public static final ItemThroughputDisplaySource ITEM_THROUGHPUT = register(
		"item_throughput",
		ItemThroughputDisplaySource::new
	);
	public static final ItemCountDisplaySource COUNT_ITEMS = register("count_items", ItemCountDisplaySource::new);
	public static final ItemListDisplaySource LIST_ITEMS = register("list_items", ItemListDisplaySource::new);
	public static final FluidAmountDisplaySource COUNT_FLUIDS = register("count_fluids", FluidAmountDisplaySource::new);
	public static final FluidListDisplaySource LIST_FLUIDS = register("list_fluids", FluidListDisplaySource::new);
	public static final PackageAddressDisplaySource READ_PACKAGE_ADDRESS = register(
		"read_package_address",
		PackageAddressDisplaySource::new
	);
	public static final FillLevelDisplaySource FILL_LEVEL = register("fill_level", FillLevelDisplaySource::new);
	public static final FactoryGaugeDisplaySource GAUGE_STATUS = register("gauge_status", FactoryGaugeDisplaySource::new);
	public static final EntityNameDisplaySource ENTITY_NAME = register("entity_name", EntityNameDisplaySource::new);
	public static final DeathCounterDisplaySource DEATH_COUNT = register("death_count", DeathCounterDisplaySource::new);
	public static final ScoreboardDisplaySource SCOREBOARD = register("scoreboard", ScoreboardDisplaySource::new);
	public static final EnchantPowerDisplaySource ENCHANT_POWER = register(
		"enchant_power",
		EnchantPowerDisplaySource::new
	);
	public static final RedstonePowerDisplaySource REDSTONE_POWER = register(
		"redstone_power",
		RedstonePowerDisplaySource::new
	);
	public static final NixieTubeDisplaySource NIXIE_TUBE = register("nixie_tube", NixieTubeDisplaySource::new);

	public static final Map<String, DisplaySource> LEGACY_NAMES = Util.make(() -> {
		Map<String, DisplaySource> map = new HashMap<>();
		map.put("death_count_display_source", DEATH_COUNT);
		map.put("scoreboard_display_source", SCOREBOARD);
		map.put("enchant_power_display_source", ENCHANT_POWER);
		map.put("redstone_power_display_source", REDSTONE_POWER);

		map.put("nixie_tube_source", NIXIE_TUBE);
		map.put("belt_source_combine_item_names", ITEM_NAMES);
		map.put("cuckoo_clock_source_time_of_day", TIME_OF_DAY);
		map.put("cuckoo_clock_source_stop_watch", STOPWATCH);
		map.put("speedometer_source_kinetic_speed", KINETIC_SPEED);
		map.put("stressometer_source_kinetic_stress", KINETIC_STRESS);
		map.put("fluid_tank_source_boiler_status", BOILER);
		map.put("elevator_contact_source_current_floor", CURRENT_FLOOR);
		map.put("track_station_source_station_summary", STATION_SUMMARY);
		map.put("track_station_source_train_status", TRAIN_STATUS);
		map.put("track_observer_source_observed_train_name", OBSERVED_TRAIN_NAME);

		map.put("andesite_tunnel_source_accumulate_items", ACCUMULATE_ITEMS);
		map.put("andesite_tunnel_source_item_throughput", ITEM_THROUGHPUT);
		map.put("brass_tunnel_source_accumulate_items", ACCUMULATE_ITEMS);
		map.put("brass_tunnel_source_item_throughput", ITEM_THROUGHPUT);

		map.put("content_observer_source_count_items", COUNT_ITEMS);
		map.put("content_observer_source_list_items", LIST_ITEMS);
		map.put("content_observer_source_count_fluids", COUNT_FLUIDS);
		map.put("content_observer_source_list_fluids", LIST_FLUIDS);

		map.put("stockpile_switch_source_fill_level", FILL_LEVEL);

		map.put("factory_gauge_source_gauge_status", GAUGE_STATUS);
		map.put("factory_gauge", GAUGE_STATUS);

		for (DyeColor color : DyeColor.values()) {
			map.put(color.getSerializedName() + "_seat_source_entity_name", ENTITY_NAME);
		}

		map.put("depot_source_combine_item_names", ITEM_NAMES);
		map.put("weighted_ejector_source_combine_item_names", ITEM_NAMES);
		return map;
	});

	private static <T extends DisplaySource> T register(String id, Supplier<T> factory) {
		return Registry.register(
			CreateBuiltInRegistries.DISPLAY_SOURCE,
			Identifier.fromNamespaceAndPath(Create.ID, id),
			factory.get()
		);
	}

	public static void register(DisplaySource display, Block... blocks) {
		for (Block block : blocks) {
			DisplaySource.BY_BLOCK.add(block, display);
		}
	}

	public static void register(DisplaySource display, ColorCollection<? extends Block> collection) {
		collection.forEach(block -> DisplaySource.BY_BLOCK.add(block, display));
	}

	public static void register(DisplaySource display, BlockEntityType<?> type) {
		DisplaySource.BY_BLOCK_ENTITY.add(type, display);
	}

	public static void register() {
		register(ITEM_NAMES, AllBlocks.BELT.get(), AllBlocks.DEPOT.get(), AllBlocks.WEIGHTED_EJECTOR.get());
		register(TIME_OF_DAY, AllBlocks.CUCKOO_CLOCK.get());
		register(STOPWATCH, AllBlocks.CUCKOO_CLOCK.get());
		register(KINETIC_SPEED, AllBlocks.SPEEDOMETER.get());
		register(KINETIC_STRESS, AllBlocks.STRESSOMETER.get());
		register(BOILER, AllBlocks.FLUID_TANK.get());
		register(CURRENT_FLOOR, AllBlocks.ELEVATOR_CONTACT.get());
		register(STATION_SUMMARY, AllBlocks.TRACK_STATION.get());
		register(TRAIN_STATUS, AllBlocks.TRACK_STATION.get());
		register(OBSERVED_TRAIN_NAME, AllBlocks.TRACK_OBSERVER.get());
		register(ACCUMULATE_ITEMS, AllBlocks.ANDESITE_TUNNEL.get(), AllBlocks.BRASS_TUNNEL.get());
		register(ITEM_THROUGHPUT, AllBlocks.ANDESITE_TUNNEL.get(), AllBlocks.BRASS_TUNNEL.get());
		register(COUNT_ITEMS, AllBlocks.SMART_OBSERVER.get());
		register(LIST_ITEMS, AllBlocks.SMART_OBSERVER.get());
		register(COUNT_FLUIDS, AllBlocks.SMART_OBSERVER.get());
		register(LIST_FLUIDS, AllBlocks.SMART_OBSERVER.get());
		register(READ_PACKAGE_ADDRESS, AllBlocks.SMART_OBSERVER.get());
		register(FILL_LEVEL, AllBlocks.THRESHOLD_SWITCH.get());
		register(GAUGE_STATUS, AllBlocks.FACTORY_GAUGE.get());
		register(ENTITY_NAME, AllBlocks.SEAT);
		register(DEATH_COUNT, Blocks.RESPAWN_ANCHOR);
		register(SCOREBOARD, Blocks.COMMAND_BLOCK);
		register(ENCHANT_POWER, Blocks.ENCHANTING_TABLE);
		register(REDSTONE_POWER, Blocks.TARGET);
		register(NIXIE_TUBE, AllBlockEntityTypes.NIXIE_TUBE.get());
	}
}
