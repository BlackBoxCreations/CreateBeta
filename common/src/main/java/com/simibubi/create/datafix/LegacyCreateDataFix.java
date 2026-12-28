package com.simibubi.create.datafix;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.mojang.datafixers.DSL.TypeReference;
import com.mojang.datafixers.DataFixer;
import com.mojang.serialization.Dynamic;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.datafix.fixes.References;

public final class LegacyCreateDataFix {
	private static final int TYPED_SINCE = 4440;
	private static final Set<String> BLOCK_STATE_KEYS = Set.of("Name", "Properties");
	private static final Set<String> NAMESPACES = ConcurrentHashMap.newKeySet();

	static {
		addNamespace("create");
	}

	private LegacyCreateDataFix() {
	}

	public static void upgrade(DataFixer fixer, CompoundTag root, int from, int to) {
		if (from >= TYPED_SINCE || from >= to) {
			return;
		}
		scan(fixer, root, from, to);
	}

	public static void addNamespace(String namespace) {
		NAMESPACES.add(namespace);
	}

	private static void scan(DataFixer fixer, Tag tag, int from, int to) {
		if (tag instanceof CompoundTag compound) {
			if (isItemStack(compound)) {
				fixComponents(fixer, compound, from, to);
			} else if (isCreate(compound)) {
				walkChildren(fixer, compound, from, to);
			} else {
				LegacyLayouts.vanillaCompound(compound);
				for (String key : List.copyOf(compound.keySet())) {
					scan(fixer, compound.get(key), from, to);
				}
			}
		} else if (tag instanceof ListTag list) {
			for (Tag child : list) {
				scan(fixer, child, from, to);
			}
		}
	}

	public static boolean isLegacy(int from) {
		return from < TYPED_SINCE;
	}

	public static CompoundTag upgradeSavedData(DataFixer fixer, Identifier id, CompoundTag file, int from, int to) {
		Tag data = file.get("data");
		if (data != null) {
			Tag fixed = fix(fixer, data, from, to);
			if (id.getPath().equals("logistics") && fixed instanceof CompoundTag compound) {
				fixed = logistics(compound);
			} else if (id.getPath().equals("tracks") && fixed instanceof CompoundTag compound) {
				LegacyRailwayData.upgrade(fixer, compound, from, to);
			}
			file.put("data", fixed);
		}
		NbtUtils.addDataVersion(file, to);
		return file;
	}

	private static Tag logistics(CompoundTag data) {
		ListTag networks = data.getListOrEmpty("LogisticsNetworks");
		for (Tag entry : networks) {
			if (!(entry instanceof CompoundTag network)) {
				continue;
			}
			ListTag links = new ListTag();
			for (Tag linkTag : network.getListOrEmpty("Links")) {
				if (linkTag instanceof CompoundTag link && link.get("Pos") != null) {
					CompoundTag pos = new CompoundTag();
					pos.putString("dimension", link.getStringOr("Dim", "minecraft:overworld"));
					pos.put("pos", link.get("Pos"));
					links.add(pos);
				}
			}
			network.put("Links", links);
		}
		return networks;
	}

	private static boolean isCreate(CompoundTag tag) {
		return tag.getString("id").map(id -> NAMESPACES.contains(id.substring(0, Math.max(id.indexOf(':'), 0)))).orElse(false);
	}

	private static boolean isItemStack(CompoundTag tag) {
		return tag.getString("id").isPresent() && tag.get("count") instanceof NumericTag;
	}

	private static boolean isBlockState(CompoundTag tag) {
		return tag.getString("Name").isPresent() && BLOCK_STATE_KEYS.containsAll(tag.keySet());
	}

	private static Tag fix(DataFixer fixer, Tag tag, int from, int to) {
		if (tag instanceof CompoundTag compound) {
			if (isItemStack(compound)) {
				return fixItem(fixer, compound, from, to);
			}
			if (isBlockState(compound)) {
				return update(fixer, References.BLOCK_STATE, compound, from, to);
			}
			LegacyFluidUnits.compound(compound);
			walkChildren(fixer, compound, from, to);
		} else if (tag instanceof ListTag list) {
			for (int i = 0; i < list.size(); i++) {
				Tag child = list.get(i);
				Tag fixed = fix(fixer, child, from, to);
				if (fixed != child) {
					list.set(i, fixed);
				}
			}
		}
		return tag;
	}

	private static void walkChildren(DataFixer fixer, CompoundTag compound, int from, int to) {
		for (String key : List.copyOf(compound.keySet())) {
			Tag child = compound.get(key);
			Tag fixed = key.equals("Passengers") && child instanceof ListTag list ? fixPassengers(fixer, list, from, to) : fix(fixer, child, from, to);
			if (fixed != child) {
				compound.put(key, fixed);
			}
		}
		if (isCreate(compound)) {
			LegacyFluidUnits.blockEntity(compound);
			LegacyLayouts.convert(fixer, compound, from, to);
		} else {
			LegacyLayouts.vanillaCompound(compound);
		}
	}

	private static Tag fixPassengers(DataFixer fixer, ListTag list, int from, int to) {
		for (int i = 0; i < list.size(); i++) {
			if (!(list.get(i) instanceof CompoundTag entity)) {
				continue;
			}
			if (isCreate(entity)) {
				walkChildren(fixer, entity, from, to);
			} else {
				list.set(i, update(fixer, References.ENTITY, entity, from, to));
			}
		}
		return list;
	}

	private static Tag fixItem(DataFixer fixer, CompoundTag stack, int from, int to) {
		Tag fixed = update(fixer, References.ITEM_STACK, stack, from, to);
		if (fixed instanceof CompoundTag result) {
			fixComponents(fixer, result, from, to);
		}
		return fixed;
	}

	private static void fixComponents(DataFixer fixer, CompoundTag stack, int from, int to) {
		stack.getCompound("components").ifPresent(components -> {
			for (String key : List.copyOf(components.keySet())) {
				Tag child = components.get(key);
				if (!key.startsWith("minecraft:")) {
					Tag inner = fix(fixer, child, from, to);
					if (inner != child) {
						components.put(key, inner);
					}
					if (key.equals("create:minecart_contraption_data") && inner instanceof CompoundTag data) {
						LegacyLayouts.minecartContraptionItem(data);
					}
				} else {
					scan(fixer, child, from, to);
				}
			}
		});
	}

	private static Tag update(DataFixer fixer, TypeReference type, Tag tag, int from, int to) {
		return fixer.update(type, new Dynamic<>(NbtOps.INSTANCE, tag), from, to).getValue();
	}
}
