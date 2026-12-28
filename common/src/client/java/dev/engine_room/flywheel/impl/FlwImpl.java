package dev.engine_room.flywheel.impl;

import static dev.engine_room.flywheel.impl.Flywheel.MOD_ID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import dev.engine_room.flywheel.backend.FlwBackend;
import dev.engine_room.flywheel.impl.registry.IdRegistryImpl;

public final class FlwImpl {
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static final Logger CONFIG_LOGGER = LoggerFactory.getLogger(MOD_ID + "/config");

	private FlwImpl() {
	}

	public static void init() {
		BackendManagerImpl.init();

		FabricFlwConfig.INSTANCE.register();
		FlwBackend.init(FlwConfig.INSTANCE.backendConfig());
	}

	public static void freezeRegistries() {
		IdRegistryImpl.freezeAll();
	}
}
