package com.simibubi.create.api.registry;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.behaviour.display.DisplayTarget;
import com.simibubi.create.api.contraption.ContraptionType;
import com.simibubi.create.api.contraption.storage.fluid.MountedFluidStorageType;
import com.simibubi.create.api.contraption.storage.item.MountedItemStorageType;
import com.simibubi.create.api.equipment.potatoCannon.PotatoProjectileBlockHitAction;
import com.simibubi.create.api.equipment.potatoCannon.PotatoProjectileEntityHitAction;
import com.simibubi.create.api.equipment.potatoCannon.PotatoProjectileRenderMode;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingTypeRegistry;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPointType;
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttributeType;
import com.simibubi.create.content.logistics.packagePort.PackagePortTargetType;
import com.simibubi.create.foundation.gui.menu.MenuType;
import com.simibubi.create.platform.services.IGameHelper;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

public class CreateBuiltInRegistries {
	public static final Registry<ArmInteractionPointType> ARM_INTERACTION_POINT_TYPE = register(
		CreateRegistries.ARM_INTERACTION_POINT_TYPE,
		ArmInteractionPointType::register
	);
	public static final Registry<FanProcessingType> FAN_PROCESSING_TYPE = register(
		CreateRegistries.FAN_PROCESSING_TYPE,
		FanProcessingTypeRegistry::register
	);
	public static final Registry<ItemAttributeType> ITEM_ATTRIBUTE_TYPE = register(CreateRegistries.ITEM_ATTRIBUTE_TYPE);
	public static final Registry<DisplaySource> DISPLAY_SOURCE = register(CreateRegistries.DISPLAY_SOURCE);
	public static final Registry<DisplayTarget> DISPLAY_TARGET = register(CreateRegistries.DISPLAY_TARGET);
	public static final Registry<MountedItemStorageType<?>> MOUNTED_ITEM_STORAGE_TYPE = registerIntrusive(
		CreateRegistries.MOUNTED_ITEM_STORAGE_TYPE);
	public static final Registry<MountedFluidStorageType<?>> MOUNTED_FLUID_STORAGE_TYPE = register(CreateRegistries.MOUNTED_FLUID_STORAGE_TYPE);
	public static final Registry<ContraptionType> CONTRAPTION_TYPE = registerIntrusive(CreateRegistries.CONTRAPTION_TYPE);
	public static final Registry<MapCodec<? extends PotatoProjectileRenderMode>> POTATO_PROJECTILE_RENDER_MODE = register(
		CreateRegistries.POTATO_PROJECTILE_RENDER_MODE);
	public static final Registry<MapCodec<? extends PotatoProjectileEntityHitAction>> POTATO_PROJECTILE_ENTITY_HIT_ACTION = register(
		CreateRegistries.POTATO_PROJECTILE_ENTITY_HIT_ACTION);
	public static final Registry<MapCodec<? extends PotatoProjectileBlockHitAction>> POTATO_PROJECTILE_BLOCK_HIT_ACTION = register(
		CreateRegistries.POTATO_PROJECTILE_BLOCK_HIT_ACTION);
	public static final Registry<PackagePortTargetType> PACKAGE_PORT_TARGET_TYPE = register(CreateRegistries.PACKAGE_PORT_TARGET_TYPE);
	public static final Registry<MenuType<?>> MENU_TYPE = register(CreateRegistries.MENU_TYPE);

	private static <T> Registry<T> register(ResourceKey<? extends Registry<T>> key) {
		return IGameHelper.INSTANCE.createRegistry(key, false, null);
	}

	private static <T> Registry<T> register(ResourceKey<? extends Registry<T>> key, Runnable onBake) {
		return IGameHelper.INSTANCE.createRegistry(key, false, onBake);
	}

	private static <T> Registry<T> registerIntrusive(ResourceKey<? extends Registry<T>> key) {
		return IGameHelper.INSTANCE.createRegistry(key, true, null);
	}

	public static void register() {
	}
}