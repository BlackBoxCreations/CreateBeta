package com.simibubi.create.compat.rei.category;

import java.util.List;

import com.simibubi.create.AllItems;
import com.simibubi.create.compat.rei.CreateCategory;
import com.simibubi.create.compat.rei.ReiClientPlugin;
import com.simibubi.create.compat.rei.display.MysteriousItemConversionDisplay;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.utility.CreateLang;

import me.shedaniel.math.Point;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.gui.Renderer;
import me.shedaniel.rei.api.client.gui.widgets.Widget;
import me.shedaniel.rei.api.client.gui.widgets.Widgets;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.util.EntryStacks;
import net.minecraft.network.chat.Component;

public class MysteriousItemConversionCategory extends CreateCategory<MysteriousItemConversionDisplay> {
	@Override
	public void addWidgets(List<Widget> widgets, MysteriousItemConversionDisplay display, Rectangle bounds) {
		Point input = new Point(bounds.x + 32, bounds.y + 22);
		Point output = new Point(bounds.x + 137, bounds.y + 22);
		widgets.add(Widgets.createDrawableWidget((graphics, mouseX, mouseY, delta) -> {
			drawSlotBackground(graphics, input, output);
			AllGuiTextures.JEI_LONG_ARROW.render(graphics, bounds.x + 57, bounds.y + 25);
			AllGuiTextures.JEI_QUESTION_MARK.render(graphics, bounds.x + 82, bounds.y + 10);
		}));
		widgets.add(createInputSlot(input).entries(display.input()));
		widgets.add(createOutputSlot(output).entries(display.output()));
	}

	@Override
	public CategoryIdentifier<? extends MysteriousItemConversionDisplay> getCategoryIdentifier() {
		return ReiClientPlugin.MYSTERY_CONVERSION;
	}

	@Override
	public Component getTitle() {
		return CreateLang.translateDirect("recipe.mystery_conversion");
	}

	@Override
	public Renderer getIcon() {
		return EntryStacks.of(AllItems.PECULIAR_BELL.get());
	}

	@Override
	public int getDisplayHeight() {
		return 60;
	}
}
