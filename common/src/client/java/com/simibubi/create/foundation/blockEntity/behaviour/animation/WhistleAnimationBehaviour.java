package com.simibubi.create.foundation.blockEntity.behaviour.animation;

import com.simibubi.create.content.decoration.steamWhistle.WhistleBlockEntity;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;

import net.createmod.catnip.animation.LerpedFloat;

public class WhistleAnimationBehaviour extends AnimationBehaviour<WhistleBlockEntity> {
	public LerpedFloat animation = LerpedFloat.linear();

	public WhistleAnimationBehaviour(WhistleBlockEntity be) {
		super(be);
	}

	@Override
	public void tickAnimation() {
		FluidTankBlockEntity tank = blockEntity.getTank();
		boolean powered = blockEntity.isPowered() && (tank != null && tank.boiler.isActive() && (tank.boiler.passiveHeat || tank.boiler.activeHeat > 0) || blockEntity.isVirtual());
		animation.chase(
			powered ? 1 : 0,
			powered ? 0.5f : 0.4f,
			powered ? LerpedFloat.Chaser.EXP : LerpedFloat.Chaser.LINEAR
		);
		animation.tickChaser();
	}
}
