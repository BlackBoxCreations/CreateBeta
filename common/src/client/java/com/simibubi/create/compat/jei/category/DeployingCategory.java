package com.simibubi.create.compat.jei.category;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix3x2f;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.AllTags.AllItemTags;
import com.simibubi.create.compat.jei.CreateCategory;
import com.simibubi.create.compat.jei.JeiClientPlugin;
import com.simibubi.create.compat.jei.renderer.IconRenderer;
import com.simibubi.create.content.equipment.sandPaper.SandPaperPolishingRecipe;
import com.simibubi.create.content.kinetics.deployer.DeployerApplicationRecipe;
import com.simibubi.create.content.kinetics.deployer.ItemApplicationRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.gui.render.DeployerRenderState;
import com.simibubi.create.foundation.utility.CreateLang;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;

public class DeployingCategory extends CreateCategory<RecipeHolder<? extends ItemApplicationRecipe>> {
	public static List<RecipeHolder<? extends ItemApplicationRecipe>> getRecipes(RecipeMap preparedRecipes) {
		List<RecipeHolder<? extends ItemApplicationRecipe>> recipes = new ArrayList<>();
		recipes.addAll(preparedRecipes.byType(AllRecipeTypes.DEPLOYING));
		recipes.addAll(preparedRecipes.byType(AllRecipeTypes.ITEM_APPLICATION));
		List<Holder<Item>> sandpaperList = new ArrayList<>();
		for (Holder<Item> entry : BuiltInRegistries.ITEM.getTagOrEmpty(AllItemTags.SANDPAPER.tag)) {
			sandpaperList.add(entry);
		}
		Ingredient ingredient = Ingredient.of(HolderSet.direct(sandpaperList));
		for (RecipeHolder<SandPaperPolishingRecipe> entry : preparedRecipes.byType(AllRecipeTypes.SANDPAPER_POLISHING)) {
			SandPaperPolishingRecipe recipe = entry.value();
			ItemStackTemplate result = recipe.result();
			recipes.add(new RecipeHolder<>(
				ResourceKey.create(Registries.RECIPE, entry.id().identifier().withSuffix("_using_deployer")),
				new DeployerApplicationRecipe(
					List.of(new ProcessingOutput(
						result.item(),
						result.count(),
						result.components(),
						1
					)),
					true,
					recipe.ingredient(),
					ingredient
				)
			));
		}
		return recipes;
	}

	@Override
	public IRecipeType<RecipeHolder<? extends ItemApplicationRecipe>> getRecipeType() {
		return JeiClientPlugin.DEPLOYING;
	}

	@Override
	public Component getTitle() {
		return CreateLang.translateDirect("recipe.deploying");
	}

	@Override
	public IDrawable getIcon() {
		return new IconRenderer(AllItems.DEPLOYER.get());
	}

	@Override
	public int getHeight() {
		return 70;
	}

	@Override
	public void setRecipe(
		IRecipeLayoutBuilder builder,
		RecipeHolder<? extends ItemApplicationRecipe> entry,
		IFocusGroup focuses
	) {
		ItemApplicationRecipe recipe = entry.value();
		IRecipeSlotBuilder slot = builder.addInputSlot(51, 5).setBackground(SLOT, -1, -1).add(recipe.ingredient());
		if (recipe.keepHeldItem()) {
			slot.addRichTooltipCallback(KEEP_HELD);
		}
		builder.addInputSlot(27, 51).setBackground(SLOT, -1, -1).add(recipe.target());
		List<ProcessingOutput> results = recipe.results();
		int size = results.size();
		if (size == 1) {
			addChanceSlot(builder, 132, 51, results.getFirst());
		} else {
			for (int i = 0; i < size; i++) {
				addChanceSlot(builder, i % 2 == 0 ? 132 : 151, 51 + i / 2 * -19, results.get(i));
			}
		}
	}

	@Override
	public void draw(
		RecipeHolder<? extends ItemApplicationRecipe> entry,
		IRecipeSlotsView recipeSlotsView,
		GuiGraphicsExtractor graphics,
		double mouseX,
		double mouseY
	) {
		AllGuiTextures.JEI_SHADOW.render(graphics, 62, 57);
		AllGuiTextures.JEI_DOWN_ARROW.render(graphics, 126, entry.value().results().size() <= 2 ? 29 : 10);
		graphics.guiRenderState.addPicturesInPictureState(new DeployerRenderState(
			new Matrix3x2f(graphics.pose()),
			75,
			-10
		));
	}
}
