package com.simibubi.create.infrastructure.fluids;

import org.jspecify.annotations.Nullable;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

/**
 * One of Create's liquids. Since 26.4 a liquid is a single fluid whose source and flowing forms are fluid states, the
 * same way vanilla water works.
 */
public class FluidEntry {
	public final String name;
	public final FlowableFluid fluid;
	public @Nullable BucketItem bucket;
	public @Nullable FluidBlock block;

	public FluidEntry(String name, Fluid.Properties properties) {
		this.name = name;
		fluid = new Entry(properties);
	}

	private class Entry extends FlowableFluid {
		Entry(Fluid.Properties properties) {
			super(properties);
		}

		public FluidEntry getEntry() {
			return FluidEntry.this;
		}

		@Override
		public ResourceKey<Item> getBucket() {
			return bucket != null ? bucket.builtInRegistryHolder().key() : super.getBucket();
		}

		@Override
		public BlockState createLegacyBlock(FluidState state) {
			if (block == null) {
				return Blocks.AIR.defaultBlockState();
			}
			return block.defaultBlockState().setValue(LiquidBlock.LEVEL, getLegacyLevel(state));
		}
	}
}
