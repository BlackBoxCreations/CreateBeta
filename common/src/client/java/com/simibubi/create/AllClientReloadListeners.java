package com.simibubi.create;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.systems.RenderSystem;
import com.simibubi.create.content.trains.schedule.hat.TrainHatInfoReloadListener;
import com.simibubi.create.foundation.utility.CreateResourceReloader;

import dev.engine_room.flywheel.backend.compile.FlwProgramsReloader;
import net.createmod.ponder.Ponder;

/**
 * Reload listeners for the client's resources, after all of the vanilla ones. Needs the render device, so ask for
 * them only once the window is up. Fabric also adds Create's OBJ model loader, which NeoForge has its own of.
 */
public class AllClientReloadListeners {
	public static List<CreateResourceReloader> all() {
		List<CreateResourceReloader> listeners = new ArrayList<>();
		if (RenderSystem.getDevice().getDeviceInfo().backendName().equals("OpenGL")) {
			listeners.add(FlwProgramsReloader.INSTANCE);
		}
		listeners.add(CreateClient.RESOURCE_RELOAD_LISTENER);
		listeners.add(TrainHatInfoReloadListener.LISTENER);
		listeners.add(Ponder.RESOURCE_RELOAD_LISTENER);
		return listeners;
	}
}
