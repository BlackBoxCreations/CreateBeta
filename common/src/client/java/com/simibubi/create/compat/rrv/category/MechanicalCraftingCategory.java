package com.simibubi.create.compat.rrv.category;

import java.util.List;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.compat.rrv.CreateCategory;
import com.simibubi.create.compat.rrv.view.MechanicalCraftingView;
import com.simibubi.create.content.kinetics.crafter.MechanicalCraftingRecipe;

import cc.cassian.rrv.api.recipe.ReliableClientRecipe;
import cc.cassian.rrv.client.recipe.ClientRecipeManager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

public class MechanicalCraftingCategory extends CreateCategory {
	public static final MechanicalCraftingCategory INSTANCE = new MechanicalCraftingCategory();

	public static void register(ClientRecipeManager recipeManager, List<ReliableClientRecipe> output) {
		for (RecipeHolder<MechanicalCraftingRecipe> entry : recipeManager.getRecipesForType(AllRecipeTypes.MECHANICAL_CRAFTING)) {
			output.add(new MechanicalCraftingView(entry.id().identifier(), entry.value()));
		}
	}

	public MechanicalCraftingCategory() {
		super("mechanical_crafting");
	}

	@Override
	public int getDisplayHeight() {
		return 94;
	}

	@Override
	public ItemStack getIcon() {
		return AllItems.MECHANICAL_CRAFTER.get().getDefaultInstance();
	}

	@Override
	public List<ItemStack> getCraftReferences() {
		return List.of(AllItems.MECHANICAL_CRAFTER.get().getDefaultInstance());
	}
}
