package com.simibubi.create.foundation.mixin.client;

import org.spongepowered.asm.mixin.Mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.infrastructure.pose.PoseStackAffineExtension;

@Mixin(PoseStack.class)
public abstract class PoseStackMixin implements PoseStackAffineExtension {
}
