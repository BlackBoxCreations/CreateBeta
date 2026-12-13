package com.simibubi.create.neoforge.mixin;

import org.spongepowered.asm.mixin.Mixin;

import com.simibubi.create.content.contraptions.chassis.StickerBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A sticker only bounces entities off its sticky face.
 */
@Mixin(StickerBlock.class)
public abstract class StickerBlockMixin extends Block {
	private StickerBlockMixin(Properties properties) {
		super(properties);
	}

	@Override
	public float getBounceRestitution(Level level, BlockPos pos, BlockState blockState, Entity entity) {
		if (((StickerBlock) (Object) this).skipBounciness(blockState)) {
			return 0;
		}
		return getBounceRestitution();
	}
}
