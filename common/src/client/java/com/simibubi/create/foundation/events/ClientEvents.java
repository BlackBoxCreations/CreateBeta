package com.simibubi.create.foundation.events;

import com.simibubi.create.Create;
import com.simibubi.create.CreateClient;
import com.simibubi.create.compat.Mods;
import com.simibubi.create.compat.trainmap.JourneyTrainMap;
import com.simibubi.create.compat.trainmap.XaeroTrainMap;
import com.simibubi.create.content.contraptions.ContraptionHandlerClient;
import com.simibubi.create.content.contraptions.actors.seat.ContraptionPlayerPassengerRotation;
import com.simibubi.create.content.contraptions.actors.trainControls.ControlsHandler;
import com.simibubi.create.content.contraptions.chassis.ChassisRangeDisplay;
import com.simibubi.create.content.contraptions.minecart.CouplingHandlerClient;
import com.simibubi.create.content.contraptions.minecart.CouplingRenderer;
import com.simibubi.create.content.contraptions.minecart.capability.CapabilityMinecartController;
import com.simibubi.create.content.contraptions.wrench.RadialWrenchHandler;
import com.simibubi.create.content.decoration.girder.GirderWrenchBehaviorHandler;
import com.simibubi.create.content.equipment.armor.CardboardArmorHandler;
import com.simibubi.create.content.equipment.armor.CardboardArmorHandlerClient;
import com.simibubi.create.content.equipment.armor.CardboardArmorStealthOverlay;
import com.simibubi.create.content.equipment.armor.DivingBootsItem;
import com.simibubi.create.content.equipment.blueprint.BlueprintOverlayRenderer;
import com.simibubi.create.content.equipment.clipboard.ClipboardValueSettingsClientHandler;
import com.simibubi.create.content.equipment.extendoGrip.ExtendoGripRenderHandler;
import com.simibubi.create.content.equipment.symmetryWand.SymmetryHandlerClient;
import com.simibubi.create.content.equipment.toolbox.ToolboxHandlerClient;
import com.simibubi.create.content.equipment.zapper.terrainzapper.WorldshaperRenderHandler;
import com.simibubi.create.content.kinetics.KineticDebugger;
import com.simibubi.create.content.kinetics.belt.item.BeltConnectorHandler;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorConnectionHandler;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorInteractionHandler;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorRidingHandler;
import com.simibubi.create.content.kinetics.drill.CobbleGenOptimisation;
import com.simibubi.create.content.kinetics.fan.AirCurrentClient;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPointHandler;
import com.simibubi.create.content.kinetics.turntable.TurntableHandler;
import com.simibubi.create.content.logistics.depot.EjectorTargetHandler;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelConnectionHandler;
import com.simibubi.create.content.logistics.packagePort.PackagePortTargetSelectionHandler;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedClientHandler;
import com.simibubi.create.content.logistics.tableCloth.TableClothOverlayRenderer;
import com.simibubi.create.content.redstone.displayLink.ClickToLinkHandler;
import com.simibubi.create.content.redstone.link.LinkRenderer;
import com.simibubi.create.content.redstone.link.controller.LinkedControllerClientHandler;
import com.simibubi.create.content.trains.CameraDistanceModifier;
import com.simibubi.create.content.trains.GlobalRailwayManagerClient;
import com.simibubi.create.content.trains.TrainHUD;
import com.simibubi.create.content.trains.entity.TrainRelocatorClient;
import com.simibubi.create.content.trains.track.CurvedTrackInteraction;
import com.simibubi.create.content.trains.track.TrackPlacementClient;
import com.simibubi.create.content.trains.track.TrackTargetingClient;
import com.simibubi.create.foundation.blockEntity.behaviour.edgeInteraction.EdgeInteractionRenderer;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringRenderer;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueHandler;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueRenderer;
import com.simibubi.create.foundation.sound.SoundScapes;
import com.simibubi.create.foundation.utility.CameraAngleAnimationService;
import com.simibubi.create.foundation.utility.ServerSpeedProviderClient;
import com.simibubi.create.foundation.utility.TickBasedCache;

import dev.engine_room.flywheel.lib.util.LevelAttached;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.data.WorldAttached;
import net.createmod.catnip.ghostblock.GhostBlocks;
import net.createmod.catnip.levelWrappers.WrappedClientLevel;
import net.createmod.catnip.outliner.Outliner;
import net.createmod.catnip.placement.PlacementClient;
import net.createmod.ponder.Ponder;
import net.createmod.ponder.foundation.PonderTooltipHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * Create's client-side game hooks, called by each loader at the matching moment: NeoForge forwards its events here,
 * Fabric calls in from a few mixins.
 */
public class ClientEvents {

	public static void onTickPre(Minecraft mc) {
		AnimationTickHolder.tick(mc);
		PonderTooltipHandler.tick();
		if (mc.level == null || mc.player == null) {
			return;
		}
		PlacementClient.tick(mc);
		GhostBlocks.getInstance().tickGhosts();
		Outliner.getInstance().tickOutlines();
		LinkedControllerClientHandler.tick(mc);
		ControlsHandler.tick(mc);
		AirCurrentClient.tickClientPlayerSounds();
	}

	public static void onTick(Minecraft mc) {
		ClientLevel level = mc.level;
		if (level == null || mc.player == null) {
			return;
		}
		SoundScapes.tick();
		CreateClient.SCHEMATIC_SENDER.tick(mc);
		CreateClient.SCHEMATIC_AND_QUILL_HANDLER.tick(mc);
		CreateClient.GLUE_HANDLER.tick(mc);
		CreateClient.SCHEMATIC_HANDLER.tick(mc);
		CreateClient.ZAPPER_RENDER_HANDLER.tick();
		CreateClient.POTATO_CANNON_RENDER_HANDLER.tick();
		CreateClient.SOUL_PULSE_EFFECT_HANDLER.tick(level);
		GlobalRailwayManagerClient.tick(mc);
		ContraptionHandlerClient.tick(level);
		CapabilityMinecartController.tick(level);
		ServerSpeedProviderClient.clientTick(mc);
		BeltConnectorHandler.tick(mc);
		FilteringRenderer.tick(mc);
		LinkRenderer.tick(mc);
		ScrollValueRenderer.tick(mc);
		ChassisRangeDisplay.tick(mc);
		EdgeInteractionRenderer.tick(mc);
		GirderWrenchBehaviorHandler.tick(mc);
		WorldshaperRenderHandler.tick(mc);
		CouplingHandlerClient.tick(mc);
		CouplingRenderer.tickDebugModeRenders(mc);
		KineticDebugger.tick(mc);
		ExtendoGripRenderHandler.tick(mc);
		ArmInteractionPointHandler.tick(mc);
		EjectorTargetHandler.tick(mc);
		BlueprintOverlayRenderer.tick(mc);
		ToolboxHandlerClient.clientTick();
		RadialWrenchHandler.clientTick();
		TrackTargetingClient.clientTick(mc);
		TrackPlacementClient.clientTick(mc);
		TrainRelocatorClient.clientTick(mc);
		ClickToLinkHandler.clientTick(mc);
		CurvedTrackInteraction.clientTick(mc);
		CameraDistanceModifier.tick();
		CameraAngleAnimationService.tick(mc);
		TrainHUD.tick(mc);
		ClipboardValueSettingsClientHandler.clientTick(mc);
		CreateClient.VALUE_SETTINGS_HANDLER.tick(mc);
		ScrollValueHandler.tick(mc);
		ContraptionPlayerPassengerRotation.tick(mc);
		TurntableHandler.tick(mc);
		ChainConveyorInteractionHandler.clientTick(mc);
		ChainConveyorRidingHandler.clientTick(mc);
		ChainConveyorConnectionHandler.clientTick(mc);
		PackagePortTargetSelectionHandler.tick(mc);
		LogisticallyLinkedClientHandler.tick(mc);
		TableClothOverlayRenderer.tick(mc);
		CardboardArmorStealthOverlay.clientTick(mc);
		FactoryPanelConnectionHandler.clientTick(mc);
		TickBasedCache.clientTick();
		SymmetryHandlerClient.onClientTick(mc);
		if (Mods.JOURNEYMAP.isLoaded()) {
			JourneyTrainMap.tick();
		}
		if (Mods.XAEROWORLDMAP.isLoaded()) {
			XaeroTrainMap.tick();
		}
	}

	public static void onLeave() {
		CreateClient.RAILWAYS.cleanUp();
		CameraDistanceModifier.reset();
	}

	public static void onLoadWorld(ClientLevel level) {
		if (!(level instanceof WrappedClientLevel)) {
			CreateClient.invalidateRenderers();
			AnimationTickHolder.reset();
			Ponder.invalidateRenderers();
		}
		Create.REDSTONE_LINK_NETWORK_HANDLER.onLoadWorld(level);
	}

	public static void onUnloadWorld(ClientLevel level) {
		LevelAttached.invalidateLevel(level);
		CreateClient.invalidateRenderers();
		CreateClient.SOUL_PULSE_EFFECT_HANDLER.refresh();
		AnimationTickHolder.reset();
		ControlsHandler.levelUnloaded();
		WorldAttached.invalidateWorld(level);
		CobbleGenOptimisation.invalidateWorld(level);
		Ponder.invalidateRenderers();
	}

	public static void onPlayerTick(Player player) {
		if (player instanceof AbstractClientPlayer clientPlayer) {
			CardboardArmorHandlerClient.keepCacheAliveDesignDespiteNotRendering(clientPlayer);
		}
		if (player instanceof RemotePlayer remotePlayer) {
			ContraptionHandlerClient.preventRemotePlayersWalkingAnimations(remotePlayer);
		}
	}

	public static void onEntityTick(Entity entity) {
		CapabilityMinecartController.entityTick(entity);
		DivingBootsItem.accelerateDescentUnderwater(entity);
		CardboardArmorHandler.mobsMayLoseTargetWhenItIsWearingCardboard(entity);
	}

	public static void onEntityAdded(Entity entity, ClientLevel level) {
		ContraptionHandlerClient.addSpawnedContraptionsToCollisionList(entity, level);
		CapabilityMinecartController.attach(entity);
	}
}
