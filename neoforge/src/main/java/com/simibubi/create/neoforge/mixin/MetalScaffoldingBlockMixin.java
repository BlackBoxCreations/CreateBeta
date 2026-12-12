package com.simibubi.create.neoforge.mixin;

import org.spongepowered.asm.mixin.Mixin;

import com.simibubi.create.content.decoration.MetalScaffoldingBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.ScaffoldingBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Metal scaffolding climbs like vanilla scaffolding.
 */
@Mixin(MetalScaffoldingBlock.class)
public abstract class MetalScaffoldingBlockMixin extends ScaffoldingBlock {
	private MetalScaffoldingBlockMixin(Properties properties) {
		super(properties);
	}

	@Override
	public boolean isScaffolding(BlockState state, LevelReader level, BlockPos pos, LivingEntity entity) {
		return true;
	}
}
