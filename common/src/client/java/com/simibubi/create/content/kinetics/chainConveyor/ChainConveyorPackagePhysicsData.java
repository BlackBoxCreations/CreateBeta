package com.simibubi.create.content.kinetics.chainConveyor;


import java.lang.ref.WeakReference;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;

import net.createmod.catnip.animation.AnimationTickHolder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

public class ChainConveyorPackagePhysicsData {
	public @Nullable Vec3 targetPos;
	public @Nullable Vec3 prevTargetPos;
	public @Nullable Vec3 prevPos;
	public @Nullable Vec3 pos;

	public Vec3 motion;
	public int lastTick;
	public float yaw;
	public float prevYaw;
	public boolean flipped;
	public @Nullable Identifier modelKey;

	public @Nullable WeakReference<ChainConveyorBlockEntity> beReference;

	public ChainConveyorPackagePhysicsData() {
		targetPos = null;
		prevTargetPos = null;
		pos = null;
		prevPos = null;

		motion = Vec3.ZERO;
		lastTick = AnimationTickHolder.getTicks();
	}

	public boolean shouldTick() {
		if (lastTick == AnimationTickHolder.getTicks()) {
			return false;
		}
		lastTick = AnimationTickHolder.getTicks();
		return true;
	}

	public void setBE(ChainConveyorBlockEntity ccbe) {
		if (beReference == null || beReference.get() != ccbe) {
			beReference = new WeakReference<>(ccbe);
		}
	}
}
