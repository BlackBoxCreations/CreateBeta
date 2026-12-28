package com.simibubi.create.content.logistics.packager;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.api.packager.InventoryIdentifier;

import net.minecraft.world.Container;

public record IdentifiedInventory(@Nullable InventoryIdentifier identifier, Container handler) {
}
