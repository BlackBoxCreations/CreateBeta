package com.simibubi.create.neoforge.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.resources.RegistryLoadTask;

@Mixin(RegistryLoadTask.class)
public interface RegistryLoadTaskAccessor {
	@Accessor("SKIPPED_CONDITIONAL_ELEMENT_MARKER")
	static Exception getSkippedConditionalMarker() {
		throw new AssertionError();
	}

	@Accessor("SKIPPED_ELEMENT_MARKER")
	static Exception getSkippedMarker() {
		throw new AssertionError();
	}
}
