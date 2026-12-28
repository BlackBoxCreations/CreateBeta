package com.simibubi.create.compat.rrv.category;

import java.util.List;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.compat.rrv.CreateCategory;
import com.simibubi.create.compat.rrv.view.PotionView;
import com.simibubi.create.content.kinetics.mixer.PotionRecipe;

import cc.cassian.rrv.api.recipe.ReliableClientRecipe;
import cc.cassian.rrv.client.recipe.ClientRecipeManager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;

public class PotionCategory extends CreateCategory {
	public static final PotionCategory INSTANCE = new PotionCategory();

	public static void register(ClientRecipeManager recipeManager, List<ReliableClientRecipe> output) {
		for (RecipeHolder<PotionRecipe> entry : recipeManager.getRecipesForType(AllRecipeTypes.POTION)) {
			output.add(new PotionView(entry.id().identifier(), entry.value()));
		}
	}

	public PotionCategory() {
		super("automatic_brewing");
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
		return Items.BREWING_STAND.getDefaultInstance();
	}

	@Override
	public List<ItemStack> getCraftReferences() {
		return List.of(AllItems.MECHANICAL_MIXER.get().getDefaultInstance(), AllItems.BASIN.get().getDefaultInstance());
	}
}
