package com.simibubi.create.content.logistics.itemHatch;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import com.simibubi.create.content.kinetics.base.Radians;
import com.simibubi.create.content.logistics.itemHatch.ItemHatchBlock;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;

import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class HatchFilterSlot extends ValueBoxTransform {

	@Override
	public Vec3 getLocalOffset(BlockState state) {
		return VecHelper.rotateCentered(
			VecHelper.voxelSpace(8, 5.15, 9.5),
			AngleHelper.horizontalAngle(state.getValueOrElse(ItemHatchBlock.FACING, Direction.NORTH)),
			Direction.Axis.Y
		);
	}

	@Override
	public float getScale() {
		return super.getScale() * 0.965f;
	}

	@Override
	public boolean testHit(LevelAccessor level, BlockPos pos, BlockState state, Vec3 localHit) {
		return localHit.distanceTo(getLocalOffset(state).subtract(0, 0.125, 0)) < scale / 2;
	}

	@Override
	public void rotate(BlockState state, PoseStack ms) {
		Pose pose = ms.last();
		float yRadians = Radians.horizontal(state.getValueOrElse(ItemHatchBlock.FACING, Direction.NORTH));
		if (yRadians != 0) {
			pose.rotate(Axis.YP, yRadians);
		}
		pose.rotate(Axis.XP, Radians.DEG_315);
	}
}
