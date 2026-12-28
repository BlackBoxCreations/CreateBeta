package dev.engine_room.vanillin;

import com.simibubi.create.platform.Services;

import dev.engine_room.vanillin.config.ModOverrides;

public interface VanillinXplat {
	VanillinXplat INSTANCE = Services.load(VanillinXplat.class);

	boolean isDevelopmentEnvironment();

	boolean isModLoaded(String modId);

	ModOverrides modOverrides();
}
