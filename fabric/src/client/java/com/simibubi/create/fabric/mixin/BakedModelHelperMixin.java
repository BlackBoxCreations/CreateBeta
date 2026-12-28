package com.simibubi.create.fabric.mixin;

import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

import com.simibubi.create.foundation.model.BakedModelHelper;

import net.minecraft.client.resources.model.geometry.BakedQuad;

@Mixin(BakedModelHelper.class)
public class BakedModelHelperMixin {
	@Overwrite(remap = false)
	public static void setNormals(BakedQuad quad, Vector3f normal) {
	}

	@Overwrite(remap = false)
	public static void setNormals(BakedQuad quad, BakedQuad target) {
	}
}
