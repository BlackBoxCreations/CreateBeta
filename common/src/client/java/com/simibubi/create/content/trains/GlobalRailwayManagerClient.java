package com.simibubi.create.content.trains;

import com.simibubi.create.CreateClient;
import com.simibubi.create.content.kinetics.KineticDebugger;
import com.simibubi.create.content.trains.graph.TrackGraph;
import com.simibubi.create.content.trains.graph.TrackGraphVisualizer;
import com.simibubi.create.infrastructure.config.AllConfigsClient;

import net.minecraft.client.Minecraft;

public class GlobalRailwayManagerClient {
	public static void tickSignalOverlay(Minecraft mc) {
		if (!isTrackGraphDebugActive()) {
			for (TrackGraph trackGraph : CreateClient.RAILWAYS.trackNetworks.values()) {
				TrackGraphVisualizer.visualiseSignalEdgeGroups(mc, trackGraph);
			}
		}
	}

	public static void tick(Minecraft mc) {
		if (isTrackGraphDebugActive()) {
			for (TrackGraph trackGraph : CreateClient.RAILWAYS.trackNetworks.values()) {
				TrackGraphVisualizer.debugViewGraph(mc, trackGraph, isTrackGraphDebugExtended());
			}
		}
	}

	private static boolean isTrackGraphDebugActive() {
		return KineticDebugger.isF3DebugModeActive() && AllConfigsClient.client().showTrackGraphOnF3.get();
	}

	private static boolean isTrackGraphDebugExtended() {
		return AllConfigsClient.client().showExtendedTrackGraphOnF3.get();
	}
}
