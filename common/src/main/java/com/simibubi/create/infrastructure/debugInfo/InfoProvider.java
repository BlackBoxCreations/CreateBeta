package com.simibubi.create.infrastructure.debugInfo;

import java.util.Objects;

import org.jspecify.annotations.Nullable;

import net.minecraft.world.entity.player.Player;

@FunctionalInterface
public interface InfoProvider {
	@Nullable String getInfo(@Nullable Player player);

	default String getInfoSafe(@Nullable Player player) {
		try {
			return Objects.toString(getInfo(player));
		} catch (Throwable t) {
			StringBuilder builder = new StringBuilder("Error getting information!");
			builder.append(' ').append(t.getMessage());
			for (StackTraceElement element : t.getStackTrace()) {
				builder.append('\n').append("\t").append(element.toString());
			}
			return builder.toString();
		}
	}
}
