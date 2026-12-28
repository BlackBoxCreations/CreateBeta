package com.simibubi.create.content.equipment.armor;

import com.simibubi.create.Create;

import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;


public class AllEquipmentAssetKeys {
	public static final ResourceKey<EquipmentAsset> COPPER = register("copper");
	public static final ResourceKey<EquipmentAsset> NETHERITE = register("netherite");
	public static final ResourceKey<EquipmentAsset> CARDBOARD = register("cardboard");

	private static ResourceKey<EquipmentAsset> register(String name) {
		return ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(Create.ID, name));
	}

	public static void register() {
	}
}
