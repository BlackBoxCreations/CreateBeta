package com.simibubi.create.neoforge;

import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.ServiceLoader;

import com.simibubi.create.neoforge.mixin.RegistryLoadTaskAccessor;
import com.simibubi.create.platform.services.IPlatformHelper;

import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforgespi.language.IModInfo;

/**
 * Answers from FML's loading mod list, which is complete before mixins are configured, so this works from the very
 * start of loading.
 */
public class NeoForgePlatformHelper implements IPlatformHelper {
	@Override
	public String getPlatformName() {
		return "NeoForge";
	}

	@Override
	public boolean isModLoaded(String modId) {
		return find(modId).isPresent();
	}

	@Override
	public Optional<ModInfo> getMod(String modId) {
		return find(modId).map(NeoForgePlatformHelper::info);
	}

	@Override
	public List<ModInfo> getMods() {
		return mods().stream().map(NeoForgePlatformHelper::info).toList();
	}

	@Override
	public Path getGameDir() {
		return FMLPaths.GAMEDIR.get();
	}

	@Override
	public Path getConfigDir() {
		return FMLPaths.CONFIGDIR.get();
	}

	@Override
	public int fluidUnitsPerMillibucket() {
		return 1;
	}

	@Override
	public int fluidUnitsPerBottle() {
		return 250;
	}

	@Override
	public boolean isSkippedRegistryEntry(Exception error) {
		return error == RegistryLoadTaskAccessor.getSkippedConditionalMarker() || error == RegistryLoadTaskAccessor.getSkippedMarker();
	}

	@Override
	public boolean isDevelopmentEnvironment() {
		return !FMLLoader.getCurrent().isProduction();
	}

	/**
	 * Plugins are Java services, declared in {@code META-INF/services} under the plugin interface's name. Create's own
	 * come first, then the rest by module name.
	 */
	@Override
	public <T> List<T> getPlugins(String name, Class<T> type) {
		String own = NeoForgePlatformHelper.class.getModule().getName();
		return ServiceLoader.load(type, NeoForgePlatformHelper.class.getClassLoader()).stream()
			.sorted(Comparator.comparing((ServiceLoader.Provider<T> provider) -> !moduleOf(provider).equals(own))
				.thenComparing(NeoForgePlatformHelper::moduleOf)
				.thenComparing(provider -> provider.type().getName()))
			.map(ServiceLoader.Provider::get)
			.toList();
	}

	private static String moduleOf(ServiceLoader.Provider<?> provider) {
		String module = provider.type().getModule().getName();
		return module == null ? "" : module;
	}

	private static List<? extends IModInfo> mods() {
		return FMLLoader.getCurrent().getLoadingModList().getMods();
	}

	private static Optional<? extends IModInfo> find(String modId) {
		return mods().stream().filter(mod -> mod.getModId().equals(modId)).findFirst();
	}

	private static ModInfo info(IModInfo mod) {
		return new ModInfo(mod.getModId(), mod.getDisplayName(), mod.getVersion().toString());
	}
}
