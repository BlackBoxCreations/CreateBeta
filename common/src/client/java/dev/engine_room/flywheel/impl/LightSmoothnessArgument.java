package dev.engine_room.flywheel.impl;

import dev.engine_room.flywheel.backend.compile.LightSmoothness;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.arguments.StringRepresentableArgument;

public class LightSmoothnessArgument extends StringRepresentableArgument<LightSmoothness> {
	public static final LightSmoothnessArgument INSTANCE = new LightSmoothnessArgument();
	public static final SerializableArgument.Type<LightSmoothnessArgument> TYPE = SerializableArgument.singletonType(INSTANCE);

	public LightSmoothnessArgument() {
		super(LightSmoothness.CODEC, LightSmoothness::values);
	}

	@Override
	public SerializableArgument.Type<LightSmoothnessArgument> type() {
		return TYPE;
	}
}
