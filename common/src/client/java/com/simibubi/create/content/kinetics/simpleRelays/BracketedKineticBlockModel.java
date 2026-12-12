package com.simibubi.create.content.kinetics.simpleRelays;

import java.util.List;

import com.simibubi.create.content.decoration.bracket.BracketedBlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.infrastructure.model.WrapperBlockStateModel;

import dev.engine_room.flywheel.lib.model.baked.VirtualBlockGetter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

public class BracketedKineticBlockModel extends WrapperBlockStateModel {
	public BracketedKineticBlockModel(BlockState state, UnbakedRoot unbaked) {
		super(state, unbaked);
	}

	@Override
	public void addPartsWithInfo(
		BlockAndTintGetter world,
		BlockPos pos,
		BlockState state,
		RandomSource random,
		List<BlockStateModelPart> parts
	) {
		BracketedBlockEntityBehaviour attachmentBehaviour = BlockEntityBehaviour.get(
			world,
			pos,
			BracketedBlockEntityBehaviour.TYPE
		);
		if (attachmentBehaviour == null) {
			addVirtualParts(world, random, parts);
			return;
		}
		BlockState bracket = attachmentBehaviour.getBracket();
		if (bracket == null) {
			addVirtualParts(world, random, parts);
			return;
		}
		Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(bracket).collectParts(random, parts);
	}

	private void addVirtualParts(BlockAndTintGetter world, RandomSource random, List<BlockStateModelPart> parts) {
		if (world instanceof VirtualBlockGetter) {
			model.collectParts(random, parts);
		}
	}
}
