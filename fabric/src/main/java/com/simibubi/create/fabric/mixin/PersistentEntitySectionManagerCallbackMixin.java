package com.simibubi.create.fabric.mixin;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalLongRef;
import com.simibubi.create.content.trains.entity.CarriageEntityHandler;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityAccess;

/**
 * Tells Create when an entity moves into another section, with the section it came from. The old key has to be read
 * before the game overwrites it. NeoForge has an event for this instead.
 */
@Mixin(targets = "net.minecraft.world.level.entity.PersistentEntitySectionManager$Callback")
public class PersistentEntitySectionManagerCallbackMixin<T extends EntityAccess> {
	@Shadow
	@Final
	private T entity;

	@Shadow
	private long currentSectionKey;

	@Inject(method = "onMove()V", at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/entity/PersistentEntitySectionManager$Callback;currentSectionKey:J", opcode = Opcodes.PUTFIELD))
	private void rememberOldSection(CallbackInfo ci, @Share("oldSection") LocalLongRef oldSection) {
		oldSection.set(currentSectionKey);
	}

	@Inject(method = "onMove()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/entity/PersistentEntitySectionManager$Callback;updateStatus(Lnet/minecraft/world/level/entity/Visibility;Lnet/minecraft/world/level/entity/Visibility;)V", shift = At.Shift.AFTER))
	private void onEnteringSection(CallbackInfo ci, @Share("oldSection") LocalLongRef oldSection, @Local long newSection) {
		if (entity instanceof Entity realEntity) {
			CarriageEntityHandler.onEntityEnterSection(realEntity, oldSection.get(), newSection);
		}
	}
}
