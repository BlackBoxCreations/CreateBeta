package com.simibubi.create.foundation.blockEntity.behaviour.scrollValue;


import com.google.common.collect.ImmutableList;
import com.simibubi.create.content.kinetics.crank.ValveHandleBlockEntity;
import com.simibubi.create.content.kinetics.crank.ValveHandleValueBox;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettings;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsBoard;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsFormatter;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ServerScrollValueBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;

public class ValveHandleScrollValueBehaviour extends ScrollValueBehaviour<ValveHandleBlockEntity, ServerScrollValueBehaviour> {

	public ValveHandleScrollValueBehaviour(ValveHandleBlockEntity be) {
		super(CreateLang.translateDirect("kinetics.valve_handle.rotated_angle"), be, new ValveHandleValueBox());
		withFormatter(v -> Math.abs(v) + CreateLang.translateDirect("generic.unit.degrees").getString());
		onlyActiveWhen(be::showValue);
	}

	@Override
	public ValueSettingsBoard createBoard(Player player, BlockHitResult hitResult) {
		ImmutableList<Component> rows = ImmutableList.of(
			Component.literal("⟳").withStyle(ChatFormatting.BOLD),
			Component.literal("⟲").withStyle(ChatFormatting.BOLD)
		);
		return new ValueSettingsBoard(label, 180, 45, rows, new ValueSettingsFormatter(this::formatValue));
	}

	public MutableComponent formatValue(ValueSettings settings) {
		return CreateLang.number(Math.max(1, Math.abs(settings.value())))
			.add(CreateLang.translateDirect("generic.unit.degrees")).component();
	}
}