package com.simibubi.create.content.trains.schedule.destination;

import java.util.ArrayList;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.graph.DiscoveredPath;
import com.simibubi.create.content.trains.graph.EdgePointType;
import com.simibubi.create.content.trains.schedule.ScheduleRuntime;
import com.simibubi.create.content.trains.station.GlobalStation;

import net.createmod.catnip.data.Glob;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;

public class DestinationInstruction extends TextScheduleInstruction {
	public DestinationInstruction(Identifier id) {
		super(id);
	}

	@Override
	public boolean supportsConditions() {
		return true;
	}

	public String getFilter() {
		return getLabelText();
	}

	public String getFilterForRegex() {
		return Glob.toRegexPattern(getFilter(), "");
	}

	@Override
	@Nullable
	public DiscoveredPath start(ScheduleRuntime runtime, Level level) {
		String regex = getFilterForRegex();
		boolean anyMatch = false;
		ArrayList<GlobalStation> validStations = new ArrayList<>();
		Train train = runtime.train;

		if (!train.hasForwardConductor() && !train.hasBackwardConductor()) {
			train.status.missingConductor();
			runtime.startCooldown();
			return null;
		}


		for (GlobalStation globalStation : train.graph.getPoints(EdgePointType.STATION)) {
			if (!globalStation.name.matches(regex)) {
				continue;
			}
			anyMatch = true;
			validStations.add(globalStation);
		}

		DiscoveredPath best = train.navigation.findPathTo(validStations, Double.MAX_VALUE);
		if (best == null) {
			if (anyMatch) {
				train.status.failedNavigation();
			} else {
				train.status.failedNavigationNoTarget(getFilter());
			}
			runtime.startCooldown();
			return null;
		}

		return best;
	}

}