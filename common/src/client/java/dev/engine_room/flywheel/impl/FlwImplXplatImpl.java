package dev.engine_room.flywheel.impl;

import com.simibubi.create.platform.Services;

import dev.engine_room.flywheel.backend.engine.uniform.Uniforms;
import dev.engine_room.flywheel.lib.model.baked.ModelRenderHelper;
import net.minecraft.client.multiplayer.ClientLevel;

public class FlwImplXplatImpl implements FlwImplXplat {
	@Override
	public boolean isModLoaded(String modId) {
		return Services.PLATFORM.isModLoaded(modId);
	}

	@Override
	public void dispatchReloadLevelRendererEvent(ClientLevel level) {
		BackendManagerImpl.onReloadLevelRenderer(level);
		Uniforms.onReloadLevelRenderer();
		ModelRenderHelper.onReloadLevelRenderer();
	}

	@Override
	public String getVersionStr() {
		return Flywheel.version();
	}

	@Override
	public FlwConfig getConfig() {
		return FabricFlwConfig.INSTANCE;
	}
}
