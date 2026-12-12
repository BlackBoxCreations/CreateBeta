package com.simibubi.create.neoforge.mixin;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

import com.simibubi.create.content.decoration.copycat.CopycatBlock;
import com.simibubi.create.content.logistics.depot.EjectorBlock;
import com.simibubi.create.foundation.block.SlipperinessControlBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Hands NeoForge's friction hook to blocks whose friction depends on where they are.
 */
@Mixin({CopycatBlock.class, EjectorBlock.class})
public abstract class SlipperinessControlBlockMixin extends Block {
	private SlipperinessControlBlockMixin(Properties properties) {
		super(properties);
	}

	@Override
	public float getFriction(BlockState state, LevelReader level, BlockPos pos, @Nullable Entity entity) {
		return ((SlipperinessControlBlock) this).getSlipperiness(level, pos);
	}
}
