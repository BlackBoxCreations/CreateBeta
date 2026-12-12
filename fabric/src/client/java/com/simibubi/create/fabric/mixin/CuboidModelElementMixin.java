package com.simibubi.create.fabric.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import com.simibubi.create.model.NormalsModelElement;

import net.minecraft.client.resources.model.cuboid.CuboidModelElement;

@Mixin(CuboidModelElement.class)
public class CuboidModelElementMixin implements NormalsModelElement {
	@Unique
	private boolean normals;

	@Override
	public boolean create$calcNormals() {
		return normals;
	}

	@Override
	public void create$markNormals() {
		normals = true;
	}
}
