package com.simibubi.create.compat.jei.category;

import java.util.List;

import org.joml.Matrix3x2f;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.compat.jei.CreateCategory;
import com.simibubi.create.compat.jei.JeiClientPlugin;
import com.simibubi.create.compat.jei.renderer.TwoIconRenderer;
import com.simibubi.create.content.kinetics.millstone.MillingRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.gui.render.MillstoneRenderState;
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

public class MillingCategory extends CreateCategory<RecipeHolder<MillingRecipe>> {
	public static List<RecipeHolder<MillingRecipe>> getRecipes(RecipeMap preparedRecipes) {
		return preparedRecipes.byType(AllRecipeTypes.MILLING).stream().toList();
	}

	@Override
	public IRecipeType<RecipeHolder<MillingRecipe>> getRecipeType() {
		return JeiClientPlugin.MILLING;
	}

	@Override
	public Component getTitle() {
		return CreateLang.translateDirect("recipe.milling");
	}

	@Override
	public IDrawable getIcon() {
		return new TwoIconRenderer(AllItems.MILLSTONE.get(), AllItems.WHEAT_FLOUR.get());
	}

	@Override
	public int getHeight() {
		return 53;
	}

	@Override
	public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<MillingRecipe> entry, IFocusGroup focuses) {
		MillingRecipe recipe = entry.value();
		builder.addInputSlot(15, 9).setBackground(SLOT, -1, -1).add(recipe.ingredient());
		List<ProcessingOutput> results = recipe.results();
		int size = results.size();
		if (size == 1) {
			addChanceSlot(builder, 139, 27, results.getFirst());
		} else {
			for (int i = 0; i < size; i++) {
				addChanceSlot(builder, i % 2 == 0 ? 133 : 152, 27 + i / 2 * -19, results.get(i));
			}
		}
	}

	@Override
	public void draw(
		RecipeHolder<MillingRecipe> entry,
		IRecipeSlotsView recipeSlotsView,
		GuiGraphicsExtractor graphics,
		double mouseX,
		double mouseY
	) {
		AllGuiTextures.JEI_ARROW.render(graphics, 85, 32);
		AllGuiTextures.JEI_DOWN_ARROW.render(graphics, 43, 4);
		AllGuiTextures.JEI_SHADOW.render(graphics, 32, 40);
		graphics.guiRenderState.addPicturesInPictureState(new MillstoneRenderState(
			new Matrix3x2f(graphics.pose()),
			42,
			19
		));
	}
}
