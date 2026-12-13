package com.simibubi.create.neoforge;

import java.util.stream.Stream;

import com.simibubi.create.AllDynamicRegistries;
import com.simibubi.create.AllEntityAttributes;
import com.simibubi.create.AllSynchedDatas;
import com.simibubi.create.Create;
import com.simibubi.create.LegacyIds;
import com.simibubi.create.api.registry.CreateBuiltInRegistries;
import com.simibubi.create.api.registry.CreateRegisterPlugin;
import com.simibubi.create.compat.Mods;
import com.simibubi.create.compat.computercraft.NeoForgeComputerCraft;
import com.simibubi.create.compat.curios.Curios;
import com.simibubi.create.content.logistics.redstoneRequester.RedstoneRequesterMenu.SorterProofSlot;
import com.simibubi.create.foundation.data.RuntimeDataGenerator;
import com.simibubi.create.foundation.pack.DynamicPack;
import com.simibubi.create.platform.Services;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackMetadataResources;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.InterModComms;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.event.lifecycle.InterModEnqueueEvent;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.NewDatapackRegistryEvent;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegisterEvent;


/**
 * Create on NeoForge. Create's content registers straight into the game's registries, so it all goes in during the
 * first {@link RegisterEvent}: NeoForge keeps every registry open until the last one has had its event.
 */
@Mod(Create.ID)
public class CreateNeoForge {
	private boolean registered;

	public CreateNeoForge(IEventBus modBus) {
		Create.Lazy = true;
		modBus.addListener(this::newRegistries);
		modBus.addListener(this::register);
		modBus.addListener(this::newDatapackRegistries);
		modBus.addListener(this::entityAttributes);
		modBus.addListener(this::capabilities);
		modBus.addListener(this::addPacks);
		modBus.addListener(this::commonSetup);
		modBus.addListener(this::sendImc);
		NeoForgeGameEvents.register(NeoForge.EVENT_BUS);
	}

	private void newRegistries(NewRegistryEvent event) {
		CreateBuiltInRegistries.register();
		NeoForgeGameHelper.registerRegistries(event);
	}

	private void register(RegisterEvent event) {
		if (registered) {
			return;
		}
		registered = true;
		CreateRegisterPlugin.registerFluid();
		CreateRegisterPlugin.registerBlock();
		NeoForgeFluidTypes.register();
		Create.initialize();
		LegacyIds.all().forEach((key, table) -> {
			Registry<?> registry = BuiltInRegistries.REGISTRY.getValue(key.identifier());
			table.forEach(registry::addAlias);
		});
		AllSynchedDatas.HANDLERS.forEach((name, serializer) -> Registry.register(
			NeoForgeRegistries.ENTITY_DATA_SERIALIZERS,
			Identifier.fromNamespaceAndPath(Create.ID, name),
			serializer
		));
	}

	private void newDatapackRegistries(NewDatapackRegistryEvent event) {
		CreateRegisterPlugin.registerDataLoader();
		AllDynamicRegistries.ALL.forEach(data -> addWorldRegistry(event, data));
	}

	@SuppressWarnings("unchecked")
	private static <T> void addWorldRegistry(NewDatapackRegistryEvent event, RegistryDataLoader.RegistryData<T> data) {
		ResourceKey<Registry<T>> key = (ResourceKey<Registry<T>>) data.key();
		event.<T>worldRegistry(builder -> builder.key(key)
			.codec(data.elementCodec())
			.networkCodec(data.elementCodec())
			.validator(data.validator()));
	}

	private void entityAttributes(EntityAttributeCreationEvent event) {
		CreateRegisterPlugin.registerEntityAttributes();
		AllEntityAttributes.ATTRIBUTES.forEach((type, attributes) -> event.put(type, attributes.get().build()));
	}

	private void capabilities(RegisterCapabilitiesEvent event) {
		NeoForgeTransferHelper.registerCapabilities(event);
		if (Mods.COMPUTERCRAFT.isLoaded()) {
			NeoForgeComputerCraft.registerCapabilities(event);
		}
	}

	private void addPacks(AddPackFindersEvent event) {
		if (event.getPackType() == PackType.SERVER_DATA) {
			DynamicPack dynamicPack = new DynamicPack(
				"create:dynamic_data",
				Component.translatable("advancement.create.root"),
				PackType.SERVER_DATA
			);
			RuntimeDataGenerator.insertIntoPack(dynamicPack);
			if (!dynamicPack.isEmpty()) {
				Pack.ResourcesSupplier resources = new Pack.ResourcesSupplier() {
					@Override
					public PackMetadataResources openMetadata(PackLocationInfo location) {
						return dynamicPack;
					}

					@Override
					public Stream<PackResources> openResources(PackLocationInfo location, Pack.Metadata metadata) {
						return Stream.of(dynamicPack);
					}
				};
				PackSelectionConfig position = new PackSelectionConfig(false, Pack.Position.BOTTOM, false);
				Pack pack = Pack.readMetaAndCreate(dynamicPack.location(), resources, PackType.SERVER_DATA, position);
				event.addRepositorySource(consumer -> consumer.accept(pack));
			}
		} else if (event.getPackType() == PackType.CLIENT_RESOURCES) {
			if (Services.PLATFORM.isModLoaded("holdmyitems")) {
				event.addPackFinders(
					Identifier.fromNamespaceAndPath(Create.ID, "resourcepacks/holdmyitems"),
					PackType.CLIENT_RESOURCES,
					Component.literal("Create & Hold My Items"),
					PackSource.BUILT_IN,
					true,
					Pack.Position.TOP
				);
			}
			event.addPackFinders(
				Identifier.fromNamespaceAndPath(Create.ID, "resourcepacks/legacy_copper"),
				PackType.CLIENT_RESOURCES,
				Component.literal("Create legacy copper"),
				PackSource.BUILT_IN,
				false,
				Pack.Position.TOP
			);
		}
	}

	/**
	 * Tells Inventory Sorter to keep out of the redstone requester's filter slots.
	 */
	private void sendImc(InterModEnqueueEvent event) {
		InterModComms.sendTo("inventorysorter", "slotblacklist", SorterProofSlot.class::getName);
	}

	private void commonSetup(FMLCommonSetupEvent event) {
		if (Mods.COMPUTERCRAFT.isLoaded()) {
			event.enqueueWork(NeoForgeComputerCraft::registerDisplaySources);
		}
		if (Mods.CURIOS.isLoaded()) {
			event.enqueueWork(Curios::register);
		}
	}
}
