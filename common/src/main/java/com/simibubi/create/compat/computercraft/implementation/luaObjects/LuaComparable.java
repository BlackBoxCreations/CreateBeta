package com.simibubi.create.compat.computercraft.implementation.luaObjects;

import java.util.Map;

import org.jspecify.annotations.Nullable;

public interface LuaComparable {
	@Nullable Map<?, ?> getTableRepresentation();
}

