package com.simibubi.create.compat.jei;

import java.util.List;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.infrastructure.component.BottleType;
import com.simibubi.create.infrastructure.fluids.FluidStack;

import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.alchemy.PotionContents;

/**
 * Tells potion fluids apart in JEI by their potion and bottle type.
 */
public class PotionFluidSubtypeInterpreter {
	public static @Nullable Object getSubtypeData(FluidStack stack) {
		DataComponentMap components = stack.getComponents();
		if (components.isEmpty()) {
			return null;
		}
		return List.of(
			components.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY),
			components.getOrDefault(AllDataComponents.POTION_FLUID_BOTTLE_TYPE, BottleType.REGULAR)
		);
	}
}
