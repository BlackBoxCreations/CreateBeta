package com.simibubi.create.foundation.blockEntity.behaviour.audio;

import com.simibubi.create.content.kinetics.crusher.CrushingWheelControllerBlockEntity;
import com.simibubi.create.foundation.sound.SoundScapes;
import com.simibubi.create.foundation.sound.SoundScapes.AmbienceGroup;

public class CrushingWheelControllerAudioBehaviour extends AudioBehaviour<CrushingWheelControllerBlockEntity> {
	public CrushingWheelControllerAudioBehaviour(CrushingWheelControllerBlockEntity be) {
		super(be);
	}

	@Override
	public void tickAudio() {
		if (!blockEntity.isOccupied() || blockEntity.crushingspeed == 0) {
			return;
		}
		float pitch = Math.clamp(blockEntity.crushingspeed / 256.0f + 0.45f, 0.85f, 1.0f);
		if (blockEntity.entityUUID == null && blockEntity.inventory.getItem(0).isEmpty()) {
			return;
		}
		SoundScapes.play(AmbienceGroup.CRUSHING, blockEntity.getBlockPos(), pitch);
	}
}
