package com.simibubi.create.datafix.fixes;

import org.jspecify.annotations.Nullable;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;

import net.minecraft.util.datafix.fixes.DataComponentRemainderFix;

/**
 * Create 6 kept a half-assembled item's state as {@code create:sequenced_assembly} ({@code {id, step, progress}});
 * Create Beta only keeps the progress fraction, which means the same thing, under its own component.
 */
public class SequencedAssemblyComponentFix extends DataComponentRemainderFix {
	public SequencedAssemblyComponentFix(Schema outputSchema) {
		super(outputSchema, "Create sequenced assembly progress", "create:sequenced_assembly", "create:sequenced_assembly_progress");
	}

	@Override
	protected <T> @Nullable Dynamic<T> fixComponent(Dynamic<T> input) {
		return input.get("progress").asNumber().result().map(progress -> input.createFloat(progress.floatValue())).orElse(null);
	}
}
