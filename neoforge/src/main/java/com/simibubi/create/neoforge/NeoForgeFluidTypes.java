package com.simibubi.create.neoforge;

import java.util.IdentityHashMap;
import java.util.Map;

import com.simibubi.create.AllFluidEntries;
import com.simibubi.create.Create;
import com.simibubi.create.infrastructure.fluids.FluidEntry;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.material.Fluid;

import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.NeoForgeRegistries;


/**
 * The fluid type of each Create fluid. NeoForge reads swimming, drowning, physics and names from it.
 */
public class NeoForgeFluidTypes {
	private static final Map<Fluid, FluidType> TYPES = new IdentityHashMap<>();

	public static void register() {
		register("potion", AllFluidEntries.POTION, properties("potion"));
		register("tea", AllFluidEntries.TEA, properties("tea"));
		register("milk", AllFluidEntries.MILK, properties("milk").density(1024).viscosity(1024));
		register("honey", AllFluidEntries.HONEY, waterLike(properties("honey")).viscosity(2000).density(1400));
		register("chocolate", AllFluidEntries.CHOCOLATE, waterLike(properties("chocolate")).viscosity(1500).density(1400));
	}

	public static FluidType of(Fluid fluid) {
		FluidType type = TYPES.get(fluid);
		if (type == null) {
			throw new IllegalStateException("No fluid type for " + fluid);
		}
		return type;
	}

	private static FluidType.Properties properties(String name) {
		return FluidType.Properties.create()
			.descriptionId("fluid." + Create.ID + "." + name)
			.sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
			.sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY);
	}

	/**
	 * Honey and chocolate move and swim like water: on 26.x NeoForge a type that isn't
	 * water-like leaves an entity in it unable to move. Everything else stays at NeoForge's defaults: they don't put out fire, wet farmland or carry boats, and they aren't in the water tag here.
	 */
	private static FluidType.Properties waterLike(FluidType.Properties properties) {
		return properties.isWaterLike(true);
	}

	private static void register(String name, FluidEntry entry, FluidType.Properties properties) {
		FluidType type = Registry.register(
			NeoForgeRegistries.FLUID_TYPES,
			Identifier.fromNamespaceAndPath(Create.ID, name),
			new FluidType(properties)
		);
		TYPES.put(entry.still, type);
		TYPES.put(entry.flowing, type);
	}
}
