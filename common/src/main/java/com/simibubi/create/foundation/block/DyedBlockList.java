package com.simibubi.create.foundation.block;

import java.util.Arrays;
import java.util.Iterator;

import com.simibubi.create.foundation.registry.entry.BlockEntry;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ColorCollection;

/**
 * One block per dye colour, looked up by colour. Wraps the {@link ColorCollection} the blocks were registered with.
 */
public class DyedBlockList<T extends Block> implements Iterable<BlockEntry<T>> {
	private static final DyeColor[] COLORS = DyeColor.values();

	private final BlockEntry<T>[] entries;

	@SuppressWarnings("unchecked")
	public DyedBlockList(ColorCollection<T> blocks) {
		entries = new BlockEntry[COLORS.length];
		for (DyeColor color : COLORS) {
			entries[color.ordinal()] = new BlockEntry<>(blocks.pick(color));
		}
	}

	public BlockEntry<T> get(DyeColor color) {
		return entries[color.ordinal()];
	}

	public boolean contains(Block block) {
		for (BlockEntry<T> entry : entries) {
			if (entry.is(block)) {
				return true;
			}
		}
		return false;
	}

	public BlockEntry<T>[] toArray() {
		return Arrays.copyOf(entries, entries.length);
	}

	@Override
	public Iterator<BlockEntry<T>> iterator() {
		return Arrays.asList(entries).iterator();
	}
}
