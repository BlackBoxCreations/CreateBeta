package com.simibubi.create.compat.rrv.category;

import java.util.List;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.compat.rrv.CreateCategory;
import com.simibubi.create.compat.rrv.view.MillingView;
import com.simibubi.create.content.kinetics.millstone.MillingRecipe;

import cc.cassian.rrv.api.recipe.ReliableClientRecipe;
import cc.cassian.rrv.client.recipe.ClientRecipeManager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

public class MillingCategory extends CreateCategory {
	public static final MillingCategory INSTANCE = new MillingCategory();

	public static void register(ClientRecipeManager recipeManager, List<ReliableClientRecipe> output) {
		for (RecipeHolder<MillingRecipe> entry : recipeManager.getRecipesForType(AllRecipeTypes.MILLING)) {
			output.add(new MillingView(entry.id().identifier(), entry.value()));
		}
	}

	public MillingCategory() {
		super("milling");
	}

	@Override
	public int getDisplayHeight() {
		return 47;
	}

	@Override
	public ItemStack getIcon() {
		return AllItems.MILLSTONE.get().getDefaultInstance();
	}

	@Override
	public ItemStack getSubIcon() {
		return AllItems.WHEAT_FLOUR.get().getDefaultInstance();
	}

	@Override
	public List<ItemStack> getCraftReferences() {
		return List.of(AllItems.MILLSTONE.get().getDefaultInstance());
	}
}
