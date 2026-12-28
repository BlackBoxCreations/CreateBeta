package com.simibubi.create.content.decoration;

import org.jetbrains.annotations.UnknownNullability;
import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllSpriteShifts;
import com.simibubi.create.content.decoration.TrainTrapdoorBlock;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.ConnectedTextureBehaviour;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public class TrapdoorCTBehaviour extends ConnectedTextureBehaviour.Base {

	@Override
	public CTSpriteShiftEntry getShift(BlockState state, Direction direction, @Nullable TextureAtlasSprite sprite) {
		return AllSpriteShifts.FRAMED_GLASS;
	}

	@Override
	public boolean connectsTo(
		BlockState state,
		BlockState other,
		BlockAndTintGetter reader,
		BlockPos pos,
		BlockPos otherPos,
		Direction face,
		@Nullable Direction primaryOffset,
		@UnknownNullability Direction secondaryOffset
	) {
		return state.getBlock() == other.getBlock() && TrainTrapdoorBlock.isConnected(
			state,
			other,
			primaryOffset == null ? secondaryOffset : primaryOffset
		);
	}

}
