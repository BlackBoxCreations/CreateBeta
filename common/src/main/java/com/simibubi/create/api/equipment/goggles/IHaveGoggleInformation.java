package com.simibubi.create.api.equipment.goggles;

import java.util.List;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveCustomOverlayIcon;
import com.simibubi.create.foundation.utility.CreateLang;
import com.simibubi.create.infrastructure.fluids.FluidInventory;
import com.simibubi.create.infrastructure.fluids.FluidStack;
import com.simibubi.create.infrastructure.fluids.FluidUnits;

import net.createmod.catnip.lang.LangBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Implement this interface on the {@link BlockEntity} that wants to add info to the goggle overlay
 */
public non-sealed interface IHaveGoggleInformation extends IHaveCustomOverlayIcon {
	/**
	 * This method will be called when looking at a {@link BlockEntity} that implements this interface
	 *
	 * @return {@code true} if the tooltip creation was successful and should be
	 * displayed, or {@code false} if the overlay should not be displayed
	 */
	default boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
		return false;
	}

	default boolean containedFluidTooltip(
		List<Component> tooltip,
		boolean isPlayerSneaking,
		@Nullable FluidInventory handler
	) {
		if (handler == null) {
			return false;
		}

		int size = handler.size();
		if (size == 0) {
			return false;
		}

		LangBuilder mb = CreateLang.translate("generic.unit.millibuckets");
		CreateLang.translate("gui.goggles.fluid_container").forGoggles(tooltip);

		boolean isEmpty = true;
		for (int i = 0; i < size; i++) {
			FluidStack fluidStack = handler.getStack(i);
			if (fluidStack.isEmpty()) {
				continue;
			}

			CreateLang.fluidName(fluidStack).style(ChatFormatting.GRAY).forGoggles(tooltip, 1);

			CreateLang.builder()
				.add(CreateLang.number((double) fluidStack.getAmount() / FluidUnits.MB).add(mb).style(ChatFormatting.GOLD))
				.text(ChatFormatting.GRAY, " / ")
				.add(CreateLang.number((double) handler.getMaxAmount(fluidStack) / FluidUnits.MB).add(mb)
					.style(ChatFormatting.DARK_GRAY)).forGoggles(tooltip, 1);

			isEmpty = false;
		}

		if (size > 1) {
			if (isEmpty) {
				tooltip.removeLast();
			}
			return true;
		}

		if (!isEmpty) {
			return true;
		}

		CreateLang.translate("gui.goggles.fluid_container.capacity")
			.add(CreateLang.number((double) handler.getMaxAmountPerStack() / FluidUnits.MB).add(mb).style(ChatFormatting.GOLD))
			.style(ChatFormatting.GRAY).forGoggles(tooltip, 1);

		return true;
	}

}