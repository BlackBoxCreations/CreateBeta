package com.simibubi.create.fabric.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.simibubi.create.foundation.events.CommonEvents;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;

/**
 * Entities joining a server level. Hooked at the uuid check rather than the head, so it sees the entity after the
 * common mixin has swapped a dropped item for its custom entity, as NeoForge's join event does.
 */
@Mixin(PersistentEntitySectionManager.class)
public class PersistentEntitySectionManagerMixin {
	@Inject(method = "addEntity(Lnet/minecraft/world/level/entity/EntityAccess;Z)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/entity/PersistentEntitySectionManager;addEntityUuid(Lnet/minecraft/world/level/entity/EntityAccess;)Z"))
	private void onEntityAdded(EntityAccess entity, boolean loaded, CallbackInfoReturnable<Boolean> cir) {
		if (entity instanceof Entity added) {
			CommonEvents.onEntityAdded(added, loaded);
		}
	}
}
