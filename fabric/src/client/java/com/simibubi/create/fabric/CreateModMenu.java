package com.simibubi.create.fabric;

import com.simibubi.create.Create;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

import net.createmod.catnip.config.ui.BaseConfigScreen;

public class CreateModMenu implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return parent -> new BaseConfigScreen(parent, Create.ID);
	}
}
