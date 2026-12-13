package com.simibubi.create;

import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.logging.LogUtils;
import com.simibubi.create.api.registry.CreateBuiltInRegistries;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.compat.CompatMod;
import com.simibubi.create.content.decoration.encasing.EncasingRegistry;
import com.simibubi.create.content.equipment.armor.AllArmorMaterials;
import com.simibubi.create.content.equipment.armor.AllEquipmentAssetKeys;
import com.simibubi.create.content.equipment.potatoCannon.AllPotatoProjectileBlockHitActions;
import com.simibubi.create.content.equipment.potatoCannon.AllPotatoProjectileEntityHitActions;
import com.simibubi.create.content.equipment.potatoCannon.AllPotatoProjectileRenderModes;
import com.simibubi.create.content.equipment.tool.AllToolMaterials;
import com.simibubi.create.content.fluids.AllFlowCollision;
import com.simibubi.create.content.fluids.tank.BoilerHeaters;
import com.simibubi.create.content.kinetics.TorquePropagator;
import com.simibubi.create.content.kinetics.fan.processing.AllFanProcessingTypes;
import com.simibubi.create.content.kinetics.mechanicalArm.AllArmInteractionPointTypes;
import com.simibubi.create.content.logistics.item.filter.attribute.AllItemAttributeTypes;
import com.simibubi.create.content.logistics.packagePort.AllPackagePortTargetTypes;
import com.simibubi.create.content.logistics.packager.AllUnpackingHandlers;
import com.simibubi.create.content.logistics.packagerLink.GlobalLogisticsManager;
import com.simibubi.create.content.redstone.link.RedstoneLinkNetworkHandler;
import com.simibubi.create.content.schematics.ServerSchematicLoader;
import com.simibubi.create.content.trains.GlobalRailwayManager;
import com.simibubi.create.content.trains.bogey.AllBogeySizes;
import com.simibubi.create.content.trains.track.AllPortalTracks;
import com.simibubi.create.foundation.CreateNBTProcessors;
import com.simibubi.create.foundation.advancement.AllAdvancements;
import com.simibubi.create.infrastructure.config.AllConfigs;
import com.simibubi.create.infrastructure.worldgen.AllFeatures;
import com.simibubi.create.infrastructure.worldgen.AllPlacedFeatures;
import com.simibubi.create.infrastructure.worldgen.AllPlacementModifiers;
import com.simibubi.create.platform.Services;

import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;

public class Create {
	public static final String ID = "create";
	public static final String NAME = "Create";
	public static final Logger LOGGER = LogUtils.getLogger();
	public static final String VERSION = Services.PLATFORM.getMod(ID).orElseThrow().version();
	public static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
	public static boolean Lazy;

	/**
	 * An id in Create's namespace, e.g. {@code asResource("cogwheel")} for {@code create:cogwheel}.
	 */
	public static Identifier asResource(String path) {
		return Identifier.fromNamespaceAndPath(ID, path);
	}

	public static @Nullable MinecraftServer SERVER;
	public static TorquePropagator TORQUE_PROPAGATOR;
	public static GlobalRailwayManager RAILWAYS;
	public static RedstoneLinkNetworkHandler REDSTONE_LINK_NETWORK_HANDLER;
	public static GlobalLogisticsManager LOGISTICS;
	public static ServerSchematicLoader SCHEMATIC_RECEIVER;

	/**
	 * Runs once the loader has finished its own setup. On Fabric with Fabric API the registries are still open here,
	 * so Create registers its content now; otherwise registration happens when the loader opens them.
	 */
	public static void initialize() {
		if (Lazy) {
			register();
		}
		AllConfigs.register();
	}

	public static void register() {
		TORQUE_PROPAGATOR = new TorquePropagator();
		RAILWAYS = new GlobalRailwayManager();
		REDSTONE_LINK_NETWORK_HANDLER = new RedstoneLinkNetworkHandler();
		LOGISTICS = new GlobalLogisticsManager();
		SCHEMATIC_RECEIVER = new ServerSchematicLoader();
		CreateRegistries.register();
		CreateBuiltInRegistries.register();
		AllPackageStyles.register();
		AllToolMaterials.register();
		AllArmorMaterials.register();
		EncasingRegistry.register();
		BlockStressValues.register();
		AllItemIds.register();
		AllItems.init();
		AllFlowCollision.register();
		AllSoundEvents.register();
		AllParticleTypes.register();
		AllDataComponents.register();
		AllDamageTypes.register();
		AllPackets.register();
		AllCreativeModeTabs.register();
		AllContraptionTypes.register();
		AllEntityTypes.register();
		AllBlockEntityTypes.register();
		AllAdvancements.register();
		AllRecipeTypes.register();
		AllRecipeSerializers.register();
		AllRecipeSets.register();
		AllFluidItemInventory.register();
		AllTransfer.register();
		AllOpenPipeEffectHandlers.register();
		AllArmInteractionPointTypes.register();
		AllFanProcessingTypes.register();
		BoilerHeaters.register();
		AllSynchedDatas.register();
		AllMountedStorageTypes.register();
		AllMovementBehaviours.register();
		AllContraptionMovementSettings.register();
		AllInteractionBehaviours.register();
		AllEquipmentAssetKeys.register();
		AllTrackMaterials.register();
		AllDisplayTargets.register();
		AllDisplaySources.register();
		AllMapDecorationTypes.register();
		AllBogeySizes.register();
		AllBogeyStyles.register();
		AllPortalTracks.register();
		AllSchedules.register();
		AllMenuTypes.register();
		AllAssemblyRecipeNames.register();
		AllPotatoProjectileRenderModes.register();
		AllPotatoProjectileBlockHitActions.register();
		AllPotatoProjectileEntityHitActions.register();
		AllItemAttributeTypes.register();
		AllPackagePortTargetTypes.register();
		AllUnpackingHandlers.register();
		AllFuelTimes.register();
		AllStructureProcessorTypes.register();
		AllDispenseBehaviorTypes.register();
		CreateNBTProcessors.register();
		AllFeatures.register();
		AllPlacedFeatures.register();
		AllPlacementModifiers.register();
		AllMountedDispenseItemBehaviors.register();
		AllBlockSpoutingBehaviours.register();
		AllDataComponentPredicates.register();
		AllTrimPatterns.register();
		AllResourceModifies.register();
		AllSavedDataType.register();
		CompatMod.register();
	}
}