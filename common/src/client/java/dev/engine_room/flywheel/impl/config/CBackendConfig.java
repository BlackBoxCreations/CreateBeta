package dev.engine_room.flywheel.impl.config;

import dev.engine_room.flywheel.backend.BackendConfig;
import dev.engine_room.flywheel.backend.compile.LightSmoothness;
import net.createmod.catnip.config.ConfigBase;

public class CBackendConfig extends ConfigBase implements BackendConfig {
	public final ConfigEnum<LightSmoothness> lightSmoothness = e(
		LightSmoothness.SMOOTH,
		"lightSmoothness",
		Comments.lightSmoothness
	);

	@Override
	public String getName() {
		return "flwBackends";
	}

	@Override
	public LightSmoothness lightSmoothness() {
		return lightSmoothness.get();
	}

	private static class Comments {
		public static final String lightSmoothness = "How smooth Flywheel's shader-based lighting should be. May have a large performance impact.";
	}
}
