package com.simibubi.create.content.contraptions.mounted;

import com.simibubi.create.content.contraptions.mounted.CartAssemblerBlock;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;

import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.Vec3;

public class CartAssemblerValueBoxTransform extends CenteredSideValueBoxTransform {
	public CartAssemblerValueBoxTransform() {
		super((state, d) -> {
			if (d.getAxis().isVertical()) {
				return false;
			}
			if (!state.hasProperty(CartAssemblerBlock.RAIL_SHAPE)) {
				return false;
			}
			RailShape railShape = state.getValue(CartAssemblerBlock.RAIL_SHAPE);
			return (d.getAxis() == Direction.Axis.X) == (railShape == RailShape.NORTH_SOUTH);
		});
	}

	@Override
	protected Vec3 getSouthLocation() {
		return VecHelper.voxelSpace(8, 7, 17.5);
	}
}
