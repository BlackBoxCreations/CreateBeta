package com.simibubi.create.fabric.mixin;

import org.jspecify.annotations.NonNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.simibubi.create.foundation.utility.CreateResourceReloader;

import net.fabricmc.fabric.impl.resource.FabricResourceReloader;
import net.minecraft.resources.Identifier;

@SuppressWarnings("UnstableApiUsage")
@Mixin(CreateResourceReloader.class)
public abstract class ReloadListenerMixin implements FabricResourceReloader {
	@Shadow(remap = false)
	public abstract Identifier getId();

	@Override
	public @NonNull Identifier fabric$getId() {
		return getId();
	}
}
