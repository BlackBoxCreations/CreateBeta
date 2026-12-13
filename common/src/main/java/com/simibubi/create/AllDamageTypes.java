package com.simibubi.create;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;


public class AllDamageTypes {
	public static final ResourceKey<DamageType> CRUSH = register("crush");
	/**
	 * The Looting level crushing wheels kill with.
	 */
	public static final int CRUSH_LOOTING_LEVEL = 2;
	public static final ResourceKey<DamageType> CUCKOO_SURPRISE = register("cuckoo_surprise");
	public static final ResourceKey<DamageType> FAN_FIRE = register("fan_fire");
	public static final ResourceKey<DamageType> FAN_LAVA = register("fan_lava");
	public static final ResourceKey<DamageType> DRILL = register("mechanical_drill");
	public static final ResourceKey<DamageType> ROLLER = register("mechanical_roller");
	public static final ResourceKey<DamageType> SAW = register("mechanical_saw");
	public static final ResourceKey<DamageType> POTATO_CANNON = register("potato_cannon");
	public static final ResourceKey<DamageType> RUN_OVER = register("run_over");

	private static ResourceKey<DamageType> register(String name) {
		return ResourceKey.create(Registries.DAMAGE_TYPE, Identifier.fromNamespaceAndPath(Create.ID, name));
	}

	public static void register() {
	}
}
