package com.simibubi.create.foundation.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.simibubi.create.AllEntityTypes;

import net.minecraft.world.entity.EntityType;

@Mixin(EntityType.class)
public class EntityTypeMixin {
	@Inject(method = "trackDeltas()Z", at = @At("HEAD"), cancellable = true)
	private void alwaysUpdateVelocity(CallbackInfoReturnable<Boolean> cir) {
		if (AllEntityTypes.NOT_SEND_VELOCITY.contains((EntityType<?>) (Object) this)) {
			cir.setReturnValue(false);
		}
	}
}
