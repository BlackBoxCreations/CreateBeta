package com.simibubi.create.foundation.gui.render;

import org.joml.Matrix3x2f;
import org.jspecify.annotations.Nullable;

import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;

public record SawRenderState(Matrix3x2f pose, int x0, int y0,
							 ScreenRectangle bounds) implements PictureInPictureRenderState {
	public SawRenderState(Matrix3x2f pose, int x, int y) {
		this(pose, x, y, new ScreenRectangle(x, y, 33, 33).transformMaxBounds(pose));
	}

	@Override
	public int x1() {
		return x0 + 33;
	}

	@Override
	public int y1() {
		return y0 + 33;
	}

	@Override
	public float scale() {
		return 25;
	}

	@Override
	public @Nullable ScreenRectangle scissorArea() {
		return null;
	}
}
