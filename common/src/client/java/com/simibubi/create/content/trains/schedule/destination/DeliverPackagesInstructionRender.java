package com.simibubi.create.content.trains.schedule.destination;

import java.util.List;

import com.google.common.collect.ImmutableList;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.trains.schedule.IScheduleInput;
import com.simibubi.create.content.trains.schedule.destination.DeliverPackagesInstruction;
import com.simibubi.create.foundation.utility.CreateLang;

import net.createmod.catnip.data.Pair;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class DeliverPackagesInstructionRender implements IScheduleInput<DeliverPackagesInstruction> {
	@Override
	public Pair<ItemStack, Component> getSummary(DeliverPackagesInstruction input) {
		return Pair.of(getSecondLineIcon(), CreateLang.translateDirect("schedule.instruction.package_delivery"));
	}

	@Override
	public ItemStack getSecondLineIcon() {
		return AllItems.POSTBOX.white().getDefaultInstance();
	}

	@Override
	public List<Component> getTitleAs(DeliverPackagesInstruction input, String type) {
		return ImmutableList.of(
			CreateLang.translate("schedule.instruction.package_delivery.summary").style(ChatFormatting.GOLD)
				.component(),
			CreateLang.translateDirect("schedule.instruction.package_delivery.summary_1")
				.withStyle(ChatFormatting.GRAY),
			CreateLang.translateDirect("schedule.instruction.package_delivery.summary_2").withStyle(ChatFormatting.GRAY)
		);
	}
}
