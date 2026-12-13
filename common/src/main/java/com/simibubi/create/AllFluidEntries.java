package com.simibubi.create;

import com.simibubi.create.infrastructure.fluids.FluidEntry;
import com.simibubi.create.platform.services.IGameHelper;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FogType;

public class AllFluidEntries {
	public static final FluidEntry POTION = new FluidEntry("potion", liquid());
	public static final FluidEntry TEA = new FluidEntry("tea", liquid());
	public static final FluidEntry MILK = new FluidEntry("milk", liquid());
	public static final FluidEntry HONEY = new FluidEntry("honey", waterLike());
	public static final FluidEntry CHOCOLATE = new FluidEntry("chocolate", waterLike());

	/**
	 * What every Create liquid had from vanilla water before 26.4 moved these into fluid properties.
	 */
	private static Fluid.Properties liquid() {
		return IGameHelper.INSTANCE.extendFluidProperties(Fluid.Properties.of()
			.soundEvent(SoundEvents.BUCKET_FILL)
			.explosionResistance(100.0F));
	}

	/**
	 * Honey and chocolate can be placed, and you swim in them the way you swim in water.
	 */
	private static Fluid.Properties waterLike() {
		return liquid()
			.drag(0.8F)
			.fogType(FogType.WATER)
			.useCameraPositionForFogDetection()
			.fallDistanceMultiplier(0.0F)
			.pathfindable();
	}

	public static void init() {
	}
}
