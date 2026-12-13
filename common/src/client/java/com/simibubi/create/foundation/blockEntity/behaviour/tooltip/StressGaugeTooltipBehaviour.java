package com.simibubi.create.foundation.blockEntity.behaviour.tooltip;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.api.equipment.goggles.IHaveHoveringInformation;
import com.simibubi.create.content.kinetics.gauge.GaugeObservedPacket;
import com.simibubi.create.content.kinetics.gauge.StressGaugeBlockEntity;

import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

/**
 * The stress gauge's goggle lines come from its block entity; looking at one also tells the server, so it keeps the
 * gauge's network numbers fresh for this player.
 */
public class StressGaugeTooltipBehaviour extends TooltipBehaviour<StressGaugeBlockEntity> implements IHaveGoggleInformation, IHaveHoveringInformation {
	public StressGaugeTooltipBehaviour(StressGaugeBlockEntity be) {
		super(be);
	}

	@Override
	public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
		if (!blockEntity.addToGoggleTooltip(tooltip, isPlayerSneaking)) {
			return false;
		}
		BlockPos pos = blockEntity.getBlockPos();
		if (!pos.equals(StressGaugeBlockEntity.lastSent)) {
			CatnipServices.NETWORK.sendToServer(new GaugeObservedPacket(StressGaugeBlockEntity.lastSent = pos));
		}
		return true;
	}

	@Override
	public boolean addToTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
		return blockEntity.addToTooltip(tooltip, isPlayerSneaking);
	}
}
