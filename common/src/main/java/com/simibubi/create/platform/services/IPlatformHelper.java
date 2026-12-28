package com.simibubi.create.platform.services;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.platform.Services;

/**
 * What Create asks the mod loader about itself and the other mods. Each loader ships one implementation, found
 * through {@link Services}.
 * <p>
 * Mixin plugins use this before the game's classes may be loaded, so neither this interface nor an implementation
 * may mention a Minecraft class. Hooks that need them go in {@link IGameHelper}.
 */
public interface IPlatformHelper {
	/**
	 * The loader's name, as shown in debug info.
	 */
	String getPlatformName();

	boolean isModLoaded(String modId);

	Optional<ModInfo> getMod(String modId);

	List<ModInfo> getMods();

	Path getGameDir();

	Path getConfigDir();

	boolean isDevelopmentEnvironment();

	boolean isDedicatedServer();

	/**
	 * Opens a file from a mod's own mod file through the loader, or returns null when there's no such file.
	 *
	 * @param path the path inside the mod file, like {@code createbeta/assets.manifest}
	 */
	@Nullable
	InputStream openModFile(String modId, String path) throws IOException;

	/**
	 * How many of the loader's fluid units make a millibucket: Fabric's droplets or NeoForge's millibuckets.
	 */
	int fluidUnitsPerMillibucket();

	/**
	 * How much fluid a bottle holds in the loader's fluid units.
	 */
	int fluidUnitsPerBottle();

	/**
	 * Whether a registry entry's load error is only the loader's marker for an entry its conditions turned off.
	 * The loader drops those itself; they aren't failures.
	 */
	boolean isSkippedRegistryEntry(Exception error);

	/**
	 * Addon plugins of the given type, Create's own first and the rest sorted by mod id.
	 */
	<T> List<T> getPlugins(String name, Class<T> type);

	/**
	 * What a loaded mod calls itself.
	 *
	 * @param version the friendly version, without build metadata
	 */
	record ModInfo(String id, String name, String version) {
	}
}
