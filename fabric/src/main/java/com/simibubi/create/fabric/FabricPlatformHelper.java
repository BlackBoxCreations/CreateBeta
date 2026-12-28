package com.simibubi.create.fabric;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.simibubi.create.Create;
import com.simibubi.create.platform.services.IPlatformHelper;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.entrypoint.EntrypointContainer;
import net.fabricmc.loader.api.metadata.ModMetadata;

public class FabricPlatformHelper implements IPlatformHelper {
	@Override
	public String getPlatformName() {
		return "Fabric";
	}

	@Override
	public boolean isModLoaded(String modId) {
		return FabricLoader.getInstance().isModLoaded(modId);
	}

	@Override
	public Optional<ModInfo> getMod(String modId) {
		return FabricLoader.getInstance().getModContainer(modId).map(FabricPlatformHelper::info);
	}

	@Override
	public List<ModInfo> getMods() {
		return FabricLoader.getInstance().getAllMods().stream().map(FabricPlatformHelper::info).toList();
	}

	@Override
	public Path getGameDir() {
		return FabricLoader.getInstance().getGameDir();
	}

	@Override
	public Path getConfigDir() {
		return FabricLoader.getInstance().getConfigDir();
	}

	@Override
	public int fluidUnitsPerMillibucket() {
		return 81;
	}

	@Override
	public int fluidUnitsPerBottle() {
		return 27000;
	}

	@Override
	public boolean isSkippedRegistryEntry(Exception error) {
		return false;
	}

	@Override
	public boolean isDevelopmentEnvironment() {
		return FabricLoader.getInstance().isDevelopmentEnvironment();
	}

	@Override
	public boolean isDedicatedServer() {
		return FabricLoader.getInstance().getEnvironmentType() == EnvType.SERVER;
	}

	@Override
	public InputStream openModFile(String modId, String path) throws IOException {
		Optional<Path> file = FabricLoader.getInstance().getModContainer(modId).flatMap(mod -> mod.findPath(path));
		return file.isPresent() && Files.isRegularFile(file.get()) ? Files.newInputStream(file.get()) : null;
	}

	@Override
	public <T> List<T> getPlugins(String name, Class<T> type) {
		List<EntrypointContainer<T>> containers = FabricLoader.getInstance().getEntrypointContainers(name, type);
		return containers.stream()
			.map(container -> Map.entry(container.getProvider().getMetadata().getId(), container.getEntrypoint()))
			.sorted(Comparator.comparing((Map.Entry<String, T> plugin) -> !plugin.getKey().equals(Create.ID))
				.thenComparing(Map.Entry::getKey))
			.map(Map.Entry::getValue)
			.toList();
	}

	private static ModInfo info(ModContainer container) {
		ModMetadata metadata = container.getMetadata();
		String version = metadata.getVersion().getFriendlyString();
		int build = version.indexOf('+');
		return new ModInfo(metadata.getId(), metadata.getName(), build < 0 ? version : version.substring(0, build));
	}
}
