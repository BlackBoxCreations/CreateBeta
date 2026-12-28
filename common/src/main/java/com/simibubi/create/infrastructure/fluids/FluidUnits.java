package com.simibubi.create.infrastructure.fluids;

import com.simibubi.create.platform.Services;

public final class FluidUnits {
	public static final int MB = Services.PLATFORM.fluidUnitsPerMillibucket();
	public static final int BUCKET = 1000 * MB;
	public static final int BOTTLE = Services.PLATFORM.fluidUnitsPerBottle();

	private FluidUnits() {
	}
}
