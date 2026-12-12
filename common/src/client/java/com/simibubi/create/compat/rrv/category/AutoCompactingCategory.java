package com.simibubi.create.compat.rrv.category;

import java.util.List;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.compat.rrv.CreateCategory;
import com.simibubi.create.compat.rrv.view.AutoCompactingView;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlockEntity;

import cc.cassian.rrv.api.recipe.ReliableClientRecipe;
import cc.cassian.rrv.client.recipe.ClientRecipeManager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;

public class AutoCompactingCategory extends CreateCategory {
	public static final AutoCompactingCategory INSTANCE = new AutoCompactingCategory();

	public static void register(ClientRecipeManager recipeManager, List<ReliableClientRecipe> output) {
		for (RecipeHolder<CraftingRecipe> entry : recipeManager.getRecipesForType(RecipeType.CRAFTING)) {
			CraftingRecipe recipe = entry.value();
			if (!MechanicalPressBlockEntity.canCompress(recipe) || AllRecipeTypes.shouldIgnoreInAutomation(entry)) {
				continue;
			}
			if (recipe instanceof ShapelessRecipe shapelessRecipe) {
				output.add(new AutoCompactingView(entry.id().identifier(), shapelessRecipe));
			} else if (recipe instanceof ShapedRecipe shapedRecipe) {
				output.add(new AutoCompactingView(entry.id().identifier(), shapedRecipe));
			}
		}
	}

	public AutoCompactingCategory() {
		super("automatic_packing");
	}

	@Override
	public int getDisplayHeight() {
		return 70;
	}

	@Override
	public ItemStack getIcon() {
		return AllItems.MECHANICAL_PRESS.get().getDefaultInstance();
	}

	@Override
	public ItemStack getSubIcon() {
		return Items.CRAFTING_TABLE.getDefaultInstance();
	}

	@Override
	public List<ItemStack> getCraftReferences() {
		return List.of(AllItems.MECHANICAL_PRESS.get().getDefaultInstance(), AllItems.BASIN.get().getDefaultInstance());
	}
}
