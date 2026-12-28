package com.simibubi.create.compat.rrv.view;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix3x2f;

import com.simibubi.create.compat.rrv.CreateView;
import com.simibubi.create.compat.rrv.category.PressingCategory;
import com.simibubi.create.content.kinetics.press.PressingRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.gui.render.PressRenderState;

import cc.cassian.rrv.api.client.RecipeScreenContext;
import cc.cassian.rrv.api.recipe.ReliableClientRecipeType;
import cc.cassian.rrv.api.recipe.SlotPlacementDefinition;
import cc.cassian.rrv.common.recipe.inventory.SlotContent;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import it.unimi.dsi.fastutil.floats.FloatList;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public class PressingView extends CreateView {
	private final Identifier id;
	private final List<SlotContent> results;
	private final FloatList chances;
	private final SlotContent ingredient;

	public PressingView(Identifier id, PressingRecipe recipe) {
		this.id = id;
		List<ProcessingOutput> results = recipe.results();
		int size = results.size();
		this.results = new ArrayList<>(size);
		chances = new FloatArrayList(size);
		for (int i = 0; i < size; i++) {
			ProcessingOutput result = results.get(i);
			this.results.add(SlotContent.of(result.create()));
			chances.add(result.chance());
		}
		ingredient = SlotContent.of(recipe.ingredient());
	}

	@Override
	public Identifier getId() {
		return id;
	}

	@Override
	public ReliableClientRecipeType getType() {
		return PressingCategory.INSTANCE;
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
		builder.addItemSlot(27, 55).bindSlot(ingredient).addSlotBackground(SLOT);
		for (int i = 0, size = results.size(); i < size; i++) {
			bindChanceSlot(builder.addItemSlot(131 + 19 * i, 55).bindSlot(results.get(i)), chances.getFloat(i));
		}
	}

	@Override
	public void renderRecipe(RecipeScreenContext context) {
		GuiGraphicsExtractor graphics = context.guiGraphics();
		AllGuiTextures.JEI_SHADOW.render(graphics, 61, 45);
		AllGuiTextures.JEI_LONG_ARROW.render(graphics, 52, 58);
		graphics.guiRenderState.addPicturesInPictureState(new PressRenderState(
			new Matrix3x2f(graphics.pose()),
			73,
			-12
		));
	}
}
