package com.simibubi.create.foundation.blockEntity.behaviour.audio;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.kinetics.crank.HandCrankBlockEntity;

import net.createmod.catnip.animation.AnimationTickHolder;

public class HandCrankAudioBehaviour extends KineticAudioBehaviour<HandCrankBlockEntity> {
	public HandCrankAudioBehaviour(HandCrankBlockEntity be) {
		super(be);
	}

	@Override
	public void tickAudio() {
		super.tickAudio();
		if (blockEntity.inUse > 0 && AnimationTickHolder.getTicks() % 10 == 0) {
			if (!AllBlocks.HAND_CRANK.has(blockEntity.getBlockState())) {
				return;
			}
			AllSoundEvents.CRANKING.playAt(
				blockEntity.getLevel(),
				blockEntity.getBlockPos(),
				blockEntity.inUse / 2.5f,
				0.65f + (10 - blockEntity.inUse) / 10.0f,
				true
			);
		}
	}
}
