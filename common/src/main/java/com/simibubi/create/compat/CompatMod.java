package com.simibubi.create.compat;

import com.simibubi.create.compat.computercraft.AllComputerDisplaySource;
import com.simibubi.create.compat.computercraft.AllComputerPeripherals;
import com.simibubi.create.compat.computercraft.ComputerIntegration;

public class CompatMod {
	public static void register() {
		if (Mods.COMPUTERCRAFT.isLoaded()) {
			ComputerIntegration.register();
			AllComputerPeripherals.register();
			AllComputerDisplaySource.register();
		}
	}
}
