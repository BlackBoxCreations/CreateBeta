package com.simibubi.create.api.registry;

import java.util.List;

import com.simibubi.create.platform.Services;

public interface CreateRegisterPlugin {
	List<CreateRegisterPlugin> PLUGINS = createPlugins();

	default void onBlockRegister() {
	}

	default void onFluidRegister() {
	}

	default void onDataLoaderRegister() {
	}

	default void onEntityAttributeRegister() {
	}

	static List<CreateRegisterPlugin> createPlugins() {
		return Services.PLATFORM.getPlugins("create_plugin", CreateRegisterPlugin.class);
	}

	static void registerBlock() {
		PLUGINS.forEach(CreateRegisterPlugin::onBlockRegister);
	}

	static void registerFluid() {
		PLUGINS.forEach(CreateRegisterPlugin::onFluidRegister);
	}

	static void registerDataLoader() {
		PLUGINS.forEach(CreateRegisterPlugin::onDataLoaderRegister);
	}

	static void registerEntityAttributes() {
		PLUGINS.forEach(CreateRegisterPlugin::onEntityAttributeRegister);
	}
}
