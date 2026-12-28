package net.createmod.catnip.levelWrappers;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.LevelAccessor;

public class WorldHelper {
	@Nullable
	public static Identifier getDimensionID(LevelAccessor world) {
		return world.registryAccess().lookupOrThrow(Registries.DIMENSION_TYPE).getKey(world.dimensionType());
	}
}
