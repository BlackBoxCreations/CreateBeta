package com.simibubi.create;

import com.simibubi.create.content.trains.track.TrackMaterial;

import net.minecraft.resources.Identifier;


public class AllTrackMaterials {
	public static final TrackMaterial ANDESITE = new TrackMaterial(
		Identifier.fromNamespaceAndPath(Create.ID, "andesite"),
		() -> AllBlocks.TRACK.get()
	);

	public static void register() {
	}
}
