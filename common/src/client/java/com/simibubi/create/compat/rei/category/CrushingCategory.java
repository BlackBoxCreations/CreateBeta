package com.simibubi.create.compat.rei.category;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix3x2f;

import com.simibubi.create.AllItems;
import com.simibubi.create.compat.rei.CreateCategory;
import com.simibubi.create.compat.rei.ReiCommonPlugin;
import com.simibubi.create.compat.rei.display.CrushingDisplay;
import com.simibubi.create.compat.rei.renderer.TwoIconRenderer;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.gui.render.CrushWheelRenderState;
import com.simibubi.create.foundation.utility.CreateLang;

import me.shedaniel.math.Point;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.gui.Renderer;
import me.shedaniel.rei.api.client.gui.widgets.Widget;
import me.shedaniel.rei.api.client.gui.widgets.Widgets;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import net.minecraft.network.chat.Component;

public class CrushingCategory extends CreateCategory<CrushingDisplay> {
	@Override
	public CategoryIdentifier<? extends CrushingDisplay> getCategoryIdentifier() {
		return ReiCommonPlugin.CRUSHING;
	}

	@Override
	public Component getTitle() {
		return CreateLang.translateDirect("recipe.crushing");
	}

	@Override
	public Renderer getIcon() {
		return new TwoIconRenderer(AllItems.CRUSHING_WHEEL.get(), AllItems.CRUSHED_GOLD.get());
	}

	@Override
	public void addWidgets(List<Widget> widgets, CrushingDisplay display, Rectangle bounds) {
		Point input = new Point(bounds.x + 56, bounds.y + 8);
		List<Point> outputs = new ArrayList<>();
		List<EntryIngredient> outputIngredients = new ArrayList<>();
		List<Point> chances = new ArrayList<>();
		List<EntryIngredient> chanceIngredients = new ArrayList<>();
		List<ProcessingOutput> results = display.outputs();
		for (int i = 0, size = results.size(), start = bounds.x + (184 - 19 * size) / 2 + 3, y = bounds.y + 83; i < size; i++) {
			ProcessingOutput output = results.get(i);
			addOutputData(output, start + i * 19, y, outputs, outputIngredients, chances, chanceIngredients);
		}
		widgets.add(Widgets.createDrawableWidget((graphics, mouseX, mouseY, delta) -> {
			drawSlotBackground(graphics, outputs, input);
			drawChanceSlotBackground(graphics, chances);
			AllGuiTextures.JEI_DOWN_ARROW.render(graphics, bounds.x + 77, bounds.y + 12);
			graphics.guiRenderState.addPicturesInPictureState(new CrushWheelRenderState(
				new Matrix3x2f(graphics.pose()),
				bounds.x + 47,
				bounds.y + 29
			));
		}));
		widgets.add(createInputSlot(input).entries(display.input()));
		for (int i = 0, size = outputs.size(); i < size; i++) {
			widgets.add(createOutputSlot(outputs.get(i)).entries(outputIngredients.get(i)));
		}
		for (int i = 0, size = chances.size(); i < size; i++) {
			widgets.add(createOutputSlot(chances.get(i)).entries(chanceIngredients.get(i)));
		}
	}

	@Override
	public int getDisplayHeight() {
		return 110;
	}
}
