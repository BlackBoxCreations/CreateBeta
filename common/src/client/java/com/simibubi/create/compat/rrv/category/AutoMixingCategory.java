package com.simibubi.create.compat.rrv.category;

import java.util.List;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.compat.rrv.CreateCategory;
import com.simibubi.create.compat.rrv.view.AutoMixingView;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlockEntity;

import cc.cassian.rrv.api.recipe.ReliableClientRecipe;
import cc.cassian.rrv.client.recipe.ClientRecipeManager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapelessRecipe;

public class AutoMixingCategory extends CreateCategory {
	public static final AutoMixingCategory INSTANCE = new AutoMixingCategory();

	public static void register(ClientRecipeManager recipeManager, List<ReliableClientRecipe> output) {
		for (RecipeHolder<CraftingRecipe> entry : recipeManager.getRecipesForType(RecipeType.CRAFTING)) {
			CraftingRecipe recipe = entry.value();
			if (!(recipe instanceof ShapelessRecipe shapelessRecipe) || MechanicalPressBlockEntity.canCompress(
				shapelessRecipe) || AllRecipeTypes.shouldIgnoreInAutomation(entry) || shapelessRecipe.ingredients.size() == 1) {
				continue;
			}
			output.add(new AutoMixingView(entry.id().identifier(), shapelessRecipe));
		}
	}

	public AutoMixingCategory() {
		super("automatic_shapeless");
	}

	@Override
	public int getDisplayHeight() {
		return 70;
	}

	@Override
	public ItemStack getIcon() {
		return AllItems.MECHANICAL_MIXER.get().getDefaultInstance();
	}

	@Override
	public ItemStack getSubIcon() {
		return Items.CRAFTING_TABLE.getDefaultInstance();
	}

	@Override
	public List<ItemStack> getCraftReferences() {
		return List.of(AllItems.MECHANICAL_MIXER.get().getDefaultInstance(), AllItems.BASIN.get().getDefaultInstance());
	}
}
