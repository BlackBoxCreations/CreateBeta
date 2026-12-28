package com.simibubi.create.datafix.fixes;

import org.jspecify.annotations.Nullable;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;

import net.minecraft.util.datafix.fixes.DataComponentRemainderFix;

public class SequencedAssemblyComponentFix extends DataComponentRemainderFix {
	public SequencedAssemblyComponentFix(Schema outputSchema) {
		super(outputSchema, "Create sequenced assembly progress", "create:sequenced_assembly", "create:sequenced_assembly_progress");
	}

	@Override
	protected <T> @Nullable Dynamic<T> fixComponent(Dynamic<T> input) {
		return input.get("progress").asNumber().result().map(progress -> input.createFloat(progress.floatValue())).orElse(null);
	}
}
