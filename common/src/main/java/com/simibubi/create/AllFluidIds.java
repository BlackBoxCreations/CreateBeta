package com.simibubi.create;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.material.Fluid;

public class AllFluidIds {
	public static final ResourceKey<Fluid> POTION = create("potion");
	public static final ResourceKey<Fluid> TEA = create("tea");
	public static final ResourceKey<Fluid> MILK = create("milk");
	public static final ResourceKey<Fluid> HONEY = create("honey");
	public static final ResourceKey<Fluid> CHOCOLATE = create("chocolate");

	private static ResourceKey<Fluid> create(final String name) {
		return ResourceKey.create(Registries.FLUID, Identifier.fromNamespaceAndPath(Create.ID, name));
	}

	public static void init() {
	}
}
