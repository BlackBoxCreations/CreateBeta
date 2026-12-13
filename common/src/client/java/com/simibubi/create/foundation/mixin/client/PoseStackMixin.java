package com.simibubi.create.foundation.mixin.client;

import org.spongepowered.asm.mixin.Mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.infrastructure.pose.PoseStackAffineExtension;

/**
 * Gives every pose stack the rotate helpers at runtime. The class tweaker only injects the interface for the compiler
 * on NeoForge, so without this the released NeoForge jar throws NoSuchMethodError the first time one is called.
 */
@Mixin(PoseStack.class)
public abstract class PoseStackMixin implements PoseStackAffineExtension {
}
