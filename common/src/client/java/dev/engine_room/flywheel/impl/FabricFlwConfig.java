package dev.engine_room.flywheel.impl;

import static dev.engine_room.flywheel.impl.Flywheel.MOD_ID;

import org.jetbrains.annotations.UnknownNullability;
import org.jspecify.annotations.Nullable;

import dev.engine_room.flywheel.api.backend.Backend;
import dev.engine_room.flywheel.api.backend.BackendManager;
import dev.engine_room.flywheel.backend.BackendConfig;
import dev.engine_room.flywheel.impl.config.CClient;
import net.createmod.catnip.config.Builder;
import net.minecraft.IdentifierException;
import net.minecraft.resources.Identifier;

public class FabricFlwConfig implements FlwConfig {
	public static final FabricFlwConfig INSTANCE = new FabricFlwConfig();
	@UnknownNullability
	public CClient client;

	public void register() {
		client = Builder.create(CClient::new, MOD_ID, "client", true);
	}

	@Override
	public Backend backend() {
		Backend backend = parseBackend(client.backend.get());
		if (backend == null) {
			client.backend.set(DEFAULT_BACKEND_STR);
			backend = BackendManager.defaultBackend();
		}

		return backend;
	}

	@Override
	public boolean limitUpdates() {
		return client.limitUpdates.get();
	}

	@Override
	public int workerThreads() {
		return client.workerThreads.get();
	}

	@Override
	public BackendConfig backendConfig() {
		return client.flwBackends;
	}

	@Nullable
	private static Backend parseBackend(String value) {
		if (value.equals(DEFAULT_BACKEND_STR)) {
			return BackendManager.defaultBackend();
		}
		if (value.equals("OFF")) {
			return BackendManager.offBackend();
		}

		Identifier backendId;
		try {
			backendId = Identifier.parse(value);
		} catch (IdentifierException e) {
			FlwImpl.CONFIG_LOGGER.warn("'backend' value '{}' is not a valid resource location", value);
			return null;
		}

		Backend backend = Backend.REGISTRY.get(backendId);
		if (backend == null) {
			FlwImpl.CONFIG_LOGGER.warn("Backend with ID '{}' is not registered", backendId);
			return null;
		}

		return backend;
	}
}
