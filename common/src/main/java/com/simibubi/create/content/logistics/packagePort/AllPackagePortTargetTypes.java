package com.simibubi.create.content.logistics.packagePort;

import java.util.function.Supplier;

import com.simibubi.create.Create;
import com.simibubi.create.api.registry.CreateBuiltInRegistries;
import com.simibubi.create.content.logistics.packagePort.PackagePortTarget.ChainConveyorFrogportTarget;
import com.simibubi.create.content.logistics.packagePort.PackagePortTarget.TrainStationFrogportTarget;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;


public class AllPackagePortTargetTypes {
	public static final PackagePortTargetType CHAIN_CONVEYOR = register(
		"chain_conveyor",
		ChainConveyorFrogportTarget.Type::new
	);
	public static final PackagePortTargetType TRAIN_STATION = register(
		"train_station",
		TrainStationFrogportTarget.Type::new
	);

	public static PackagePortTargetType register(String name, Supplier<PackagePortTargetType> factory) {
		Identifier id = Identifier.fromNamespaceAndPath(Create.ID, name);
		PackagePortTargetType type = factory.get();
		Registry.register(CreateBuiltInRegistries.PACKAGE_PORT_TARGET_TYPE, id, type);
		return type;
	}

	public static void register() {
	}
}
