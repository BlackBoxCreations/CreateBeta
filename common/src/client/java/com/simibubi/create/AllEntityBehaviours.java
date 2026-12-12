package com.simibubi.create;

import java.util.function.Function;

import com.simibubi.create.AllEntityTypes;
import com.simibubi.create.api.behaviour.EntityBehaviour;
import com.simibubi.create.foundation.entity.behaviour.CarriageAudioBehaviour;
import com.simibubi.create.foundation.entity.behaviour.CarriageParticleBehaviour;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

public class AllEntityBehaviours {
	@SuppressWarnings("unchecked")
	@SafeVarargs
	public static <T extends Entity> void add(EntityType<T> type, Function<T, EntityBehaviour<?>>... factories) {
		for (Function<T, EntityBehaviour<?>> factory : factories) {
			EntityBehaviour.CLIENT_REGISTRY.add(type, (Function<Entity, EntityBehaviour<?>>) factory);
		}
	}

	public static void register() {
		add(AllEntityTypes.CARRIAGE_CONTRAPTION.get(), CarriageAudioBehaviour::new, CarriageParticleBehaviour::new);
	}
}
