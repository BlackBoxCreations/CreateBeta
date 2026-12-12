package com.simibubi.create.foundation.mixin.client;

import java.util.ArrayList;
import java.util.List;

import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;

import com.simibubi.create.platform.Services;
import com.simibubi.create.platform.services.IPlatformHelper;

/**
 * Picks the shared client mixins that depend on which other mods are installed. The ones that depend on Fabric API,
 * or stand in for it, live in the Fabric module's own plugin. NeoForge reads this config on servers too, so nothing
 * is added there.
 */
public class MixinPlugin implements IMixinConfigPlugin {
	private List<String> mixins;

	@Override
	public void onLoad(String mixinPackage) {
		mixins = new ArrayList<>();
		if (MixinEnvironment.getCurrentEnvironment().getSide() != MixinEnvironment.Side.CLIENT) {
			return;
		}
		IPlatformHelper platform = Services.PLATFORM;
		if (platform.isModLoaded("sodium")) {
			mixins.add("QuadRenderHelperMixin");
		}
		if (platform.isModLoaded("iris")) {
			mixins.add("IrisPipelinesMixin");
		}
		if (platform.isModLoaded("rrv")) {
			mixins.add("RrvRecipeViewScreenMixin");
		}
		if (platform.isModLoaded("xaeroworldmap")) {
			mixins.add("XaeroMapElementRenderHandlerMixin");
			mixins.add("XaeroMapSwitchingMixin");
			mixins.add("XaeroPauseScreenOverrideMixin");
		}
	}

	@Override
	public List<String> getMixins() {
		return mixins;
	}
}
