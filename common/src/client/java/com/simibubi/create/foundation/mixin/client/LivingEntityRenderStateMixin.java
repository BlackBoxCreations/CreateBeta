package com.simibubi.create.foundation.mixin.client;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import com.simibubi.create.content.equipment.hats.HatState;
import com.simibubi.create.content.trains.schedule.hat.TrainHatInfo;
import com.simibubi.create.content.trains.schedule.hat.TrainHatInfoReloadListener;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.Entity;

@Mixin(LivingEntityRenderState.class)
public class LivingEntityRenderStateMixin implements HatState {
	@Unique
	@Nullable
	private PartialModel hat;
	@Unique
	private TrainHatInfo hatInfo;

	@Override
	public void create$setHat(@NonNull PartialModel hat) {
		this.hat = hat;
	}

	@Override
	@Nullable
	public PartialModel create$getHat() {
		return hat;
	}

	@Override
	public void create$updateHatInfo(@NonNull Entity entity) {
		hatInfo = TrainHatInfoReloadListener.getHatInfoFor(entity);
	}

	@Override
	public @NonNull TrainHatInfo create$getHatInfo() {
		return hatInfo;
	}
}
