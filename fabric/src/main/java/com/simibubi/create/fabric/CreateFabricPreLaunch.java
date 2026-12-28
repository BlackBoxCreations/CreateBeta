package com.simibubi.create.fabric;

import com.simibubi.create.foundation.assets.CreateAssets;

import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;

public class CreateFabricPreLaunch implements PreLaunchEntrypoint {
	@Override
	public void onPreLaunch() {
		CreateAssets.start();
	}
}
