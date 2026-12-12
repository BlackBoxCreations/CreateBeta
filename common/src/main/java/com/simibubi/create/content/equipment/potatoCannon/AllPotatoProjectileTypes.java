package com.simibubi.create.content.equipment.potatoCannon;

import com.simibubi.create.Create;
import com.simibubi.create.api.equipment.potatoCannon.PotatoCannonProjectileType;
import com.simibubi.create.api.registry.CreateRegistries;

import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;


public class AllPotatoProjectileTypes {
	public static final ResourceKey<PotatoCannonProjectileType> FALLBACK = ResourceKey.create(
		CreateRegistries.POTATO_PROJECTILE_TYPE,
		Identifier.fromNamespaceAndPath(Create.ID, "fallback")
	);
}
