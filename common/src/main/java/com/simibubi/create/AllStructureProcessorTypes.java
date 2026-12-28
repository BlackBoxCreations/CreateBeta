package com.simibubi.create;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.schematics.SchematicProcessor;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;


public class AllStructureProcessorTypes {
	public static final Identifier SCHEMATIC = register("schematic", SchematicProcessor.MAP_CODEC);

	public static <P extends StructureProcessor> Identifier register(String name, MapCodec<P> codec) {
		Identifier id = Identifier.fromNamespaceAndPath(Create.ID, name);
		Registry.register(BuiltInRegistries.STRUCTURE_PROCESSOR, id, codec);
		return id;
	}

	public static void register() {
	}
}
