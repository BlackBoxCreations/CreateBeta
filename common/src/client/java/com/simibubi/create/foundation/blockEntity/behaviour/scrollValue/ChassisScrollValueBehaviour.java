package com.simibubi.create.foundation.blockEntity.behaviour.scrollValue;

import com.google.common.collect.ImmutableList;
import com.simibubi.create.AllKeys;
import com.simibubi.create.content.contraptions.chassis.ChassisBlockEntity;
import com.simibubi.create.content.contraptions.chassis.ChassisRangeDisplay;
import com.simibubi.create.content.contraptions.chassis.RadialChassisBlock;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettings;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsBoard;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsFormatter;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ServerBulkScrollValueBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;

public class ChassisScrollValueBehaviour extends ScrollValueBehaviour<ChassisBlockEntity, ServerBulkScrollValueBehaviour> {

	public ChassisScrollValueBehaviour(ChassisBlockEntity be) {
		super(
			CreateLang.translateDirect(
				be.getBlockState().getBlock() instanceof RadialChassisBlock ? "contraptions.chassis.radius" :
					"contraptions.chassis.range"), be, new CenteredSideValueBoxTransform()
		);
		formatter = s -> String.valueOf(blockEntity.currentlySelectedRange);
		needsWrench = true;
	}

	@Override
	public ValueSettingsBoard createBoard(Player player, BlockHitResult hitResult) {
		ImmutableList<Component> rows = ImmutableList.of(CreateLang.translateDirect("contraptions.chassis.distance"));
		ValueSettingsFormatter formatter = new ValueSettingsFormatter(vs -> ValueSettingsFormatter.toLocaleNumber(new ValueSettings(vs.row(),
			vs.value() + 1
		)));
		return new ValueSettingsBoard(label, behaviour.getMax() - 1, 1, rows, formatter);
	}

	@Override
	public void newSettingHovered(ValueSettings valueSetting) {
		Minecraft mc = Minecraft.getInstance();
		if (AllKeys.ctrlDown()) {
			for (SmartBlockEntity be : behaviour.getBulk()) {
				if (be instanceof ChassisBlockEntity cbe) {
					cbe.currentlySelectedRange = valueSetting.value() + 1;
				}
			}
		} else {
			blockEntity.currentlySelectedRange = valueSetting.value() + 1;
		}
		ChassisRangeDisplay.display(blockEntity, AllKeys.ctrlDown());
	}
}
