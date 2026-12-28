package net.createmod.catnip.event;

import com.simibubi.create.foundation.utility.CreateResourceReloader;

import net.createmod.catnip.lang.LangNumberFormat;
import net.createmod.ponder.Ponder;
import net.minecraft.server.packs.resources.ResourceManager;

public class ClientResourceReloadListener extends CreateResourceReloader {
	public ClientResourceReloadListener() {
		super("ponder");
	}

	@Override
	public void onResourceManagerReload(ResourceManager resourceManager) {
		LangNumberFormat.numberFormat.update();
		Ponder.invalidateRenderers();
	}
}
