package com.simibubi.create.infrastructure.worldgen;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.Create;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;


public class AllPlacementModifiers {
	public static final Identifier CONFIG_FILTER = register("config_filter", ConfigPlacementFilter.CODEC);

	private static <P extends PlacementModifier> Identifier register(String name, MapCodec<P> codec) {
		Identifier id = Identifier.fromNamespaceAndPath(Create.ID, name);
		Registry.register(BuiltInRegistries.PLACEMENT_MODIFIER_TYPE, id, codec);
		return id;
	}

	public static void register() {
	}
}
