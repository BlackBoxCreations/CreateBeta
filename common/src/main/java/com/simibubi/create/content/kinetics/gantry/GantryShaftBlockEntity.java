package com.simibubi.create.content.kinetics.gantry;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.contraptions.gantry.GantryCarriageBlock;
import com.simibubi.create.content.contraptions.gantry.GantryCarriageBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.createmod.catnip.data.Iterate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class GantryShaftBlockEntity extends KineticBlockEntity {

	public GantryShaftBlockEntity(BlockPos pos, BlockState state) {
		super(AllBlockEntityTypes.GANTRY_SHAFT.get(), pos, state);
	}

	@Override
	protected boolean syncSequenceContext() {
		return true;
	}

	public void checkAttachedCarriageBlocks() {
		if (!canAssembleOn()) {
			return;
		}
		for (Direction d : Iterate.directions) {
			if (d.getAxis() == getBlockState().getValue(GantryShaftBlock.FACING).getAxis()) {
				continue;
			}
			BlockPos offset = worldPosition.relative(d);
			BlockState pinionState = level.getBlockState(offset);
			if (!AllBlocks.GANTRY_CARRIAGE.has(pinionState)) {
				continue;
			}
			if (pinionState.getValue(GantryCarriageBlock.FACING) != d) {
				continue;
			}
			BlockEntity blockEntity = level.getBlockEntity(offset);
			if (blockEntity instanceof GantryCarriageBlockEntity) {
				((GantryCarriageBlockEntity) blockEntity).queueAssembly();
			}
		}
	}

	@Override
	public void onSpeedChanged(float previousSpeed) {
		super.onSpeedChanged(previousSpeed);
		checkAttachedCarriageBlocks();
	}

	@Override
	public float propagateRotationTo(
		KineticBlockEntity target,
		BlockState stateFrom,
		BlockState stateTo,
		BlockPos diff,
		boolean connectedViaAxes,
		boolean connectedViaCogs
	) {
		float defaultModifier = super.propagateRotationTo(
			target,
			stateFrom,
			stateTo,
			diff,
			connectedViaAxes,
			connectedViaCogs
		);

		if (connectedViaAxes) {
			return defaultModifier;
		}
		if (!stateFrom.getValue(GantryShaftBlock.POWERED)) {
			return defaultModifier;
		}
		if (!AllBlocks.GANTRY_CARRIAGE.has(stateTo)) {
			return defaultModifier;
		}

		Direction direction = Direction.getApproximateNearest(diff.getX(), diff.getY(), diff.getZ());
		if (stateTo.getValue(GantryCarriageBlock.FACING) != direction) {
			return defaultModifier;
		}
		return GantryCarriageBlockEntity.getGantryPinionModifier(
			stateFrom.getValue(GantryShaftBlock.FACING),
			stateTo.getValue(GantryCarriageBlock.FACING)
		);
	}

	@Override
	public boolean isCustomConnection(KineticBlockEntity other, BlockState state, BlockState otherState) {
		if (!AllBlocks.GANTRY_CARRIAGE.has(otherState)) {
			return false;
		}
		final BlockPos diff = other.getBlockPos().subtract(worldPosition);
		Direction direction = Direction.getApproximateNearest(diff.getX(), diff.getY(), diff.getZ());
		return otherState.getValue(GantryCarriageBlock.FACING) == direction;
	}

	public boolean canAssembleOn() {
		BlockState blockState = getBlockState();
		if (blockState.getBlock() != AllBlocks.GANTRY_SHAFT.get()) {
			return false;
		}
		if (blockState.getValue(GantryShaftBlock.POWERED)) {
			return false;
		}
		float speed = getPinionMovementSpeed();

		return switch (blockState.getValue(GantryShaftBlock.PART)) {
			case END -> speed < 0;
			case MIDDLE -> speed != 0;
			case START -> speed > 0;
			default -> false;
		};
	}

	public float getPinionMovementSpeed() {
		BlockState blockState = getBlockState();
		if (blockState.getBlock() != AllBlocks.GANTRY_SHAFT.get()) {
			return 0;
		}
		return Math.clamp(convertToLinear(-getSpeed()), -0.49f, 0.49f);
	}

	@Override
	public boolean isNoisy() {
		return false;
	}

}
