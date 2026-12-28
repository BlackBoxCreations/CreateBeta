package com.simibubi.create.infrastructure.fluids;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllFluids;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

public final class FluidInteractionRegistry {
	public static final Map<Fluid, List<InteractionInformation>> INTERACTIONS = new HashMap<>();

	public static synchronized void addInteraction(Fluid source, InteractionInformation interaction) {
		if (source instanceof FlowingFluid flowableFluid) {
			INTERACTIONS.computeIfAbsent(flowableFluid.getSource(), s -> new ArrayList<>()).add(interaction);
			INTERACTIONS.computeIfAbsent(flowableFluid.getFlowing(), s -> new ArrayList<>()).add(interaction);
		} else {
			INTERACTIONS.computeIfAbsent(source, s -> new ArrayList<>()).add(interaction);
		}
	}

	public static boolean canInteract(Level level, BlockPos pos) {
		FluidState state = level.getFluidState(pos);
		List<InteractionInformation> interactions = INTERACTIONS.getOrDefault(state.getType(), Collections.emptyList());
		for (Direction direction : LiquidBlock.POSSIBLE_FLOW_DIRECTIONS) {
			BlockPos relativePos = pos.relative(direction.getOpposite());
			for (InteractionInformation interaction : interactions) {
				if (interaction.predicate().test(level, pos, relativePos, state)) {
					interaction.interaction().interact(level, pos, relativePos, state);
					return true;
				}
			}
		}

		return false;
	}

	static {
		addInteraction(
			Fluids.LAVA, new InteractionInformation(
				Fluids.WATER,
				fluidState -> fluidState.isSource() ? Blocks.OBSIDIAN.defaultBlockState() :
					Blocks.COBBLESTONE.defaultBlockState()
			)
		);

		addInteraction(
			Fluids.LAVA, new InteractionInformation(
				(level, currentPos, relativePos, currentState) -> level.getBlockState(currentPos.below())
					.is(Blocks.SOUL_SOIL) && level.getBlockState(relativePos).is(Blocks.BLUE_ICE),
				Blocks.BASALT.defaultBlockState()
			)
		);
		addInteraction(
			Fluids.LAVA, new InteractionInformation(
				AllFluids.HONEY, fluidState -> {
				if (fluidState.isSource()) {
					return Blocks.OBSIDIAN.defaultBlockState();
				}
				return AllBlocks.LIMESTONE.getDefaultState();
			}
			)
		);
		addInteraction(
			Fluids.LAVA, new InteractionInformation(
				AllFluids.CHOCOLATE, fluidState -> {
				if (fluidState.isSource()) {
					return Blocks.OBSIDIAN.defaultBlockState();
				}
				return AllBlocks.SCORIA.getDefaultState();
			}
			)
		);
	}

	public record InteractionInformation(HasFluidInteraction predicate, FluidInteraction interaction) {
		public InteractionInformation(Fluid type, BlockState state) {
			this(type, fluidState -> state);
		}

		public InteractionInformation(HasFluidInteraction predicate, BlockState state) {
			this(predicate, fluidState -> state);
		}

		public InteractionInformation(Fluid type, Function<FluidState, BlockState> getState) {
			this(
				(level, currentPos, relativePos, currentState) -> {
					FluidState state = level.getFluidState(relativePos);
					Fluid fluid = state.getType();
					if (!fluid.isSource(state) && fluid instanceof FlowingFluid flowableFluid) {
						fluid = flowableFluid.getSource();
					}
					return fluid == type;
				}, getState
			);
		}

		public InteractionInformation(HasFluidInteraction predicate, Function<FluidState, BlockState> getState) {
			this(
				predicate, (level, currentPos, relativePos, currentState) -> {
					level.setBlockAndUpdate(currentPos, getState.apply(currentState));
					level.levelEvent(1501, currentPos, 0);
				}
			);
		}
	}

	@FunctionalInterface
	public interface HasFluidInteraction {
		boolean test(Level level, BlockPos currentPos, BlockPos relativePos, FluidState currentState);
	}

	@FunctionalInterface
	public interface FluidInteraction {
		void interact(Level level, BlockPos currentPos, BlockPos relativePos, FluidState currentState);
	}
}