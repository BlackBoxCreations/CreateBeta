package com.simibubi.create.fabric;

import com.simibubi.create.CreateClient;
import com.simibubi.create.compat.Mods;
import com.simibubi.create.compat.fabric.PotionRenderHandler;
import com.simibubi.create.compat.trinkets.GoggleTrinketRenderer;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking;
import net.fabricmc.loader.api.FabricLoader;

public class CreateFabricClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		CreateClient.registerClientContent();
		CreateClient.initialize();
		ClientConfigurationNetworking.registerGlobalReceiver(FabricVersionCheck.TYPE, (payload, context) -> {
		});
		if (FabricLoader.getInstance().isModLoaded("fabric-transfer-api-v1")) {
			PotionRenderHandler.register();
		}
		if (Mods.TRINKETS_UPDATED.isLoaded()) {
			GoggleTrinketRenderer.register();
		}
	}
}
