package com.simibubi.create.content.trains.schedule.condition;

import java.util.List;

import com.google.common.collect.ImmutableList;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.trains.schedule.IScheduleInput;
import com.simibubi.create.content.trains.schedule.condition.PlayerPassengerCondition;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;
import com.simibubi.create.foundation.utility.CreateLang;

import net.createmod.catnip.data.Pair;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class PlayerPassengerConditionRender implements IScheduleInput<PlayerPassengerCondition> {
	@Override
	public Pair<ItemStack, Component> getSummary(PlayerPassengerCondition input) {
		int target = input.getTarget();
		return Pair.of(
			AllItems.SEAT.yellow().getDefaultInstance(),
			CreateLang.translateDirect(
				"schedule.condition.player_count." + (target == 1 ? "summary" :
					"summary_plural"), target
			)
		);
	}

	@Override
	public List<Component> getTitleAs(PlayerPassengerCondition input, String type) {
		int target = input.getTarget();
		return ImmutableList.of(CreateLang.translateDirect(
			"schedule.condition.player_count.seated",
			CreateLang.translateDirect(
				"schedule.condition.player_count." + (target == 1 ? "summary" : "summary_plural"),
				Component.literal("" + target).withStyle(ChatFormatting.DARK_AQUA)
			)
		));
	}

	@Override
	public void initConfigurationWidgets(PlayerPassengerCondition input, ModularGuiLineBuilder builder) {
		builder.addScrollInput(
			0, 31, (i, l) -> {
				i.titled(CreateLang.translateDirect("schedule.condition.player_count.players")).withShiftStep(5)
					.withRange(0, 21);
			}, "Count"
		);

		builder.addSelectionScrollInput(
			36, 85, (i, l) -> {
				i.forOptions(CreateLang.translatedOptions("schedule.condition.player_count", "exactly", "or_above"))
					.titled(CreateLang.translateDirect("schedule.condition.player_count.condition"));
			}, "Exact"
		);
	}
}
