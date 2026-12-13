package com.simibubi.create.compat.rrv.category;

import java.util.List;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.compat.rrv.CreateCategory;
import com.simibubi.create.compat.rrv.view.SequencedAssemblyView;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;

import cc.cassian.rrv.api.recipe.ReliableClientRecipe;
import cc.cassian.rrv.client.recipe.ClientRecipeManager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

public class SequencedAssemblyCategory extends CreateCategory {
	public static final SequencedAssemblyCategory INSTANCE = new SequencedAssemblyCategory();

	public static void register(ClientRecipeManager recipeManager, List<ReliableClientRecipe> output) {
		for (RecipeHolder<SequencedAssemblyRecipe> entry : recipeManager.getRecipesForType(AllRecipeTypes.SEQUENCED_ASSEMBLY)) {
			output.add(new SequencedAssemblyView(entry.id().identifier(), entry.value()));
		}
	}

	public SequencedAssemblyCategory() {
		super("sequenced_assembly");
	}

	@Override
	public int getDisplayHeight() {
		return 119;
	}

	@Override
	public ItemStack getIcon() {
		return AllItems.PRECISION_MECHANISM.get().getDefaultInstance();
	}
}
