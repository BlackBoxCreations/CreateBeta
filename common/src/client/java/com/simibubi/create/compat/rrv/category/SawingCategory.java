package com.simibubi.create.compat.rrv.category;

import java.util.List;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.compat.rrv.CreateCategory;
import com.simibubi.create.compat.rrv.view.SawingView;
import com.simibubi.create.content.kinetics.saw.CuttingRecipe;

import cc.cassian.rrv.api.recipe.ReliableClientRecipe;
import cc.cassian.rrv.client.recipe.ClientRecipeManager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;

public class SawingCategory extends CreateCategory {
	public static final SawingCategory INSTANCE = new SawingCategory();

	public static void register(ClientRecipeManager recipeManager, List<ReliableClientRecipe> output) {
		for (RecipeHolder<CuttingRecipe> entry : recipeManager.getRecipesForType(AllRecipeTypes.CUTTING)) {
			output.add(new SawingView(entry.id().identifier(), entry.value()));
		}
	}

	public SawingCategory() {
		super("sawing");
	}

	@Override
	public int getDisplayHeight() {
		return 62;
	}

	@Override
	public ItemStack getIcon() {
		return AllItems.MECHANICAL_SAW.get().getDefaultInstance();
	}

	@Override
	public ItemStack getSubIcon() {
		return Items.OAK_LOG.getDefaultInstance();
	}

	@Override
	public List<ItemStack> getCraftReferences() {
		return List.of(AllItems.MECHANICAL_SAW.get().getDefaultInstance());
	}
}

