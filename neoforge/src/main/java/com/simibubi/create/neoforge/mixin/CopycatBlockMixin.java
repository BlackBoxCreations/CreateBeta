package com.simibubi.create.neoforge.mixin;

import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

import com.simibubi.create.content.decoration.copycat.CopycatBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;

import net.neoforged.neoforge.common.world.AuxiliaryLightManager;

/**
 * A copycat sounds like, resists explosions like and gives off the light of the block it is copying. The light comes
 * from the chunk's auxiliary light data, which {@link CopycatBlockEntityMixin} keeps up to date, since the light
 * engine may ask from another thread.
 */
@Mixin(CopycatBlock.class)
public abstract class CopycatBlockMixin extends Block {
	private CopycatBlockMixin(Properties properties) {
		super(properties);
	}

	@Override
	public Optional<ResourceKey<BlockSoundSet>> getSounds(BlockState state, LevelReader level, BlockPos pos, @Nullable Entity entity) {
		return CopycatBlock.getMaterial(level, pos).getSounds();
	}

	@Override
	public float getExplosionResistance(BlockState state, BlockGetter level, BlockPos pos, Explosion explosion) {
		return ((CopycatBlock) (Object) this).getResistance(level, pos);
	}

	@Override
	public boolean hasDynamicLightEmission(BlockState state) {
		return true;
	}

	@Override
	public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
		AuxiliaryLightManager lightManager = level.getAuxLightManager(pos);
		if (lightManager != null) {
			return lightManager.getLightAt(pos);
		}
		return super.getLightEmission(state, level, pos);
	}
}
