package com.simibubi.create.foundation.mixin.client;

import org.jspecify.annotations.NonNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import com.mojang.blaze3d.vertex.PoseStack;

import dev.engine_room.flywheel.impl.extension.PoseStackExtension;
import dev.engine_room.flywheel.lib.transform.PoseTransformStack;

@Mixin(PoseStack.class)
public class PoseStackMixin implements PoseStackExtension {
	@Unique
	private PoseTransformStack flywheel$wrapper;

	@Override
	public @NonNull PoseTransformStack flywheel$transformStack() {
		if (flywheel$wrapper == null) {
			flywheel$wrapper = new PoseTransformStack((PoseStack) (Object) this);
		}
		return flywheel$wrapper;
	}
}
