package com.simibubi.create.compat.computercraft;

import dan200.computercraft.api.peripheral.PeripheralCapability;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Hooks Create's peripherals and computer display source into CC:Tweaked on NeoForge.
 */
public class NeoForgeComputerCraft {
	public static void registerCapabilities(RegisterCapabilitiesEvent event) {
		AllComputerPeripherals.types().forEach(type -> registerPeripheral(event, type));
	}

	/**
	 * Runs once every block exists.
	 */
	public static void registerDisplaySources() {
		AllComputerDisplaySource.SUPPORT_BLOCK.forEach(id -> BuiltInRegistries.BLOCK.getOptional(id)
			.ifPresent(block -> AllComputerDisplaySource.onBlockRegistered(id, block)));
	}

	private static <T extends BlockEntity> void registerPeripheral(RegisterCapabilitiesEvent event, BlockEntityType<T> type) {
		event.registerBlockEntity(
			PeripheralCapability.get(),
			type,
			(blockEntity, direction) -> AllComputerPeripherals.find(blockEntity)
		);
	}
}
