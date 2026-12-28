/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package com.simibubi.create.model;

import java.util.HashMap;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.math.Transformation;

import net.minecraft.util.GsonHelper;
import net.minecraft.util.context.ContextKey;
import net.minecraft.util.context.ContextMap;

public final class NeoForgeModelProperties {
	private NeoForgeModelProperties() {
	}

	public static final ContextKey<Transformation> TRANSFORM = ContextKey.vanilla("transform");

	public static final ContextKey<Map<String, Boolean>> PART_VISIBILITY = ContextKey.vanilla("part_visibility");

	@Nullable
	public static Transformation deserializeRootTransform(JsonObject jsonObject, JsonDeserializationContext context) {
		if (jsonObject.has("transform")) {
			JsonElement transform = jsonObject.get("transform");
			return context.deserialize(transform, Transformation.class);
		}
		return null;
	}

	public static Map<String, Boolean> deserializePartVisibility(JsonObject jsonObject) {
		Map<String, Boolean> partVisibility = new HashMap<>();
		if (jsonObject.has("visibility")) {
			JsonObject visibility = GsonHelper.getAsJsonObject(jsonObject, "visibility");
			for (Map.Entry<String, JsonElement> part : visibility.entrySet()) {
				partVisibility.put(part.getKey(), part.getValue().getAsBoolean());
			}
		}
		return Map.copyOf(partVisibility);
	}

	public static void fillRootTransformProperty(
		ContextMap.Builder propertiesBuilder,
		@Nullable Transformation rootTransform
	) {
		if (rootTransform != null) {
			propertiesBuilder.set(TRANSFORM, rootTransform);
		}
	}

	public static void fillPartVisibilityProperty(
		ContextMap.Builder propertiesBuilder,
		Map<String, Boolean> partVisibility
	) {
		if (!partVisibility.isEmpty()) {
			Map<String, Boolean> visibility = propertiesBuilder.get(PART_VISIBILITY);
			if (visibility != null) {
				visibility = new HashMap<>(visibility);
				visibility.putAll(partVisibility);
			} else {
				visibility = partVisibility;
			}
			visibility = Map.copyOf(visibility);
			propertiesBuilder.set(PART_VISIBILITY, visibility);
		}
	}
}
