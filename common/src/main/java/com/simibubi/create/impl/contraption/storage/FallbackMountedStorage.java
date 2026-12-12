package com.simibubi.create.impl.contraption.storage;

import java.util.Optional;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.AllMountedStorageTypes;
import com.simibubi.create.api.contraption.storage.item.simple.SimpleMountedStorage;
import com.simibubi.create.infrastructure.items.ItemStackHandler;

import net.minecraft.world.Container;

/**
 * A fallback mounted storage impl that will try to be used when no type is
 * registered for a block. This requires that the mounted block provide an item handler
 * whose class is exactly {@link ItemStackHandler}.
 */
public class FallbackMountedStorage extends SimpleMountedStorage {
	public static final MapCodec<FallbackMountedStorage> CODEC = codec(FallbackMountedStorage::new);

	public FallbackMountedStorage(Container handler) {
		super(AllMountedStorageTypes.FALLBACK, handler);
	}

	@Override
	protected Optional<Container> validate(Container handler) {
		return super.validate(handler).filter(FallbackMountedStorage::isValid);
	}

	public static boolean isValid(Container handler) {
		return handler.getClass() == ItemStackHandler.class;
	}
}
