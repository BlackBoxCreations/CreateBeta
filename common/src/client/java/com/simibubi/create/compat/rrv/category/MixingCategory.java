package com.simibubi.create.compat.rrv.category;

import java.util.List;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.compat.rrv.CreateCategory;
import com.simibubi.create.compat.rrv.view.MixingView;
import com.simibubi.create.content.kinetics.mixer.MixingRecipe;

import cc.cassian.rrv.api.recipe.ReliableClientRecipe;
import cc.cassian.rrv.client.recipe.ClientRecipeManager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

public class MixingCategory extends CreateCategory {
	public static final MixingCategory INSTANCE = new MixingCategory();

	public static void register(ClientRecipeManager recipeManager, List<ReliableClientRecipe> output) {
		for (RecipeHolder<MixingRecipe> entry : recipeManager.getRecipesForType(AllRecipeTypes.MIXING)) {
			output.add(new MixingView(entry.id().identifier(), entry.value()));
		}
	}

	public MixingCategory() {
		super("mixing");
	}

	@Override
	public int getDisplayHeight() {
		return 99;
	}

	@Override
	public ItemStack getIcon() {
		return AllItems.MECHANICAL_MIXER.get().getDefaultInstance();
	}

	@Override
	public ItemStack getSubIcon() {
		return AllItems.BASIN.get().getDefaultInstance();
	}

	@Override
	public List<ItemStack> getCraftReferences() {
		return List.of(AllItems.MECHANICAL_MIXER.get().getDefaultInstance(), AllItems.BASIN.get().getDefaultInstance());
	}
}
