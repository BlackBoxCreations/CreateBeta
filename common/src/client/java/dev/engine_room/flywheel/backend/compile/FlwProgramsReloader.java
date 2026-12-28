package dev.engine_room.flywheel.backend.compile;

import com.simibubi.create.foundation.utility.CreateResourceReloader;

import dev.engine_room.flywheel.backend.NoiseTextures;
import net.minecraft.server.packs.resources.ResourceManager;

public final class FlwProgramsReloader extends CreateResourceReloader {
	public static final FlwProgramsReloader INSTANCE = new FlwProgramsReloader();

	private FlwProgramsReloader() {
		super("flywheel");
	}

	@Override
	public void onResourceManagerReload(ResourceManager manager) {
		FlwPrograms.reload(manager);
		NoiseTextures.reload(manager);
	}
}
