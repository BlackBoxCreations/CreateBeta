package com.simibubi.create;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.contraptions.mounted.MinecartContraptionDispenseBehavior;

import net.minecraft.core.Registry;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

public class AllDispenseBehaviorTypes {
	public static final Identifier PLACE_MINECART_CONTRAPTION =
		register("place_minecart_contraption", MinecartContraptionDispenseBehavior.MAP_CODEC);

	public static <B extends DispenseBehavior> Identifier register(String name, MapCodec<B> codec) {
		Identifier id = Identifier.fromNamespaceAndPath(Create.ID, name);
		Registry.register(BuiltInRegistries.DISPENSE_BEHAVIOR_TYPE, id, codec);
		return id;
	}

	public static void register() {
	}
}
