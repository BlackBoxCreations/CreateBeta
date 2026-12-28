package dev.engine_room.flywheel.backend.engine.uniform;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.multiplayer.ClientLevel;

public interface LevelInfoHolder {
	void flywheel$update(@Nullable ClientLevel level, float partialTick);

	int flywheel$ticks();

	int flywheel$levelDay();

	float flywheel$timeOfDay();

	int flywheel$skyLight();

	int flywheel$raining();

	int flywheel$thundering();

	float flywheel$thunderLevel();

	int flywheel$skyDarken();

	int flywheel$constantAmbientLight();

	int flywheel$dimensionId();
}
