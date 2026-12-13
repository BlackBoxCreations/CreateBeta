package com.simibubi.create.content.decoration.encasing;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.simibubi.create.AllBlocks;

import net.minecraft.world.level.block.Block;

public class EncasingRegistry {
	private static final Map<Block, List<Block>> ENCASED_VARIANTS = new HashMap<>();

	/**
	 * <strong>This method must not be called before block registration is finished.</strong>
	 */
	public static <B extends Block & EncasableBlock, E extends Block & EncasedBlock, P> void addVariant(
		B encasable,
		E encased
	) {
		ENCASED_VARIANTS.computeIfAbsent(encasable, b -> new ArrayList<>()).add(encased);
	}

	public static List<Block> getVariants(Block block) {
		return ENCASED_VARIANTS.getOrDefault(block, Collections.emptyList());
	}

	public static void register() {
		addVariant(AllBlocks.SHAFT.get(), AllBlocks.ANDESITE_ENCASED_SHAFT.get());
		addVariant(AllBlocks.SHAFT.get(), AllBlocks.BRASS_ENCASED_SHAFT.get());
		addVariant(AllBlocks.COGWHEEL.get(), AllBlocks.ANDESITE_ENCASED_COGWHEEL.get());
		addVariant(AllBlocks.COGWHEEL.get(), AllBlocks.BRASS_ENCASED_COGWHEEL.get());
		addVariant(AllBlocks.LARGE_COGWHEEL.get(), AllBlocks.ANDESITE_ENCASED_LARGE_COGWHEEL.get());
		addVariant(AllBlocks.LARGE_COGWHEEL.get(), AllBlocks.BRASS_ENCASED_LARGE_COGWHEEL.get());
		addVariant(AllBlocks.FLUID_PIPE.get(), AllBlocks.ENCASED_FLUID_PIPE.get());
	}
}
