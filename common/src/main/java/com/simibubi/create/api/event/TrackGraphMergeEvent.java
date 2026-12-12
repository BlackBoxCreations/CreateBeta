package com.simibubi.create.api.event;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.simibubi.create.content.trains.graph.TrackGraph;

/**
 * Fired when two track networks get joined into one, just before everything on the old graph moves to the new one.
 * Addons that keep their own data per graph can move it over here. Register a listener with {@link #listen}.
 */
public record TrackGraphMergeEvent(TrackGraph mergedFrom, TrackGraph mergedInto) {
	private static final List<Listener> LISTENERS = new CopyOnWriteArrayList<>();

	public static void listen(Listener listener) {
		LISTENERS.add(listener);
	}

	public static void fire(TrackGraph from, TrackGraph into) {
		if (LISTENERS.isEmpty()) {
			return;
		}
		TrackGraphMergeEvent event = new TrackGraphMergeEvent(from, into);
		for (Listener listener : LISTENERS) {
			listener.onMerge(event);
		}
	}

	@FunctionalInterface
	public interface Listener {
		void onMerge(TrackGraphMergeEvent event);
	}
}
