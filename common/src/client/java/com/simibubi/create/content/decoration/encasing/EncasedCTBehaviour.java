package com.simibubi.create.content.decoration.encasing;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllCasings;
import com.simibubi.create.AllCasings.Entry;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.ConnectedTextureBehaviour;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public class EncasedCTBehaviour extends ConnectedTextureBehaviour.Base {

	private final CTSpriteShiftEntry shift;

	public EncasedCTBehaviour(CTSpriteShiftEntry shift) {
		this.shift = shift;
	}

	@Override
	public boolean connectsTo(
		BlockState state,
		BlockState other,
		BlockAndTintGetter reader,
		BlockPos pos,
		BlockPos otherPos,
		Direction face
	) {
		if (isBeingBlocked(state, reader, pos, otherPos, face)) {
			return false;
		}
		Entry entry = AllCasings.get(state);
		Entry otherEntry = AllCasings.get(other);
		if (entry == null || otherEntry == null) {
			return false;
		}
		if (!entry.isSideValid(state, face) || !otherEntry.isSideValid(other, face)) {
			return false;
		}
		return entry.getCasing() == otherEntry.getCasing();
	}

	@Override
	@Nullable
	public CTSpriteShiftEntry getShift(BlockState state, Direction direction, @Nullable TextureAtlasSprite sprite) {
		return shift;
	}

}
