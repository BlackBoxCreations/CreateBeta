package com.simibubi.create.compat.jei.category;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.joml.Matrix3x2f;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.compat.jei.CreateCategory;
import com.simibubi.create.compat.jei.JeiClientPlugin;
import com.simibubi.create.compat.jei.renderer.IconRenderer;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.gui.render.CrafterRenderState;
import com.simibubi.create.foundation.utility.CreateLang;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;

/**
 * Regular crafting recipes done by Mechanical Crafters: every shaped recipe, plus shapeless
 * recipes with a single ingredient.
 */
public class AutoShapedCategory extends CreateCategory<RecipeHolder<CraftingRecipe>> {
	public static List<RecipeHolder<CraftingRecipe>> getRecipes(RecipeMap preparedRecipes) {
		List<RecipeHolder<CraftingRecipe>> recipes = new ArrayList<>();
		for (RecipeHolder<CraftingRecipe> entry : preparedRecipes.byType(RecipeType.CRAFTING)) {
			CraftingRecipe recipe = entry.value();
			boolean shaped = recipe instanceof ShapedRecipe;
			boolean singleShapeless = recipe instanceof ShapelessRecipe shapeless && shapeless.ingredients.size() == 1;
			if ((shaped || singleShapeless) && !AllRecipeTypes.shouldIgnoreInAutomation(entry)) {
				recipes.add(entry);
			}
		}
		return recipes;
	}

	@Override
	public IRecipeType<RecipeHolder<CraftingRecipe>> getRecipeType() {
		return JeiClientPlugin.AUTOMATIC_SHAPED;
	}

	@Override
	public Component getTitle() {
		return CreateLang.translateDirect("recipe.automatic_shaped");
	}

	@Override
	public IDrawable getIcon() {
		return new IconRenderer(AllItems.MECHANICAL_CRAFTER.get());
	}

	@Override
	public int getHeight() {
		return 107;
	}

	@Override
	public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<CraftingRecipe> entry, IFocusGroup focuses) {
		int width = 1;
		int height = 1;
		List<Optional<Ingredient>> layout;
		ItemStackTemplate result;
		if (entry.value() instanceof ShapedRecipe shaped) {
			width = shaped.getWidth();
			height = shaped.getHeight();
			layout = shaped.getIngredients();
			result = shaped.result;
		} else {
			ShapelessRecipe shapeless = (ShapelessRecipe) entry.value();
			layout = List.of(Optional.of(shapeless.ingredients.getFirst()));
			result = shapeless.result;
		}
		int left = 7 + 19 * (5 - width) / 2;
		int top = 7 + 19 * (5 - height) / 2;
		for (int h = 0; h < height; h++) {
			for (int w = 0; w < width; w++) {
				Optional<Ingredient> ingredient = layout.get(h * width + w);
				if (ingredient.isEmpty()) {
					continue;
				}
				builder.addInputSlot(left + 19 * w, top + 19 * h).setBackground(SLOT, -1, -1).add(ingredient.get());
			}
		}
		builder.addOutputSlot(133, 80).setBackground(SLOT, -1, -1).add(result);
	}

	@Override
	public void draw(
		RecipeHolder<CraftingRecipe> entry,
		IRecipeSlotsView recipeSlotsView,
		GuiGraphicsExtractor graphics,
		double mouseX,
		double mouseY
	) {
		AllGuiTextures.JEI_DOWN_ARROW.render(graphics, 128, 59);
		AllGuiTextures.JEI_SHADOW.render(graphics, 113, 38);
		graphics.guiRenderState.addPicturesInPictureState(new CrafterRenderState(
			new Matrix3x2f(graphics.pose()),
			124,
			18
		));
		int size = recipeSlotsView.getSlotViews(RecipeIngredientRole.INPUT).size();
		graphics.text(Minecraft.getInstance().font, String.valueOf(size), 142, 39, 0xFFFFFFFF, true);
	}
}
