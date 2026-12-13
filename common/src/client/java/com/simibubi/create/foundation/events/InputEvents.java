package com.simibubi.create.foundation.events;

import com.simibubi.create.CreateClient;
import com.simibubi.create.compat.Mods;
import com.simibubi.create.compat.trainmap.JourneyTrainMap;
import com.simibubi.create.compat.trainmap.XaeroTrainMap;
import com.simibubi.create.content.contraptions.ContraptionHandlerClient;
import com.simibubi.create.content.contraptions.elevator.ElevatorControlsHandler;
import com.simibubi.create.content.equipment.toolbox.ToolboxHandlerClient;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorConnectionHandler;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorInteractionHandler;
import com.simibubi.create.content.kinetics.chainConveyor.ChainPackageInteractionHandler;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelConnectionHandler;
import com.simibubi.create.content.logistics.packagePort.PackagePortTargetSelectionHandler;
import com.simibubi.create.content.redstone.link.controller.LinkedControllerClientHandler;
import com.simibubi.create.content.trains.TrainHUD;
import com.simibubi.create.content.trains.entity.TrainRelocatorClient;
import com.simibubi.create.content.trains.track.CurvedTrackInteraction;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;

/**
 * Create's mouse handling, called by each loader where it handles a mouse button, a scroll while no screen is open,
 * or a use, attack or pick click. Returning true means Create used the input and the game should not.
 */
public class InputEvents {

	public static boolean onMouseInput(Minecraft mc, int button, int action) {
		if (action == 0) {
			return false;
		}
		if (CreateClient.SCHEMATIC_HANDLER.onMouseInput(mc, button) || CreateClient.SCHEMATIC_AND_QUILL_HANDLER.onMouseInput(mc, button)) {
			return true;
		}
		boolean used = Mods.JOURNEYMAP.isLoaded() && JourneyTrainMap.mouseClick();
		if (Mods.XAEROWORLDMAP.isLoaded() && XaeroTrainMap.mouseClick()) {
			used = true;
		}
		return used;
	}

	public static boolean onMouseScrolled(Minecraft mc, double delta) {
		return CreateClient.SCHEMATIC_HANDLER.mouseScrolled(mc, delta) || CreateClient.SCHEMATIC_AND_QUILL_HANDLER.mouseScrolled(mc, delta)
			|| TrainHUD.onScroll(delta) || ElevatorControlsHandler.onScroll(mc, delta);
	}

	/**
	 * A use click with one hand, before the game acts on it.
	 */
	public static Click onUseClick(Minecraft mc, InteractionHand hand) {
		Click result = Click.PASS;
		if (hand == InteractionHand.MAIN_HAND && (CurvedTrackInteraction.onClickInput(mc, false) || CreateClient.GLUE_HANDLER.onMouseInput(mc, false)
			|| FactoryPanelConnectionHandler.onRightClick(mc) || ChainConveyorConnectionHandler.onRightClick(mc) || TrainRelocatorClient.onClicked(mc)
			|| ChainConveyorInteractionHandler.onUse(mc) || PackagePortTargetSelectionHandler.onUse(mc) || ChainPackageInteractionHandler.onUse(mc))) {
			result = Click.USED;
		} else if (ContraptionHandlerClient.rightClickingOnContraptionsGetsHandledLocally(mc, hand)) {
			result = Click.USED_QUIETLY;
		}
		if (hand == InteractionHand.MAIN_HAND) {
			LinkedControllerClientHandler.deactivateInLectern(mc.player);
		}
		return result;
	}

	/**
	 * An attack click, or a held attack on a block, before the game acts on it. True when Create used it.
	 */
	public static boolean onAttackClick(Minecraft mc) {
		return CurvedTrackInteraction.onClickInput(mc, true) || CreateClient.GLUE_HANDLER.onMouseInput(mc, true);
	}

	/**
	 * A pick block click. True when a toolbox handed over the item instead.
	 */
	public static boolean onPickClick(Minecraft mc) {
		return ToolboxHandlerClient.onPickItem(mc);
	}

	/**
	 * What a use click did: nothing, used with a swing of the hand, or used without one.
	 */
	public enum Click {
		PASS,
		USED,
		USED_QUIETLY
	}
}
