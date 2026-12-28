package com.simibubi.create.compat.rei.category;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix3x2f;

import com.simibubi.create.AllItems;
import com.simibubi.create.compat.rei.CreateCategory;
import com.simibubi.create.compat.rei.ReiCommonPlugin;
import com.simibubi.create.compat.rei.display.MillingDisplay;
import com.simibubi.create.compat.rei.renderer.TwoIconRenderer;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.gui.render.MillstoneRenderState;
import com.simibubi.create.foundation.utility.CreateLang;

import me.shedaniel.math.Point;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.gui.Renderer;
import me.shedaniel.rei.api.client.gui.widgets.Widget;
import me.shedaniel.rei.api.client.gui.widgets.Widgets;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import net.minecraft.network.chat.Component;

public class MillingCategory extends CreateCategory<MillingDisplay> {
	@Override
	public CategoryIdentifier<? extends MillingDisplay> getCategoryIdentifier() {
		return ReiCommonPlugin.MILLING;
	}

	@Override
	public Component getTitle() {
		return CreateLang.translateDirect("recipe.milling");
	}

	@Override
	public Renderer getIcon() {
		return new TwoIconRenderer(AllItems.MILLSTONE.get(), AllItems.WHEAT_FLOUR.get());
	}

	@Override
	public void addWidgets(List<Widget> widgets, MillingDisplay display, Rectangle bounds) {
		Point input = new Point(bounds.x + 20, bounds.y + 14);
		List<Point> outputs = new ArrayList<>();
		List<EntryIngredient> outputIngredients = new ArrayList<>();
		List<Point> chances = new ArrayList<>();
		List<EntryIngredient> chanceIngredients = new ArrayList<>();
		List<ProcessingOutput> results = display.outputs();
		int outputSize = results.size();
		if (outputSize == 1) {
			addOutputData(
				results.getFirst(),
				bounds.x + 144,
				bounds.y + 32,
				outputs,
				outputIngredients,
				chances,
				chanceIngredients
			);
		} else {
			for (int i = 0; i < outputSize; i++) {
				int xOffset = i % 2 == 0 ? 0 : 19;
				int yOffset = i / 2 * -19;
				addOutputData(
					results.get(i),
					bounds.x + 138 + xOffset,
					bounds.y + 32 + yOffset,
					outputs,
					outputIngredients,
					chances,
					chanceIngredients
				);
			}
		}
		widgets.add(Widgets.createDrawableWidget((graphics, mouseX, mouseY, delta) -> {
			drawSlotBackground(graphics, outputs, input);
			drawChanceSlotBackground(graphics, chances);
			AllGuiTextures.JEI_ARROW.render(graphics, bounds.x + 90, bounds.y + 37);
			AllGuiTextures.JEI_DOWN_ARROW.render(graphics, bounds.x + 48, bounds.y + 9);
			AllGuiTextures.JEI_SHADOW.render(graphics, bounds.x + 37, bounds.y + 45);
			graphics.guiRenderState.addPicturesInPictureState(new MillstoneRenderState(
				new Matrix3x2f(graphics.pose()),
				bounds.x + 47,
				bounds.y + 24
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
		return 63;
	}
}
