package com.simibubi.create;

import java.util.HashSet;
import java.util.Set;

import com.simibubi.create.content.contraptions.ControlledContraptionEntity;
import com.simibubi.create.content.contraptions.OrientedContraptionEntity;
import com.simibubi.create.content.contraptions.actors.seat.SeatEntity;
import com.simibubi.create.content.contraptions.gantry.GantryContraptionEntity;
import com.simibubi.create.content.contraptions.glue.SuperGlueEntity;
import com.simibubi.create.content.equipment.blueprint.BlueprintEntity;
import com.simibubi.create.content.equipment.potatoCannon.PotatoProjectileEntity;
import com.simibubi.create.content.logistics.box.PackageEntity;
import com.simibubi.create.content.logistics.depot.EjectorItemEntity;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.foundation.registry.entry.EntityEntry;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;


public class AllEntityTypes {
	public static final Set<EntityType<?>> NOT_SEND_VELOCITY = new HashSet<>();
	public static final EntityEntry<EjectorItemEntity> EJECTOR_ITEM = new EntityEntry<>(register(
		"ejector_item",
		EntityType.Builder.<EjectorItemEntity>of(EjectorItemEntity::new, MobCategory.MISC).noLootTable()
			.sized(0.25F, 0.25F).eyeHeight(0.2125F).clientTrackingRange(6).updateInterval(20)
	));
	public static final EntityEntry<OrientedContraptionEntity> ORIENTED_CONTRAPTION = new EntityEntry<>(register(
		"contraption",
		EntityType.Builder.of(OrientedContraptionEntity::new, MobCategory.MISC).sized(1, 1).fireImmune()
	));
	public static final EntityEntry<ControlledContraptionEntity> CONTROLLED_CONTRAPTION = new EntityEntry<>(register(
		"stationary_contraption",
		EntityType.Builder.of(ControlledContraptionEntity::new, MobCategory.MISC).sized(1, 1).clientTrackingRange(20)
			.updateInterval(40).fireImmune()
	));
	public static final EntityEntry<CarriageContraptionEntity> CARRIAGE_CONTRAPTION = new EntityEntry<>(register(
		"carriage_contraption",
		EntityType.Builder.of(CarriageContraptionEntity::new, MobCategory.MISC).sized(1, 1).clientTrackingRange(15)
			.fireImmune()
	));
	public static final EntityEntry<SuperGlueEntity> SUPER_GLUE = new EntityEntry<>(register(
		"super_glue",
		EntityType.Builder.<SuperGlueEntity>of(SuperGlueEntity::new, MobCategory.MISC).clientTrackingRange(10)
			.updateInterval(Integer.MAX_VALUE).fireImmune()
	));
	public static final EntityEntry<GantryContraptionEntity> GANTRY_CONTRAPTION = new EntityEntry<>(register(
		"gantry_contraption",
		EntityType.Builder.of(GantryContraptionEntity::new, MobCategory.MISC).sized(1, 1).clientTrackingRange(10)
			.updateInterval(40).fireImmune()
	));
	public static final EntityEntry<SeatEntity> SEAT = new EntityEntry<>(register(
		"seat",
		EntityType.Builder.<SeatEntity>of(SeatEntity::new, MobCategory.MISC).updateInterval(Integer.MAX_VALUE)
			.fireImmune().sized(0.25f, 0.35f)
	));
	public static final EntityEntry<PotatoProjectileEntity> POTATO_PROJECTILE = new EntityEntry<>(register(
		"potato_projectile",
		EntityType.Builder.of(PotatoProjectileEntity::new, MobCategory.MISC).clientTrackingRange(4).updateInterval(20)
			.sized(0.25f, 0.25f)
	));
	public static final EntityEntry<PackageEntity> PACKAGE = new EntityEntry<>(register(
		"package",
		EntityType.Builder.<PackageEntity>of(PackageEntity::new, MobCategory.MISC).clientTrackingRange(10)
			.updateInterval(3).sized(1, 1)
	));
	public static final EntityEntry<BlueprintEntity> CRAFTING_BLUEPRINT = new EntityEntry<>(register(
		"crafting_blueprint",
		EntityType.Builder.<BlueprintEntity>of(BlueprintEntity::new, MobCategory.MISC).clientTrackingRange(10)
			.updateInterval(Integer.MAX_VALUE).fireImmune()
	));

	private static <T extends Entity> EntityType<T> register(String id, EntityType.Builder<T> type) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(
			Registries.ENTITY_TYPE,
			Identifier.fromNamespaceAndPath(Create.ID, id)
		);
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, type.build(key));
	}

	public static void register() {
		NOT_SEND_VELOCITY.add(SUPER_GLUE.get());
		NOT_SEND_VELOCITY.add(CONTROLLED_CONTRAPTION.get());
		NOT_SEND_VELOCITY.add(GANTRY_CONTRAPTION.get());
		NOT_SEND_VELOCITY.add(SEAT.get());
		NOT_SEND_VELOCITY.add(CRAFTING_BLUEPRINT.get());
	}
}
