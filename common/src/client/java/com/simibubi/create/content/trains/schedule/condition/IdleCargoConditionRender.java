package com.simibubi.create.content.trains.schedule.condition;

import com.simibubi.create.content.trains.schedule.condition.IdleCargoCondition;
import com.simibubi.create.foundation.utility.CreateLang;

import net.createmod.catnip.data.Pair;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class IdleCargoConditionRender extends TimedWaitConditionRender<IdleCargoCondition> {
	@Override
	public Pair<ItemStack, Component> getSummary(IdleCargoCondition input) {
		return Pair.of(
			ItemStack.EMPTY,
			CreateLang.translateDirect("schedule.condition.idle_short", formatTime(input, true))
		);
	}
}
