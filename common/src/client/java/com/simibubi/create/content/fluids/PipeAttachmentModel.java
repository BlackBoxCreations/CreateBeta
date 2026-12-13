package com.simibubi.create.content.fluids;

import java.util.List;
import java.util.Optional;

import com.simibubi.create.AllCTBehaviours;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.decoration.bracket.BracketedBlockEntityBehaviour;
import com.simibubi.create.content.fluids.FluidTransportBehaviour;
import com.simibubi.create.content.fluids.FluidTransportBehaviour.AttachmentTypes;
import com.simibubi.create.content.fluids.FluidTransportBehaviour.AttachmentTypes.ComponentPartials;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlock;
import com.simibubi.create.foundation.block.connected.CTModel;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.infrastructure.model.WrapperBlockStateModel;

import net.createmod.catnip.data.Iterate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

public class PipeAttachmentModel extends WrapperBlockStateModel {
	public PipeAttachmentModel(BlockState state, UnbakedRoot unbaked) {
		super(state, unbaked);
	}

	public static UnbakedRoot encased(BlockState state, UnbakedRoot unbaked) {
		return new PipeAttachmentModel.Encased(state, new CTModel(state, unbaked, AllCTBehaviours.COPPER_CASING));
	}

	@Override
	public void addPartsWithInfo(
		BlockAndTintGetter world,
		BlockPos pos,
		BlockState state,
		RandomSource random,
		List<BlockStateModelPart> parts
	) {
		collectModelParts(world, pos, state, random, parts);
		Optional.ofNullable(BlockEntityBehaviour.get(world, pos, BracketedBlockEntityBehaviour.TYPE))
			.map(BracketedBlockEntityBehaviour::getBracket)
			.map(bracket -> Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(bracket))
			.ifPresent(model -> model.collectParts(random, parts));
		FluidTransportBehaviour transport = BlockEntityBehaviour.get(world, pos, FluidTransportBehaviour.TYPE);
		if (transport != null) {
			for (Direction direction : Iterate.directions) {
				AttachmentTypes type = transport.getRenderedRimAttachment(world, pos, state, direction);
				for (ComponentPartials partial : type.partials) {
					AllPartialModels.PIPE_ATTACHMENTS.get(partial).get(direction).get().collectParts(random, parts);
				}
			}
		}
		if (FluidPipeBlock.shouldDrawCasing(world, pos, state)) {
			AllPartialModels.FLUID_PIPE_CASING.get().collectParts(random, parts);
		}
	}

	protected void collectModelParts(
		BlockAndTintGetter world,
		BlockPos pos,
		BlockState state,
		RandomSource random,
		List<BlockStateModelPart> parts
	) {
		model.collectParts(random, parts);
	}

	public static class Encased extends PipeAttachmentModel {
		public Encased(BlockState state, UnbakedRoot unbaked) {
			super(state, unbaked);
		}

		@Override
		protected void collectModelParts(
			BlockAndTintGetter world,
			BlockPos pos,
			BlockState state,
			RandomSource random,
			List<BlockStateModelPart> parts
		) {
			((WrapperBlockStateModel) model).addPartsWithInfo(world, pos, state, random, parts);
		}
	}
}
