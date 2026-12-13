package com.simibubi.create.compat.fabric;

import com.simibubi.create.Create;

import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.resources.Identifier;


/**
 * Adds the recipes Create has for other mods. They live in their own pack because each one names items from a mod
 * that may be missing, and only Fabric API can skip them then; without it the pack is never loaded at all.
 */
public class CompatRecipePack {
	public static void register() {
		ModContainer mod = FabricLoader.getInstance().getModContainer(Create.ID).orElseThrow();
		ResourceLoader.registerBuiltinPack(Identifier.fromNamespaceAndPath(Create.ID, "compat"), mod, PackActivationType.ALWAYS_ENABLED);
	}
}
