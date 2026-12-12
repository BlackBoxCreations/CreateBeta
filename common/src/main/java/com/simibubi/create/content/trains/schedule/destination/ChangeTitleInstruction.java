package com.simibubi.create.content.trains.schedule.destination;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.content.trains.graph.DiscoveredPath;
import com.simibubi.create.content.trains.schedule.ScheduleRuntime;
import com.simibubi.create.content.trains.schedule.ScheduleRuntime.State;

import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;

public class ChangeTitleInstruction extends TextScheduleInstruction {
	public ChangeTitleInstruction(Identifier id) {
		super(id);
	}

	@Override
	public boolean supportsConditions() {
		return false;
	}

	public String getScheduleTitle() {
		return getLabelText();
	}

	@Override
	@Nullable
	public DiscoveredPath start(ScheduleRuntime runtime, Level level) {
		runtime.currentTitle = getScheduleTitle();
		runtime.state = State.PRE_TRANSIT;
		runtime.currentEntry++;
		return null;
	}
}
