package com.simibubi.create.foundation.blockEntity.behaviour.audio;

import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlockEntity;

import net.createmod.catnip.animation.AnimationTickHolder;

public class MechanicalMixerAudioBehaviour extends KineticAudioBehaviour<MechanicalMixerBlockEntity> {
	public MechanicalMixerAudioBehaviour(MechanicalMixerBlockEntity be) {
		super(be);
	}

	@Override
	public void tickAudio() {
		super.tickAudio();

		boolean slow = Math.abs(blockEntity.getSpeed()) < 65;
		if (slow && AnimationTickHolder.getTicks() % 2 == 0) {
			return;
		}
		if (blockEntity.runningTicks == 20) {
			AllSoundEvents.MIXING.playAt(blockEntity.getLevel(), blockEntity.getBlockPos(), 0.75f, 1, true);
		}
	}
}
