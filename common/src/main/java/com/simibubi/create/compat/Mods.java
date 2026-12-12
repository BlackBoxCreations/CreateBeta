package com.simibubi.create.compat;

import java.util.Locale;
import java.util.Optional;
import java.util.function.Supplier;

import com.simibubi.create.platform.Services;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

/**
 * For compatibility with and without another mod present, we have to define load conditions of the specific code
 */
public enum Mods {
	AETHER,
	AETHER_II,
	BETTEREND,
	COMPUTERCRAFT,
	CURIOS,
	DYNAMICTREES,
	JEI,
	FUNCTIONALSTORAGE,
	OCCULTISM,
	PACKETFIXER,
	SOPHISTICATEDBACKPACKS,
	SOPHISTICATEDSTORAGE,
	STORAGEDRAWERS,
	TCONSTRUCT,
	FRAMEDBLOCKS,
	XLPACKETS,
	MODERNUI,
	FTBCHUNKS,
	JOURNEYMAP,
	XAEROWORLDMAP,
	FTBLIBRARY,
	SODIUM,
	INVENTORYSORTER,
	FARMERSDELIGHT,
	RRV,
	TRINKETS_UPDATED;

	private final String id;
	private final boolean loaded;

	Mods() {
		id = name().toLowerCase(Locale.ROOT);
		loaded = Services.PLATFORM.isModLoaded(id);
	}

	/**
	 * @return the mod id
	 */
	public String id() {
		return id;
	}

	public Identifier rl(String path) {
		return Identifier.fromNamespaceAndPath(id, path);
	}

	public Block getBlock(String id) {
		return BuiltInRegistries.BLOCK.getValue(rl(id));
	}

	public Item getItem(String id) {
		return BuiltInRegistries.ITEM.getValue(rl(id));
	}

	/**
	 * @return a boolean of whether the mod is loaded or not based on mod id
	 */
	public boolean isLoaded() {
		return loaded;
	}

	public boolean contains(ItemLike entry) {
		if (!isLoaded()) {
			return false;
		}
		Item asItem = entry.asItem();
		return asItem != null && BuiltInRegistries.ITEM.getKey(asItem).getNamespace().equals(id);
	}

	/**
	 * Runs the supplier only when this mod is installed, so the inner supplier's class never loads without it.
	 */
	public <T> Optional<T> runIfInstalled(Supplier<Supplier<T>> toRun) {
		if (isLoaded()) {
			return Optional.of(toRun.get().get());
		}
		return Optional.empty();
	}

	/**
	 * Runs the task only when this mod is installed, so the task's class never loads without it.
	 */
	public void executeIfInstalled(Supplier<Runnable> toExecute) {
		if (isLoaded()) {
			toExecute.get().run();
		}
	}
}
