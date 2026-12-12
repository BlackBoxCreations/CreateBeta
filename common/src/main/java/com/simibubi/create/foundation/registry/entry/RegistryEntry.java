package com.simibubi.create.foundation.registry.entry;

import java.util.Objects;
import java.util.function.Supplier;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

/**
 * A registered object as Create's holders hand it out: the same shape as a Registrate entry, so code
 * written against {@code AllBlocks.SHAFT.get()} keeps working. Registration itself has already happened by the time an
 * entry exists; the entry only wraps the result.
 */
public class RegistryEntry<R, T extends R> implements Supplier<T> {
	private final Registry<R> registry;
	private final T value;

	public RegistryEntry(Registry<R> registry, T value) {
		this.registry = registry;
		this.value = Objects.requireNonNull(value, "registered value");
	}

	@Override
	public T get() {
		return value;
	}

	public Identifier getId() {
		return Objects.requireNonNull(registry.getKey(value), "not registered");
	}

	public ResourceKey<R> getKey() {
		return ResourceKey.create(registry.key(), getId());
	}

	public boolean is(Object other) {
		return value == other;
	}

	@Override
	public String toString() {
		return "RegistryEntry[" + getId() + "]";
	}
}
