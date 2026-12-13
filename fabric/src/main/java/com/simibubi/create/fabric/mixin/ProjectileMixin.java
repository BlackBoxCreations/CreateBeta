package com.simibubi.create.fabric.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.simibubi.create.content.processing.burner.BlazeBurnerHandler;

import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.phys.HitResult;

/**
 * Fabric has no projectile impact event, so this stands in for the one NeoForge fires at the same point.
 */
@Mixin(Projectile.class)
public class ProjectileMixin {
	@Inject(method = "hitTargetOrDeflectSelf(Lnet/minecraft/world/phys/HitResult;)Lnet/minecraft/world/entity/projectile/ProjectileDeflection;", at = @At("HEAD"), cancellable = true)
	private void create$onImpact(HitResult result, CallbackInfoReturnable<ProjectileDeflection> cir) {
		if (BlazeBurnerHandler.onThrowableImpact((Projectile) (Object) this, result)) {
			cir.setReturnValue(ProjectileDeflection.NONE);
		}
	}
}
