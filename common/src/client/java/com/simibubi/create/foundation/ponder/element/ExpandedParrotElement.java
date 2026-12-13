package com.simibubi.create.foundation.ponder.element;

import java.util.function.Supplier;

import com.simibubi.create.AllSynchedDatas;

import net.createmod.ponder.api.element.ParrotElement;
import net.createmod.ponder.api.element.ParrotPose;
import net.createmod.ponder.api.level.PonderLevel;
import net.createmod.ponder.foundation.PonderScene;
import net.createmod.ponder.foundation.element.ParrotElementImpl;
import net.minecraft.world.entity.animal.parrot.Parrot;
import net.minecraft.world.phys.Vec3;

public class ExpandedParrotElement extends ParrotElementImpl {

	protected boolean deferConductor;

	protected ExpandedParrotElement(Vec3 location, Supplier<? extends ParrotPose> pose) {
		super(location, pose);
	}

	public static ParrotElement create(Vec3 location, Supplier<? extends ParrotPose> pose) {
		return new ExpandedParrotElement(location, pose);
	}

	@Override
	protected Parrot createParrot(PonderLevel level) {
		Parrot parrot = super.createParrot(level);
		AllSynchedDatas.PARROT_TRAIN_HAT.set(parrot, deferConductor);
		return parrot;
	}

	@Override
	public void reset(PonderScene scene) {
		super.reset(scene);
		assert entity != null;
		AllSynchedDatas.PARROT_TRAIN_HAT.set(entity, false);
		deferConductor = false;
	}

	public void setConductor(boolean isConductor) {
		if (entity == null) {
			deferConductor = isConductor;
			return;
		}
		AllSynchedDatas.PARROT_TRAIN_HAT.set(entity, isConductor);
	}
}