package com.simibubi.create.content.decoration.bracket;

import java.util.function.Predicate;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class BracketedBlockEntityBehaviour extends BlockEntityBehaviour<SmartBlockEntity> {

	public static final BehaviourType<BracketedBlockEntityBehaviour> TYPE = new BehaviourType<>();

	private @Nullable BlockState bracket;
	private boolean reRender;

	private final Predicate<BlockState> pred;

	public BracketedBlockEntityBehaviour(SmartBlockEntity be) {
		this(be, state -> true);
	}

	public BracketedBlockEntityBehaviour(SmartBlockEntity be, Predicate<BlockState> pred) {
		super(be);
		this.pred = pred;
	}

	@Override
	public BehaviourType<?> getType() {
		return TYPE;
	}

	public void applyBracket(BlockState state) {
		bracket = state;
		reRender = true;
		blockEntity.notifyUpdate();
		Level world = getWorld();
		if (world.isClientSide()) {
			return;
		}
		blockEntity.getBlockState().updateNeighbourShapes(world, getPos(), 3);
	}

	public void transformBracket(StructureTransform transform) {
		if (isBracketPresent()) {
			BlockState transformedBracket = transform.apply(bracket);
			applyBracket(transformedBracket);
		}
	}

	@Nullable
	public BlockState removeBracket(boolean inOnReplacedContext) {
		if (bracket == null) {
			return null;
		}

		BlockState removed = bracket;
		Level world = getWorld();
		if (!world.isClientSide()) {
			world.levelEvent(LevelEvent.PARTICLES_AND_SOUND_DESTROY_BLOCK, getPos(), Block.getId(bracket));
		}
		bracket = null;
		reRender = true;
		if (inOnReplacedContext) {
			blockEntity.sendData();
			return removed;
		}
		blockEntity.notifyUpdate();
		if (world.isClientSide()) {
			return removed;
		}
		blockEntity.getBlockState().updateNeighbourShapes(world, getPos(), 3);
		return removed;
	}

	public boolean isBracketPresent() {
		return bracket != null;
	}

	public boolean isBracketValid(BlockState bracketState) {
		return bracketState.getBlock() instanceof BracketBlock;
	}

	@Nullable
	public BlockState getBracket() {
		return bracket;
	}

	public boolean canHaveBracket() {
		return pred.test(blockEntity.getBlockState());
	}

	@Override
	public ItemRequirement getRequiredItems() {
		if (!isBracketPresent()) {
			return ItemRequirement.NONE;
		}
		return ItemRequirement.of(bracket, null);
	}

	@Override
	public boolean isSafeNBT() {
		return true;
	}

	@Override
	public void write(ValueOutput view, boolean clientPacket) {
		if (isBracketPresent() && isBracketValid(bracket)) {
			view.store("Bracket", BlockState.CODEC, bracket);
		}
		if (clientPacket && reRender) {
			view.putBoolean("Redraw", true);
			reRender = false;
		}
		super.write(view, clientPacket);
	}

	@Override
	public void read(ValueInput view, boolean clientPacket) {
		view.read("Bracket", BlockState.CODEC).ifPresent(state -> {
			bracket = null;
			if (isBracketValid(state)) {
				bracket = state;
			}
		});
		if (clientPacket && view.getBooleanOr("Redraw", false)) {
			getWorld().sendBlockUpdated(getPos(), blockEntity.getBlockState(), blockEntity.getBlockState(), 16);
		}
		super.read(view, clientPacket);
	}

}
