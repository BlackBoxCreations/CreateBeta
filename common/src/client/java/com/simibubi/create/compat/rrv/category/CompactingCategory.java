package com.simibubi.create.compat.rrv.category;

import java.util.List;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.compat.rrv.CreateCategory;
import com.simibubi.create.compat.rrv.view.CompactingView;
import com.simibubi.create.content.kinetics.mixer.CompactingRecipe;

import cc.cassian.rrv.api.recipe.ReliableClientRecipe;
import cc.cassian.rrv.client.recipe.ClientRecipeManager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

public class CompactingCategory extends CreateCategory {
	public static final CompactingCategory INSTANCE = new CompactingCategory();

	public static void register(ClientRecipeManager recipeManager, List<ReliableClientRecipe> output) {
		for (RecipeHolder<CompactingRecipe> entry : recipeManager.getRecipesForType(AllRecipeTypes.COMPACTING)) {
			output.add(new CompactingView(entry.id().identifier(), entry.value()));
		}
	}

	public CompactingCategory() {
		super("packing");
	}

	@Override
	public int getDisplayHeight() {
		return 99;
	}

	@Override
	public ItemStack getIcon() {
		return AllItems.MECHANICAL_PRESS.get().getDefaultInstance();
	}

	@Override
	public ItemStack getSubIcon() {
		return AllItems.BASIN.get().getDefaultInstance();
	}

	@Override
	public List<ItemStack> getCraftReferences() {
		return List.of(AllItems.MECHANICAL_PRESS.get().getDefaultInstance(), AllItems.BASIN.get().getDefaultInstance());
	}
}
