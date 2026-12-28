package com.simibubi.create.compat.rrv.category;

import java.util.List;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.compat.rrv.CreateCategory;
import com.simibubi.create.compat.rrv.view.SandPaperPolishingView;
import com.simibubi.create.content.equipment.sandPaper.SandPaperPolishingRecipe;

import cc.cassian.rrv.api.recipe.ReliableClientRecipe;
import cc.cassian.rrv.client.recipe.ClientRecipeManager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

public class SandPaperPolishingCategory extends CreateCategory {
	public static final SandPaperPolishingCategory INSTANCE = new SandPaperPolishingCategory();

	public static void register(ClientRecipeManager recipeManager, List<ReliableClientRecipe> output) {
		for (RecipeHolder<SandPaperPolishingRecipe> entry : recipeManager.getRecipesForType(AllRecipeTypes.SANDPAPER_POLISHING)) {
			output.add(new SandPaperPolishingView(entry.id().identifier(), entry.value()));
		}
	}

	public SandPaperPolishingCategory() {
		super("sandpaper_polishing");
	}

	@Override
	public int getDisplayHeight() {
		return 48;
	}

	@Override
	public ItemStack getIcon() {
		return AllItems.SAND_PAPER.get().getDefaultInstance();
	}

	@Override
	public List<ItemStack> getCraftReferences() {
		return List.of(AllItems.SAND_PAPER.get().getDefaultInstance(), AllItems.RED_SAND_PAPER.get().getDefaultInstance());
	}
}
