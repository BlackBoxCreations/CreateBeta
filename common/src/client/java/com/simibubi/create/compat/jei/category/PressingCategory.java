package com.simibubi.create.compat.jei.category;

import java.util.List;

import org.joml.Matrix3x2f;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.compat.jei.CreateCategory;
import com.simibubi.create.compat.jei.JeiClientPlugin;
import com.simibubi.create.compat.jei.renderer.TwoIconRenderer;
import com.simibubi.create.content.kinetics.press.PressingRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.gui.render.PressRenderState;
import com.simibubi.create.foundation.utility.CreateLang;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;

public class PressingCategory extends CreateCategory<RecipeHolder<PressingRecipe>> {
	public static List<RecipeHolder<PressingRecipe>> getRecipes(RecipeMap preparedRecipes) {
		return preparedRecipes.byType(AllRecipeTypes.PRESSING).stream().toList();
	}

	@Override
	public IRecipeType<RecipeHolder<PressingRecipe>> getRecipeType() {
		return JeiClientPlugin.PRESSING;
	}

	@Override
	public Component getTitle() {
		return CreateLang.translateDirect("recipe.pressing");
	}

	@Override
	public IDrawable getIcon() {
		return new TwoIconRenderer(AllItems.MECHANICAL_PRESS.get(), AllItems.IRON_SHEET.get());
	}

	@Override
	public int getHeight() {
		return 70;
	}

	@Override
	public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<PressingRecipe> entry, IFocusGroup focuses) {
		PressingRecipe recipe = entry.value();
		builder.addInputSlot(27, 51).setBackground(SLOT, -1, -1).add(recipe.ingredient());
		List<ProcessingOutput> results = recipe.results();
		for (int i = 0, size = results.size(); i < size; i++) {
			addChanceSlot(builder, 131 + 19 * i, 51, results.get(i));
		}
	}

	@Override
	public void draw(
		RecipeHolder<PressingRecipe> entry,
		IRecipeSlotsView recipeSlotsView,
		GuiGraphicsExtractor graphics,
		double mouseX,
		double mouseY
	) {
		AllGuiTextures.JEI_SHADOW.render(graphics, 61, 41);
		AllGuiTextures.JEI_LONG_ARROW.render(graphics, 52, 54);
		graphics.guiRenderState.addPicturesInPictureState(new PressRenderState(
			new Matrix3x2f(graphics.pose()),
			73,
			-16
		));
	}
}
