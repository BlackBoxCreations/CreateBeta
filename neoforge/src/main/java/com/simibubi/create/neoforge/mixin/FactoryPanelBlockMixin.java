package com.simibubi.create.neoforge.mixin;

import org.spongepowered.asm.mixin.Mixin;

import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

/**
 * Breaking a factory panel with several gauges takes off the one being looked at first.
 */
@Mixin(FactoryPanelBlock.class)
public abstract class FactoryPanelBlockMixin extends Block {
	private FactoryPanelBlockMixin(Properties properties) {
		super(properties);
	}

	@Override
	public boolean onDestroyedByPlayer(
		BlockState state,
		Level level,
		BlockPos pos,
		Player player,
		ItemStack toolStack,
		boolean willHarvest,
		FluidState fluid
	) {
		if (!((FactoryPanelBlock) (Object) this).onDestroyedByPlayer(state, level, pos, player)) {
			return false;
		}
		if (level.isClientSide()) {
			return level.setBlock(pos, fluid.createLegacyBlock(), Block.UPDATE_ALL_IMMEDIATE);
		}
		return level.removeBlock(pos, false);
	}
}
