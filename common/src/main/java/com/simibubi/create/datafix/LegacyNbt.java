package com.simibubi.create.datafix;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.UnaryOperator;

import com.mojang.datafixers.DataFixer;
import com.mojang.serialization.Dynamic;

import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.datafix.fixes.References;

/**
 * Small NBT edits shared by the converters that bring Create 6's 1.21.1 data into Create Beta's layout.
 */
final class LegacyNbt {
	private static final String[] DIRECTIONS = {"down", "up", "north", "south", "west", "east"};

	private LegacyNbt() {
	}

	static List<CompoundTag> compounds(CompoundTag parent, String key) {
		List<CompoundTag> result = new ArrayList<>();
		if (parent.get(key) instanceof ListTag list) {
			for (Tag entry : list) {
				if (entry instanceof CompoundTag compound) {
					result.add(compound);
				}
			}
		}
		return result;
	}

	static void mapList(CompoundTag parent, String key, UnaryOperator<Tag> mapper) {
		if (!(parent.get(key) instanceof ListTag list)) {
			return;
		}
		ListTag mapped = new ListTag();
		for (Tag entry : list) {
			mapped.add(mapper.apply(entry));
		}
		parent.put(key, mapped);
	}

	static Optional<String> uuidString(Tag tag) {
		if (tag instanceof IntArrayTag array && array.size() == 4) {
			return Optional.of(UUIDUtil.uuidFromIntArray(array.getAsIntArray()).toString());
		}
		return Optional.empty();
	}

	static CompoundTag keyValues(ListTag keys, ListTag values) {
		CompoundTag map = new CompoundTag();
		map.put("Keys", keys);
		map.put("Values", values);
		return map;
	}

	/**
	 * Lowercases an enum saved by name, the way Create 6 wrote them.
	 */
	static void lowercase(CompoundTag parent, String key) {
		if (parent.get(key) instanceof StringTag(String value)) {
			parent.putString(key, value.toLowerCase(Locale.ROOT));
		}
	}

	/**
	 * A direction saved as its 3D data value becomes its name.
	 */
	static void direction3D(CompoundTag parent, String key) {
		parent.getInt(key).ifPresent(value -> parent.putString(key, DIRECTIONS[Math.floorMod(value, 6)]));
	}

	/**
	 * A text component saved as a JSON string becomes a component, through vanilla's own fix.
	 */
	static void text(DataFixer fixer, CompoundTag parent, String key, int from, int to) {
		if (parent.get(key) instanceof StringTag json) {
			parent.put(key, fixer.update(References.TEXT_COMPONENT, new Dynamic<>(NbtOps.INSTANCE, (Tag) json), from, to).getValue());
		}
	}
}
