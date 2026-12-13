package com.simibubi.create.neoforge.mixin;

import java.util.function.Predicate;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.infrastructure.fluids.FlowableFluid;
import com.simibubi.create.infrastructure.fluids.FluidInteractionPredicate;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityFluidInteraction;
import net.minecraft.world.level.material.FluidState;

import net.neoforged.neoforge.fluids.FluidType;

/**
 * NeoForge moves the body of {@code update(Entity, boolean)} into an overload that takes a push predicate, so this
 * watches that one instead.
 */
@Mixin(EntityFluidInteraction.class)
public class EntityFluidInteractionMixin implements FluidInteractionPredicate {
	@Unique
	private boolean inModFluid;

	@Inject(method = "update(Lnet/minecraft/world/entity/Entity;Ljava/util/function/Predicate;)Z", at = @At("HEAD"))
	private void clear(Entity entity, Predicate<FluidType> typePushPredicate, CallbackInfoReturnable<Boolean> cir) {
		inModFluid = false;
	}

	@Inject(method = "update(Lnet/minecraft/world/entity/Entity;Ljava/util/function/Predicate;)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/BlockPos$MutableBlockPos;getY()I"))
	private void update(
		Entity entity,
		Predicate<FluidType> typePushPredicate,
		CallbackInfoReturnable<Boolean> cir,
		@Local FluidState fluidState
	) {
		if (!inModFluid) {
			inModFluid = fluidState.getType() instanceof FlowableFluid;
		}
	}

	@Override
	public boolean create$inModFluid() {
		return inModFluid;
	}
}
