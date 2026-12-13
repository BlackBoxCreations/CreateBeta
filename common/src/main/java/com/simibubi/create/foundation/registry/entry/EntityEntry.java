package com.simibubi.create.foundation.registry.entry;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

/**
 * A registered entity type.
 */
public class EntityEntry<T extends Entity> extends RegistryEntry<EntityType<?>, EntityType<T>> {
	public EntityEntry(EntityType<T> type) {
		super(BuiltInRegistries.ENTITY_TYPE, type);
	}

	public boolean is(Entity entity) {
		return entity != null && entity.getType() == get();
	}
}
