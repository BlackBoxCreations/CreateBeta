package com.simibubi.create.content.logistics.packager;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.api.packager.InventoryIdentifier;

import net.minecraft.world.Container;

/**
 * An item inventory, possibly with an associated InventoryIdentifier.
 */
public record IdentifiedInventory(@Nullable InventoryIdentifier identifier, Container handler) {
}
