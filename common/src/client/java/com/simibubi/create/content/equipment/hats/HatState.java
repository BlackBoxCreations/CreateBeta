package com.simibubi.create.content.equipment.hats;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.content.trains.schedule.hat.TrainHatInfo;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.world.entity.Entity;

public interface HatState {
	void create$setHat(PartialModel hat);

	@Nullable PartialModel create$getHat();

	void create$updateHatInfo(Entity entity);

	TrainHatInfo create$getHatInfo();
}
