package com.simibubi.create.fabric;

import com.simibubi.create.Create;
import com.simibubi.create.compat.Mods;
import com.simibubi.create.compat.computercraft.FabricComputerCraft;
import com.simibubi.create.compat.fabric.CompatRecipePack;
import com.simibubi.create.compat.fabric.RecipeCommonPlugin;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public class CreateFabric implements ModInitializer {
	@Override
	public void onInitialize() {
		Create.initialize();
		FabricVersionCheck.register();
		FabricLoader loader = FabricLoader.getInstance();
		if ((Mods.JEI.isLoaded() || Mods.RRV.isLoaded()) && loader.isModLoaded("fabric-recipe-api-v1")) {
			RecipeCommonPlugin.register();
		}
		if (loader.isModLoaded("fabric-resource-loader-v1") && loader.isModLoaded("fabric-resource-conditions-api-v1")) {
			CompatRecipePack.register();
		}
		if (Mods.COMPUTERCRAFT.isLoaded() && loader.isModLoaded("fabric-registry-sync-v0")) {
			FabricComputerCraft.register();
		}
	}
}
