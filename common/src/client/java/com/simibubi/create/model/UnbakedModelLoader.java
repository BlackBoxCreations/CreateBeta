/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package com.simibubi.create.model;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

import net.minecraft.client.resources.model.UnbakedModel;

public interface UnbakedModelLoader<T extends UnbakedModel> {
	T read(JsonObject jsonObject, JsonDeserializationContext deserializationContext) throws JsonParseException;
}
