package com.simibubi.create.compat.rrv.view;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix3x2f;

import com.simibubi.create.compat.rrv.CreateView;
import com.simibubi.create.compat.rrv.category.CrushingCategory;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.gui.render.CrushWheelRenderState;
import com.simibubi.create.foundation.recipe.CreateSingleStackRollableRecipe;

import cc.cassian.rrv.api.client.RecipeScreenContext;
import cc.cassian.rrv.api.recipe.ReliableClientRecipeType;
import cc.cassian.rrv.api.recipe.SlotPlacementDefinition;
import cc.cassian.rrv.common.recipe.inventory.SlotContent;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import it.unimi.dsi.fastutil.floats.FloatList;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public class CrushingView extends CreateView {
	private final Identifier id;
	private final List<SlotContent> results;
	private final SlotContent ingredient;
	private final FloatList chances;

	public CrushingView(Identifier id, CreateSingleStackRollableRecipe recipe) {
		this.id = id;
		List<ProcessingOutput> results = recipe.results();
		int size = results.size();
		this.results = new ArrayList<>(size);
		chances = new FloatArrayList(size);
		for (int i = 0; i < size; i++) {
			ProcessingOutput output = results.get(i);
			this.results.add(SlotContent.of(output.create()));
			chances.add(output.chance());
		}
		ingredient = SlotContent.of(recipe.ingredient());
	}

	@Override
	public Identifier getId() {
		return id;
	}

	@Override
	public ReliableClientRecipeType getType() {
		return CrushingCategory.INSTANCE;
	}

	@Override
	public List<SlotContent> getIngredients() {
		return List.of(ingredient);
	}

	@Override
	public List<SlotContent> getResults() {
		return results;
	}

	@Override
	public void addSlots(SlotPlacementDefinition builder) {
		builder.addItemSlot(51, 1).bindSlot(ingredient).addSlotBackground(SLOT);
		for (int i = 0, size = results.size(), start = (179 - 19 * size) / 2 + 3; i < size; i++) {
			bindChanceSlot(
				builder.addItemSlot(start + i * 19, 81).bindSlot(results.get(i)),
				chances.getFloat(i)
			);
		}
	}

	@Override
	public void renderRecipe(RecipeScreenContext context) {
		GuiGraphicsExtractor graphics = context.guiGraphics();
		AllGuiTextures.JEI_DOWN_ARROW.render(graphics, 72, 5);
		graphics.guiRenderState.addPicturesInPictureState(new CrushWheelRenderState(
			new Matrix3x2f(graphics.pose()),
			42,
			22
		));
	}
}
