package com.simibubi.create.content.trains.schedule.condition;

import java.util.List;

import com.google.common.collect.ImmutableList;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.redstone.link.RedstoneLinkNetworkHandler.Frequency;
import com.simibubi.create.content.trains.schedule.IScheduleInput;
import com.simibubi.create.content.trains.schedule.condition.RedstoneLinkCondition;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;
import com.simibubi.create.foundation.utility.CreateLang;

import net.createmod.catnip.data.Pair;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class RedstoneLinkConditionRender implements IScheduleInput<RedstoneLinkCondition> {
	@Override
	public int slotsTargeted() {
		return 2;
	}

	@Override
	public Pair<ItemStack, Component> getSummary(RedstoneLinkCondition input) {
		return Pair.of(
			AllItems.REDSTONE_LINK.get().getDefaultInstance(),
			input.lowActivation() ? CreateLang.translateDirect("schedule.condition.redstone_link_off") :
				CreateLang.translateDirect("schedule.condition.redstone_link_on")
		);
	}

	@Override
	public List<Component> getSecondLineTooltip(int slot) {
		return ImmutableList.of(CreateLang.translateDirect(
			slot == 0 ? "logistics.firstFrequency" : "logistics.secondFrequency").withStyle(ChatFormatting.RED));
	}

	@Override
	public List<Component> getTitleAs(RedstoneLinkCondition input, String type) {
		return ImmutableList.of(
			CreateLang.translateDirect("schedule.condition.redstone_link.frequency_" + (input.lowActivation() ?
				"unpowered" : "powered")),
			Component.literal(" #1 ").withStyle(ChatFormatting.GRAY)
				.append(input.freq.getFirst().getStack().getHoverName().copy().withStyle(ChatFormatting.DARK_AQUA)),
			Component.literal(" #2 ").withStyle(ChatFormatting.GRAY)
				.append(input.freq.getSecond().getStack().getHoverName().copy().withStyle(ChatFormatting.DARK_AQUA))
		);
	}

	@Override
	public void setItem(RedstoneLinkCondition input, int slot, ItemStack stack) {
		input.freq.set(slot == 0, Frequency.of(stack));
	}

	@Override
	public ItemStack getItem(RedstoneLinkCondition input, int slot) {
		return input.freq.get(slot == 0).getStack();
	}

	@Override
	public void initConfigurationWidgets(RedstoneLinkCondition input, ModularGuiLineBuilder builder) {
		builder.addSelectionScrollInput(
			20,
			101,
			(i, l) -> i.forOptions(CreateLang.translatedOptions(
				"schedule.condition.redstone_link",
				"powered",
				"unpowered"
			)).titled(CreateLang.translateDirect("schedule.condition.redstone_link.frequency_state")),
			"Inverted"
		);
	}
}
