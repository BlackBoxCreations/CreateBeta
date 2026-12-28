package com.simibubi.create.api.entity;

import com.simibubi.create.infrastructure.player.FakePlayerEntity;
import com.simibubi.create.platform.services.IGameHelper;

import net.minecraft.world.entity.Entity;

public interface FakePlayerHandler {
	static boolean has(Entity player) {
		return player instanceof FakePlayerEntity || IGameHelper.INSTANCE.isLoaderFakePlayer(player);
	}
}
