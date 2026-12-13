package com.simibubi.create.content.trains.schedule.destination;

import java.util.List;

import org.apache.commons.lang3.StringUtils;

import com.google.common.collect.ImmutableList;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.trains.schedule.destination.DestinationInstruction;
import com.simibubi.create.foundation.gui.widget.FilterEditBox;
import com.simibubi.create.foundation.utility.CreateLang;

import net.createmod.catnip.data.Pair;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class DestinationInstructionRender extends TextScheduleInstructionRender<DestinationInstruction> {
	@Override
	public Pair<ItemStack, Component> getSummary(DestinationInstruction input) {
		return Pair.of(AllItems.TRACK_STATION.get().getDefaultInstance(), Component.literal(input.getLabelText()));
	}

	@Override
	public ItemStack getSecondLineIcon() {
		return AllItems.TRACK_STATION.get().getDefaultInstance();
	}

	@Override
	public List<Component> getSecondLineTooltip(int slot) {
		return ImmutableList.of(
			CreateLang.translateDirect("schedule.instruction.filter_edit_box"),
			CreateLang.translateDirect("schedule.instruction.filter_edit_box_1").withStyle(ChatFormatting.GRAY),
			CreateLang.translateDirect("schedule.instruction.filter_edit_box_2").withStyle(ChatFormatting.DARK_GRAY),
			CreateLang.translateDirect("schedule.instruction.filter_edit_box_3").withStyle(ChatFormatting.DARK_GRAY)
		);
	}

	@Override
	protected void modifyEditBox(FilterEditBox box) {
		box.setFilter(s -> StringUtils.countMatches(s, '*') <= 3);
	}
}