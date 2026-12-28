package com.simibubi.create.content.trains.bogey;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.content.trains.bogey.BogeyBlockEntityRenderer.BogeyRenderState;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.CardinalLighting;

public interface BogeyRenderer {
	BogeyRenderState getRenderData(
		CompoundTag bogeyData,
		float wheelAngle,
		float tickProgress,
		int light,
		@Nullable CardinalLighting cardinalLighting,
		boolean inContraption
	);
}
