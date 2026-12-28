package com.simibubi.create.content.logistics.depot;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.base.Radians;
import com.simibubi.create.content.logistics.depot.EjectorBlock;
import com.simibubi.create.content.logistics.depot.EjectorBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;

import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class EjectorSlot extends ValueBoxTransform.Sided {
	private final EjectorBlockEntity blockEntity;

	public EjectorSlot(EjectorBlockEntity blockEntity) {
		this.blockEntity = blockEntity;
	}

	@Override
	public Vec3 getLocalOffset(BlockState state) {
		if (direction != Direction.UP) {
			return super.getLocalOffset(state);
		}
		return new Vec3(0.5, 10.5 / 16.0f, 0.5).add(VecHelper.rotate(
			VecHelper.voxelSpace(0, 0, -5),
			angle(state),
			Direction.Axis.Y
		));
	}

	@Override
	public void rotate(BlockState state, PoseStack ms) {
		if (direction != Direction.UP) {
			super.rotate(state, ms);
			return;
		}
		Pose pose = ms.last();
		if (AllBlocks.WEIGHTED_EJECTOR.has(state)) {
			float yRadians = Radians.horizontal(state.getValue(EjectorBlock.HORIZONTAL_FACING));
			if (yRadians != 0) {
				pose.rotate(Axis.YP, yRadians);
			}
		}
		pose.rotate(Axis.XP, Radians.DEG_90);
	}

	protected float angle(BlockState state) {
		return AllBlocks.WEIGHTED_EJECTOR.has(state) ?
			AngleHelper.horizontalAngle(state.getValue(EjectorBlock.HORIZONTAL_FACING)) : 0;
	}

	@Override
	protected boolean isSideActive(BlockState state, Direction direction) {
		return direction.getAxis() == state.getValue(EjectorBlock.HORIZONTAL_FACING)
			.getAxis() || direction == Direction.UP && blockEntity.getState() != EjectorBlockEntity.State.CHARGED;
	}

	@Override
	protected Vec3 getSouthLocation() {
		return direction == Direction.UP ? Vec3.ZERO : VecHelper.voxelSpace(8, 6, 15.5);
	}

}
