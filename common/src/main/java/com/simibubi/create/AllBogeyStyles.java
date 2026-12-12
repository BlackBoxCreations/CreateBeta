package com.simibubi.create;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import com.simibubi.create.content.trains.bogey.AllBogeySizes;
import com.simibubi.create.content.trains.bogey.BogeyStyle;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;


public class AllBogeyStyles {
	public static final Map<Identifier, BogeyStyle> BOGEY_STYLES = new HashMap<>();
	public static final Map<Identifier, Map<Identifier, BogeyStyle>> CYCLE_GROUPS = new HashMap<>();
	private static final Map<Identifier, BogeyStyle> EMPTY_GROUP = Collections.emptyMap();

	public static final Identifier STANDARD_CYCLE_GROUP = Identifier.fromNamespaceAndPath(Create.ID, "standard");

	public static final BogeyStyle STANDARD = builder(
		"standard",
		STANDARD_CYCLE_GROUP
	).displayName(Component.translatable("create.bogey.style.standard"))
		.size(AllBogeySizes.SMALL, AllBlocks.SMALL_BOGEY.get()).size(AllBogeySizes.LARGE, AllBlocks.LARGE_BOGEY.get()).build();

	public static Map<Identifier, BogeyStyle> getCycleGroup(Identifier cycleGroup) {
		return CYCLE_GROUPS.getOrDefault(cycleGroup, EMPTY_GROUP);
	}

	private static BogeyStyle.Builder builder(String name, Identifier cycleGroup) {
		return new BogeyStyle.Builder(Identifier.fromNamespaceAndPath(Create.ID, name), cycleGroup);
	}

	public static void register() {
	}
}
