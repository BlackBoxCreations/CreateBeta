package dev.engine_room.vanillin.config;

import java.util.Objects;
import java.util.function.Predicate;

import org.jspecify.annotations.Nullable;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer.Factory;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class BlockEntityVisualizerBuilder<T extends BlockEntity> {
	private final Configurator configurator;
	private final BlockEntityType<T> type;
	@Nullable
	private Factory<T> visualFactory;
	@Nullable
	private Predicate<T> skipVanillaRender;

	public BlockEntityVisualizerBuilder(Configurator configurator, BlockEntityType<T> type) {
		this.configurator = configurator;
		this.type = type;
	}

	public BlockEntityVisualizerBuilder<T> factory(Factory<T> visualFactory) {
		this.visualFactory = visualFactory;
		return this;
	}

	public BlockEntityVisualizerBuilder<T> skipVanillaRender(Predicate<T> skipVanillaRender) {
		this.skipVanillaRender = skipVanillaRender;
		return this;
	}

	public BlockEntityVisualizerBuilder<T> neverSkipVanillaRender() {
		skipVanillaRender = blockEntity -> false;
		return this;
	}

	public SimpleBlockEntityVisualizer<T> apply(boolean enabledByDefault) {
		Objects.requireNonNull(visualFactory, "Visual factory cannot be null!");
		if (skipVanillaRender == null) {
			skipVanillaRender = blockEntity -> true;
		}

		SimpleBlockEntityVisualizer<T> visualizer = new SimpleBlockEntityVisualizer<>(visualFactory, skipVanillaRender);
		configurator.register(type, visualizer, enabledByDefault);

		return visualizer;
	}
}
