package com.simibubi.create.content.contraptions.mounted;

import java.util.Locale;
import java.util.function.Supplier;

import com.simibubi.create.AllBlocks;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public enum CartAssembleRailType implements StringRepresentable {

	REGULAR(Blocks.RAIL),
	POWERED_RAIL(Blocks.POWERED_RAIL),
	DETECTOR_RAIL(Blocks.DETECTOR_RAIL),
	ACTIVATOR_RAIL(Blocks.ACTIVATOR_RAIL),
	CONTROLLER_RAIL(AllBlocks.CONTROLLER_RAIL.get());

	private final Supplier<Block> railBlockSupplier;
	private final Supplier<Item> railItemSupplier;

	CartAssembleRailType(Block block) {
		railBlockSupplier = () -> block;
		railItemSupplier = block::asItem;
	}

	public Block getBlock() {
		return railBlockSupplier.get();
	}

	public Item getItem() {
		return railItemSupplier.get();
	}

	public boolean matches(BlockState rail) {
		return rail.getBlock() == railBlockSupplier.get();
	}

	@Override
	public String getSerializedName() {
		return name().toLowerCase(Locale.ROOT);
	}

}
