package com.simibubi.create.compat.jei.category;

import java.util.List;

import org.joml.Matrix3x2f;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.compat.jei.CreateCategory;
import com.simibubi.create.compat.jei.JeiClientPlugin;
import com.simibubi.create.compat.jei.renderer.IconRenderer;
import com.simibubi.create.content.equipment.sandPaper.SandPaperPolishingRecipe;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.gui.render.SandPaperRenderState;
import com.simibubi.create.foundation.utility.CreateLang;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;

public class SandpaperPolishingCategory extends CreateCategory<RecipeHolder<SandPaperPolishingRecipe>> {
	public static List<RecipeHolder<SandPaperPolishingRecipe>> getRecipes(RecipeMap preparedRecipes) {
		return preparedRecipes.byType(AllRecipeTypes.SANDPAPER_POLISHING).stream().toList();
	}

	@Override
	public IRecipeType<RecipeHolder<SandPaperPolishingRecipe>> getRecipeType() {
		return JeiClientPlugin.SANDPAPER_POLISHING;
	}

	@Override
	public Component getTitle() {
		return CreateLang.translateDirect("recipe.sandpaper_polishing");
	}

	@Override
	public IDrawable getIcon() {
		return new IconRenderer(AllItems.SAND_PAPER.get());
	}

	@Override
	public int getHeight() {
		return 55;
	}

	@Override
	public void setRecipe(
		IRecipeLayoutBuilder builder,
		RecipeHolder<SandPaperPolishingRecipe> entry,
		IFocusGroup focuses
	) {
		SandPaperPolishingRecipe recipe = entry.value();
		builder.addInputSlot(27, 29).setBackground(SLOT, -1, -1).add(recipe.ingredient());
		builder.addOutputSlot(132, 29).setBackground(SLOT, -1, -1).add(recipe.result());
	}

	@Override
	public void draw(
		RecipeHolder<SandPaperPolishingRecipe> entry,
		IRecipeSlotsView recipeSlotsView,
		GuiGraphicsExtractor graphics,
		double mouseX,
		double mouseY
	) {
		AllGuiTextures.JEI_SHADOW.render(graphics, 61, 21);
		AllGuiTextures.JEI_LONG_ARROW.render(graphics, 52, 32);
		recipeSlotsView.getSlotViews(RecipeIngredientRole.INPUT).getFirst().getDisplayedItemStack().ifPresent(stack -> {
			graphics.guiRenderState.addPicturesInPictureState(new SandPaperRenderState(
				new Matrix3x2f(graphics.pose()),
				stack,
				74,
				-2
			));
		});
	}
}
