package com.simibubi.create.foundation.block.connected;

import static com.simibubi.create.foundation.block.connected.RectangleCTType.MAP;
import static com.simibubi.create.foundation.block.connected.RectangleCTType.SIZE;

import com.simibubi.create.Create;

import net.minecraft.resources.Identifier;

public class RectangleWithOriginalCTType extends CTType {
	public RectangleWithOriginalCTType() {
		super(Identifier.fromNamespaceAndPath(Create.ID, "rectangle_with_original"), SIZE, AXIS_ALIGNED);
	}

	@Override
	public int getTextureIndex(int context) {
		return MAP[context & AXIS_ALIGNED_FLAGS];
	}

	@Override
	public boolean replaceOriginal() {
		return true;
	}
}
