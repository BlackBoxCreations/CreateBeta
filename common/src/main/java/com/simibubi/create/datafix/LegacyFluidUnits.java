package com.simibubi.create.datafix;

import java.util.Set;

import com.simibubi.create.LegacyIds;
import com.simibubi.create.content.redstone.thresholdSwitch.ThresholdSwitchBlockEntity;
import com.simibubi.create.infrastructure.fluids.FluidUnits;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.resources.Identifier;

/**
 * Create 6 saved fluid amounts in millibuckets. Fabric counts droplets, so old amounts are scaled up once, on their
 * way in; on NeoForge the factor is one and nothing changes. Only data saved before Create's types joined the data
 * fixer comes through here, and everything that old was written by original Create in millibuckets.
 */
final class LegacyFluidUnits {
	private static final Set<String> MOUNTED_TANKS = Set.of("create:fluid_tank", "create:creative_fluid_tank");
	private static final Set<String> SWITCHES = Set.of("create:stockpile_switch", "create:threshold_switch");

	private LegacyFluidUnits() {
	}

	/**
	 * Scales a fluid stack's amount, or a mounted tank's capacity, found anywhere inside Create's data.
	 */
	static void compound(CompoundTag tag) {
		if (FluidUnits.MB == 1) {
			return;
		}
		if (isFluidStack(tag)) {
			multiply(tag, "amount");
		} else if (tag.get("capacity") instanceof NumericTag && tag.getString("type").filter(MOUNTED_TANKS::contains).isPresent()) {
			multiply(tag, "capacity");
		}
	}

	/**
	 * Scales the amounts a Create block entity keeps as bare numbers: a boiler's water supply. A threshold switch
	 * can't tell yet whether it watches a tank, so it is only marked and scales its own thresholds once it knows.
	 */
	static void blockEntity(CompoundTag tag) {
		if (FluidUnits.MB == 1) {
			return;
		}
		if (tag.getString("id").filter(SWITCHES::contains).isPresent()) {
			tag.putBoolean(ThresholdSwitchBlockEntity.LEGACY_FLUID_UNITS, true);
			return;
		}
		if (!tag.getString("id").filter("create:fluid_tank"::equals).isPresent()) {
			return;
		}
		tag.getCompound("Boiler").ifPresent(boiler -> {
			if (boiler.get("Supply") instanceof NumericTag supply) {
				boiler.put("Supply", FloatTag.valueOf(supply.floatValue() * FluidUnits.MB));
			}
		});
	}

	private static boolean isFluidStack(CompoundTag tag) {
		if (!(tag.get("amount") instanceof NumericTag) || tag.contains("count")) {
			return false;
		}
		return tag.getString("id")
			.map(Identifier::tryParse)
			.filter(id -> BuiltInRegistries.FLUID.containsKey(id) || LegacyIds.of(Registries.FLUID).containsKey(id))
			.isPresent();
	}

	private static void multiply(CompoundTag tag, String key) {
		if (tag.get(key) instanceof NumericTag value) {
			tag.putInt(key, (int) Math.min(Integer.MAX_VALUE, value.longValue() * FluidUnits.MB));
		}
	}
}
