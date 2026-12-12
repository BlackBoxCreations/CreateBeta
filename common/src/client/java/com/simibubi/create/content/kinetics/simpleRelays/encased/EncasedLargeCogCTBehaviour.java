package com.simibubi.create.content.kinetics.simpleRelays.encased;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.content.decoration.encasing.EncasedCTBehaviour;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogwheelBlock;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.level.block.state.BlockState;

public class EncasedLargeCogCTBehaviour extends EncasedCTBehaviour {
	public EncasedLargeCogCTBehaviour(CTSpriteShiftEntry shift) {
		super(shift);
	}

	@Override
	protected boolean reverseUVs(BlockState state, Direction face) {
		return state.getValue(AXIS).isHorizontal() && face.getAxis()
			.isHorizontal() && face.getAxisDirection() == AxisDirection.POSITIVE;
	}

	@Override
	@Nullable
	public CTSpriteShiftEntry getShift(BlockState state, Direction direction, @Nullable TextureAtlasSprite sprite) {
		Axis axis = state.getValue(AXIS);
		if (axis == direction.getAxis() && state.getValue(
			direction.getAxisDirection() == AxisDirection.POSITIVE ? EncasedCogwheelBlock.TOP_SHAFT :
				EncasedCogwheelBlock.BOTTOM_SHAFT)) {
			return null;
		}
		return super.getShift(state, direction, sprite);
	}
}
