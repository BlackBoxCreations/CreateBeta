package com.simibubi.create;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.BiPredicate;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.fluids.pipes.EncasedPipeBlock;
import com.simibubi.create.content.kinetics.gearbox.GearboxBlock;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogwheelBlock;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedShaftBlock;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;

import net.minecraft.core.Direction;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class AllCasings {
	private static final Map<Block, Entry> ALL = new IdentityHashMap<>();

	@Nullable
	public static Entry get(BlockState state) {
		return ALL.get(state.getBlock());
	}

	public static Entry make(Block block, CTSpriteShiftEntry casing) {
		return make(block, casing, (s, f) -> true);
	}

	public static Entry make(Block block, CTSpriteShiftEntry casing, BiPredicate<BlockState, Direction> predicate) {
		Entry entry = new Entry(casing, predicate);
		ALL.put(block, entry);
		return entry;
	}

	public static class Entry {
		private final CTSpriteShiftEntry casing;
		private final BiPredicate<BlockState, Direction> predicate;

		private Entry(CTSpriteShiftEntry casing, BiPredicate<BlockState, Direction> predicate) {
			this.casing = casing;
			this.predicate = predicate;
		}

		public CTSpriteShiftEntry getCasing() {
			return casing;
		}

		public boolean isSideValid(BlockState state, Direction face) {
			return predicate.test(state, face);
		}
	}

	public static void register() {
		make(AllBlocks.ANDESITE_CASING.get(), AllSpriteShifts.ANDESITE_CASING);
		make(AllBlocks.BRASS_CASING.get(), AllSpriteShifts.BRASS_CASING);
		make(AllBlocks.COPPER_CASING.get(), AllSpriteShifts.COPPER_CASING);
		make(AllBlocks.RAILWAY_CASING.get(), AllSpriteShifts.RAILWAY_CASING_SIDE);
		make(AllBlocks.SHADOW_STEEL_CASING.get(), AllSpriteShifts.SHADOW_STEEL_CASING);
		make(AllBlocks.REFINED_RADIANCE_CASING.get(), AllSpriteShifts.REFINED_RADIANCE_CASING);
		make(
			AllBlocks.GEARBOX.get(),
			AllSpriteShifts.ANDESITE_CASING,
			(s, f) -> f.getAxis() == s.getValue(GearboxBlock.AXIS)
		);
		make(
			AllBlocks.ANDESITE_ENCASED_SHAFT.get(),
			AllSpriteShifts.ANDESITE_CASING,
			(s, f) -> f.getAxis() != s.getValue(EncasedShaftBlock.AXIS)
		);
		make(
			AllBlocks.BRASS_ENCASED_SHAFT.get(),
			AllSpriteShifts.BRASS_CASING,
			(s, f) -> f.getAxis() != s.getValue(EncasedShaftBlock.AXIS)
		);
		make(
			AllBlocks.ANDESITE_ENCASED_COGWHEEL.get(),
			AllSpriteShifts.ANDESITE_CASING,
			(s, f) -> f.getAxis() == s.getValue(EncasedCogwheelBlock.AXIS) && !s.getValue(
				f.getAxisDirection() == AxisDirection.POSITIVE ? EncasedCogwheelBlock.TOP_SHAFT :
					EncasedCogwheelBlock.BOTTOM_SHAFT)
		);
		make(
			AllBlocks.BRASS_ENCASED_COGWHEEL.get(),
			AllSpriteShifts.BRASS_CASING,
			(s, f) -> f.getAxis() == s.getValue(EncasedCogwheelBlock.AXIS) && !s.getValue(
				f.getAxisDirection() == AxisDirection.POSITIVE ? EncasedCogwheelBlock.TOP_SHAFT :
					EncasedCogwheelBlock.BOTTOM_SHAFT)
		);
		make(
			AllBlocks.ANDESITE_ENCASED_LARGE_COGWHEEL.get(),
			AllSpriteShifts.ANDESITE_CASING,
			(s, f) -> f.getAxis() == s.getValue(EncasedCogwheelBlock.AXIS) && !s.getValue(
				f.getAxisDirection() == AxisDirection.POSITIVE ? EncasedCogwheelBlock.TOP_SHAFT :
					EncasedCogwheelBlock.BOTTOM_SHAFT)
		);
		make(
			AllBlocks.BRASS_ENCASED_LARGE_COGWHEEL.get(),
			AllSpriteShifts.BRASS_CASING,
			(s, f) -> f.getAxis() == s.getValue(EncasedCogwheelBlock.AXIS) && !s.getValue(
				f.getAxisDirection() == AxisDirection.POSITIVE ? EncasedCogwheelBlock.TOP_SHAFT :
					EncasedCogwheelBlock.BOTTOM_SHAFT)
		);
		make(
			AllBlocks.ENCASED_FLUID_PIPE.get(),
			AllSpriteShifts.COPPER_CASING,
			(s, f) -> !s.getValue(EncasedPipeBlock.FACING_TO_PROPERTY_MAP.get(f))
		);
	}
}
