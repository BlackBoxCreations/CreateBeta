package com.simibubi.create.infrastructure.fluids;

import com.simibubi.create.platform.Services;

/**
 * Create's fluid amounts in the loader's own unit. Fabric counts droplets, 81 to a millibucket, and a bottle holds a
 * third of a bucket. NeoForge counts millibuckets, and a bottle holds a quarter.
 */
public final class FluidUnits {
	public static final int MB = Services.PLATFORM.fluidUnitsPerMillibucket();
	public static final int BUCKET = 1000 * MB;
	public static final int BOTTLE = Services.PLATFORM.fluidUnitsPerBottle();

	private FluidUnits() {
	}
}
