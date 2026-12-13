package com.simibubi.create.datafix;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import com.mojang.datafixers.DataFixer;

import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

/**
 * Rewrites the train network Create 6 saved on 1.21.1 ({@code create_tracks.dat}) into the layout Create Beta reads.
 * Only the parts whose shape changed are touched; everything else is already readable as it is.
 */
final class LegacyRailwayData {
	private static final List<String> CURVE_KEYS = List.of(
		"Positions",
		"Starts",
		"Axes",
		"Normals",
		"Primary",
		"Girder",
		"Smoothing"
	);

	private LegacyRailwayData() {
	}

	static void upgrade(DataFixer fixer, CompoundTag data, int from, int to) {
		LegacyNbt.mapList(data, "DimensionPalette", entry -> entry instanceof CompoundTag dimension ? dimension.get("Id") : entry);
		for (CompoundTag graph : LegacyNbt.compounds(data, "RailGraphs")) {
			graph(graph);
		}
		for (CompoundTag group : LegacyNbt.compounds(data, "SignalBlocks")) {
			signalGroup(group);
		}
		for (CompoundTag train : LegacyNbt.compounds(data, "Trains")) {
			train(fixer, train, from, to);
		}
	}

	private static void graph(CompoundTag graph) {
		for (CompoundTag node : LegacyNbt.compounds(graph, "Nodes")) {
			for (CompoundTag connection : LegacyNbt.compounds(node, "Connections")) {
				connection.getCompound("EdgeData").ifPresent(LegacyRailwayData::curve);
			}
		}
		graph.getCompound("Points").ifPresent(points -> {
			for (CompoundTag signal : LegacyNbt.compounds(points, "create:signal")) {
				signalTiles(signal, "Tiles1");
				signalTiles(signal, "Tiles2");
			}
			for (CompoundTag station : LegacyNbt.compounds(points, "create:station")) {
				stationPorts(station);
			}
		});
	}

	/**
	 * Create 6 wrote a curved edge's bezier fields straight into the edge; Beta keeps them in their own compound.
	 */
	private static void curve(CompoundTag edge) {
		if (edge.get("Positions") == null || edge.get("BezierConnection") != null) {
			return;
		}
		CompoundTag bezier = new CompoundTag();
		for (String key : CURVE_KEYS) {
			Tag value = edge.get(key);
			if (value != null) {
				bezier.put(key, value);
				edge.remove(key);
			}
		}
		Tag material = edge.get("Material");
		if (material != null) {
			bezier.put("Material", material.copy());
		}
		edge.put("BezierConnection", bezier);
	}

	private static void signalTiles(CompoundTag signal, String key) {
		if (!(signal.get(key) instanceof ListTag tiles)) {
			return;
		}
		ListTag keys = new ListTag();
		ListTag values = new ListTag();
		for (Tag entry : tiles) {
			if (entry instanceof CompoundTag tile && tile.get("Pos") != null) {
				keys.add(tile.get("Pos"));
				values.add(ByteTag.valueOf(tile.getBooleanOr("Power", false)));
			}
		}
		signal.put(key, LegacyNbt.keyValues(keys, values));
	}

	private static void stationPorts(CompoundTag station) {
		if (!(station.get("Ports") instanceof ListTag ports)) {
			return;
		}
		ListTag keys = new ListTag();
		ListTag values = new ListTag();
		for (Tag entry : ports) {
			if (!(entry instanceof CompoundTag port) || port.get("Pos") == null) {
				continue;
			}
			CompoundTag converted = new CompoundTag();
			converted.putString("address", port.getStringOr("Address", ""));
			converted.put("offlineBuffer", itemHandler(port.getCompoundOrEmpty("OfflineBuffer")));
			converted.putBoolean("primed", port.getBooleanOr("Primed", false));
			converted.putBoolean("restoring", false);
			keys.add(port.get("Pos"));
			values.add(converted);
		}
		station.put("Ports", LegacyNbt.keyValues(keys, values));
	}

	private static CompoundTag itemHandler(CompoundTag old) {
		List<CompoundTag> items = new ArrayList<>(LegacyNbt.compounds(old, "Items"));
		items.sort(Comparator.comparingInt(item -> item.getIntOr("Slot", 0)));
		ListTag stacks = new ListTag();
		for (CompoundTag item : items) {
			CompoundTag stack = item.copy();
			stack.remove("Slot");
			stacks.add(stack);
		}
		CompoundTag handler = new CompoundTag();
		handler.putInt("Size", old.getIntOr("Size", Math.max(1, items.size())));
		handler.put("Stacks", stacks);
		return handler;
	}

	private static void signalGroup(CompoundTag group) {
		LegacyNbt.uuidString(group.get("Id")).ifPresent(id -> group.putString("Id", id));
		if (group.get("Connected") instanceof ListTag connected) {
			CompoundTag map = new CompoundTag();
			for (Tag entry : connected) {
				if (entry instanceof CompoundTag pair) {
					Optional<String> key = LegacyNbt.uuidString(pair.get("Key"));
					Optional<String> value = LegacyNbt.uuidString(pair.get("Value"));
					if (key.isPresent() && value.isPresent()) {
						map.putString(key.get(), value.get());
					}
				}
			}
			group.put("Connected", map);
		}
	}

	private static void train(DataFixer fixer, CompoundTag train, int from, int to) {
		LegacyNbt.text(fixer, train, "Name", from, to);
		LegacyNbt.mapList(train, "ReservedSignalBlocks", LegacyRailwayData::unwrapId);
		LegacyNbt.mapList(train, "OccupiedObservers", LegacyRailwayData::unwrapId);
		for (CompoundTag carriage : LegacyNbt.compounds(train, "Carriages")) {
			for (CompoundTag positioning : LegacyNbt.compounds(carriage, "EntityPositioning")) {
				LegacyNbt.mapList(positioning, "RotationAnchors", LegacyRailwayData::unwrapVector);
			}
		}
		train.getCompound("Navigation").ifPresent(navigation -> LegacyNbt.mapList(
			navigation,
			"Path",
			entry -> entry instanceof CompoundTag step && step.get("Nodes") != null ? step.get("Nodes") : entry
		));
	}

	private static Tag unwrapId(Tag entry) {
		return entry instanceof CompoundTag wrapped && wrapped.get("Id") != null ? wrapped.get("Id") : entry;
	}

	private static Tag unwrapVector(Tag entry) {
		return entry instanceof CompoundTag wrapped && wrapped.get("V") != null ? wrapped.get("V") : entry;
	}
}
