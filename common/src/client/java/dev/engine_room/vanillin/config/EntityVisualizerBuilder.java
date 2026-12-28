package dev.engine_room.vanillin.config;

import java.util.Objects;
import java.util.function.Predicate;

import org.jspecify.annotations.Nullable;

import dev.engine_room.flywheel.lib.visualization.SimpleEntityVisualizer;
import dev.engine_room.flywheel.lib.visualization.SimpleEntityVisualizer.Factory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

public final class EntityVisualizerBuilder<T extends Entity> {
	private final Configurator configurator;
	private final EntityType<T> type;
	@Nullable
	private Factory<T> visualFactory;
	@Nullable
	private Predicate<T> skipVanillaRender;

	public EntityVisualizerBuilder(Configurator configurator, EntityType<T> type) {
		this.configurator = configurator;
		this.type = type;
	}

	public EntityVisualizerBuilder<T> factory(Factory<T> visualFactory) {
		this.visualFactory = visualFactory;
		return this;
	}

	public EntityVisualizerBuilder<T> skipVanillaRender(Predicate<T> skipVanillaRender) {
		this.skipVanillaRender = skipVanillaRender;
		return this;
	}

	public EntityVisualizerBuilder<T> neverSkipVanillaRender() {
		skipVanillaRender = entity -> false;
		return this;
	}

	public SimpleEntityVisualizer<T> apply(boolean enabledByDefault) {
		Objects.requireNonNull(visualFactory, "Visual factory cannot be null!");
		if (skipVanillaRender == null) {
			skipVanillaRender = entity -> true;
		}

		SimpleEntityVisualizer<T> visualizer = new SimpleEntityVisualizer<>(visualFactory, skipVanillaRender);
		configurator.register(type, visualizer, enabledByDefault);

		return visualizer;
	}
}
