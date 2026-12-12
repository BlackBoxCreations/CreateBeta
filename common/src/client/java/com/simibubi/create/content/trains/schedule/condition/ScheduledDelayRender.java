package com.simibubi.create.content.trains.schedule.condition;

import com.simibubi.create.content.trains.schedule.condition.ScheduledDelay;
import com.simibubi.create.foundation.utility.CreateLang;

import net.createmod.catnip.data.Pair;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class ScheduledDelayRender extends TimedWaitConditionRender<ScheduledDelay> {
	@Override
	public Pair<ItemStack, Component> getSummary(ScheduledDelay input) {
		return Pair.of(
			ItemStack.EMPTY,
			CreateLang.translateDirect("schedule.condition.delay_short", formatTime(input, true))
		);
	}
}
