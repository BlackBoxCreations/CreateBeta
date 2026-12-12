package com.simibubi.create;

import com.simibubi.create.api.behaviour.spouting.BlockSpoutingBehaviour;
import com.simibubi.create.api.behaviour.spouting.CauldronSpoutingBehavior;
import com.simibubi.create.api.behaviour.spouting.StateChangingBehavior;
import com.simibubi.create.infrastructure.fluids.FluidUnits;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

public class AllBlockSpoutingBehaviours {
	public static final BlockSpoutingBehaviour MUD = StateChangingBehavior.setTo(
		250 * FluidUnits.MB,
		AllBlockSpoutingBehaviours::isWater,
		Blocks.MUD
	);
	public static final BlockSpoutingBehaviour FARMLAND = StateChangingBehavior.incrementingState(
		100 * FluidUnits.MB,
		AllBlockSpoutingBehaviours::isWater,
		FarmlandBlock.MOISTURE
	);
	public static final BlockSpoutingBehaviour WATER_CAULDRON = StateChangingBehavior.incrementingState(
		FluidUnits.BOTTLE,
		AllBlockSpoutingBehaviours::isWater,
		LayeredCauldronBlock.LEVEL
	);
	public static final CauldronSpoutingBehavior CAULDRON = new CauldronSpoutingBehavior();

	private static boolean isWater(Fluid fluid) {
		return fluid.isSame(Fluids.WATER);
	}

	public static void register() {
		BlockSpoutingBehaviour.BY_BLOCK.register(Blocks.DIRT, MUD);
		BlockSpoutingBehaviour.BY_BLOCK.register(Blocks.COARSE_DIRT, MUD);
		BlockSpoutingBehaviour.BY_BLOCK.register(Blocks.ROOTED_DIRT, MUD);
		BlockSpoutingBehaviour.BY_BLOCK.register(Blocks.FARMLAND, FARMLAND);
		BlockSpoutingBehaviour.BY_BLOCK.register(Blocks.WATER_CAULDRON, WATER_CAULDRON);
		BlockSpoutingBehaviour.BY_BLOCK.register(Blocks.CAULDRON, CAULDRON);
	}
}
