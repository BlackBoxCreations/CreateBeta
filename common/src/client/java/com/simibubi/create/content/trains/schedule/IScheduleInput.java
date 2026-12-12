package com.simibubi.create.content.trains.schedule;

import java.util.List;

import org.jspecify.annotations.Nullable;

import com.google.common.collect.ImmutableList;
import com.simibubi.create.content.trains.schedule.ScheduleDataEntry;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;

import net.createmod.catnip.data.Pair;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public interface IScheduleInput<T extends ScheduleDataEntry> {
	Pair<ItemStack, Component> getSummary(T input);

	default int slotsTargeted() {
		return 0;
	}

	default List<Component> getTitleAs(T input, String type) {
		Identifier id = input.getId();
		return ImmutableList.of(Component.translatable(id.getNamespace() + ".schedule." + type + "." + id.getPath()));
	}

	default ItemStack getSecondLineIcon() {
		return ItemStack.EMPTY;
	}

	default void setItem(T input, int slot, ItemStack stack) {
	}

	default ItemStack getItem(T input, int slot) {
		return ItemStack.EMPTY;
	}

	@Nullable
	default List<Component> getSecondLineTooltip(int slot) {
		return null;
	}

	default void initConfigurationWidgets(T input, ModularGuiLineBuilder builder) {
	}

	default boolean renderSpecialIcon(T input, GuiGraphicsExtractor graphics, int x, int y) {
		return false;
	}
}
