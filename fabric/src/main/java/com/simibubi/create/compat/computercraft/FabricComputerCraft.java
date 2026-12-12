package com.simibubi.create.compat.computercraft;

import dan200.computercraft.api.peripheral.PeripheralLookup;
import net.fabricmc.fabric.api.event.registry.RegistryEntryAddedCallback;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Hooks Create's peripherals and computer display source into CC:Tweaked through Fabric API.
 */
public class FabricComputerCraft {
	public static void register() {
		AllComputerPeripherals.types().forEach(type -> registerPeripheral(type));
		BuiltInRegistries.BLOCK.forEach(block -> AllComputerDisplaySource.onBlockRegistered(
			BuiltInRegistries.BLOCK.getKey(block),
			block
		));
		RegistryEntryAddedCallback.event(BuiltInRegistries.BLOCK)
			.register((rawId, id, block) -> AllComputerDisplaySource.onBlockRegistered(id, block));
	}

	private static <T extends BlockEntity> void registerPeripheral(BlockEntityType<T> type) {
		PeripheralLookup.get().registerForBlockEntity((blockEntity, direction) -> AllComputerPeripherals.find(blockEntity), type);
	}
}
