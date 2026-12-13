package com.simibubi.create;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.trains.track.ITrackBlock;
import com.simibubi.create.content.trains.track.StandardTrackBlockRenderer;
import com.simibubi.create.content.trains.track.TrackBlockRenderer;

public class AllTrackRenders {
	public static final Map<ITrackBlock, TrackBlockRenderer> ALL = new IdentityHashMap<>();

	@Nullable
	public static TrackBlockRenderer get(ITrackBlock block) {
		return ALL.get(block);
	}

	public static void register(ITrackBlock block, Supplier<TrackBlockRenderer> factory) {
		ALL.put(block, factory.get());
	}

	public static void register() {
		register(AllBlocks.TRACK.get(), StandardTrackBlockRenderer::new);
	}
}
