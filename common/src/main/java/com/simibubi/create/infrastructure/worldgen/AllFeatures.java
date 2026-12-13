package com.simibubi.create.infrastructure.worldgen;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.Create;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.Feature;


public class AllFeatures {
	public static final Identifier LAYERED_ORE = register("layered_ore", LayeredOreFeature.CODEC);
	public static final ResourceKey<Feature> ZINC_ORE = register("zinc_ore");
	public static final ResourceKey<Feature> STRIATED_ORES_OVERWORLD = register("striated_ores_overworld");
	public static final ResourceKey<Feature> STRIATED_ORES_NETHER = register("striated_ores_nether");

	public static ResourceKey<Feature> register(String id) {
		return ResourceKey.create(Registries.FEATURE, Identifier.fromNamespaceAndPath(Create.ID, id));
	}

	public static Identifier register(String name, MapCodec<? extends Feature> codec) {
		Identifier id = Identifier.fromNamespaceAndPath(Create.ID, name);
		Registry.register(BuiltInRegistries.FEATURE_TYPE, id, codec);
		return id;
	}

	public static void register() {
	}
}
