package com.simibubi.create.compat.rrv.category;

import java.util.List;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.compat.rrv.CreateCategory;
import com.simibubi.create.compat.rrv.view.FanWashingView;
import com.simibubi.create.content.kinetics.fan.processing.SplashingRecipe;

import cc.cassian.rrv.api.recipe.ReliableClientRecipe;
import cc.cassian.rrv.client.recipe.ClientRecipeManager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;

public class FanWashingCategory extends CreateCategory {
	public static final FanWashingCategory INSTANCE = new FanWashingCategory();

	public static void register(ClientRecipeManager recipeManager, List<ReliableClientRecipe> output) {
		for (RecipeHolder<SplashingRecipe> entry : recipeManager.getRecipesForType(AllRecipeTypes.SPLASHING)) {
			output.add(new FanWashingView(entry.id().identifier(), entry.value()));
		}
	}

	public FanWashingCategory() {
		super("fan_washing");
	}

	@Override
	public int getDisplayHeight() {
		return 72;
	}

	@Override
	public ItemStack getIcon() {
		return AllItems.PROPELLER.get().getDefaultInstance();
	}

	@Override
	public ItemStack getSubIcon() {
		return Items.WATER_BUCKET.getDefaultInstance();
	}

	@Override
	public List<ItemStack> getCraftReferences() {
		return List.of(AllItems.ENCASED_FAN.get().getDefaultInstance());
	}
}
