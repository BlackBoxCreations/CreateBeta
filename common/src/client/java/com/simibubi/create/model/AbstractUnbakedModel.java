/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package com.simibubi.create.model;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.client.resources.model.cuboid.ItemTransforms;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.resources.Identifier;

public abstract class AbstractUnbakedModel implements UnbakedModel {
	protected final StandardModelParameters parameters;

	protected AbstractUnbakedModel(StandardModelParameters parameters) {
		this.parameters = parameters;
	}

	@Nullable
	@Override
	public Boolean ambientOcclusion() {
		return parameters.ambientOcclusion();
	}

	@Nullable
	@Override
	public GuiLight guiLight() {
		return parameters.guiLight();
	}

	@Nullable
	@Override
	public ItemTransforms transforms() {
		return parameters.itemTransforms();
	}

	@Override
	public TextureSlots.Data textureSlots() {
		return parameters.textures();
	}

	@Nullable
	@Override
	public Identifier parent() {
		return parameters.parent();
	}
}
