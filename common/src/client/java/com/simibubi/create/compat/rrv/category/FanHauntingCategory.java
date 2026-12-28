package com.simibubi.create.compat.rrv.category;

import java.util.List;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.compat.rrv.CreateCategory;
import com.simibubi.create.compat.rrv.view.FanHauntingView;
import com.simibubi.create.content.kinetics.fan.processing.HauntingRecipe;

import cc.cassian.rrv.api.recipe.ReliableClientRecipe;
import cc.cassian.rrv.client.recipe.ClientRecipeManager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;

public class FanHauntingCategory extends CreateCategory {
	public static final FanHauntingCategory INSTANCE = new FanHauntingCategory();

	public static void register(ClientRecipeManager recipeManager, List<ReliableClientRecipe> output) {
		for (RecipeHolder<HauntingRecipe> entry : recipeManager.getRecipesForType(AllRecipeTypes.HAUNTING)) {
			output.add(new FanHauntingView(entry.id().identifier(), entry.value()));
		}
	}

	public FanHauntingCategory() {
		super("fan_haunting");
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
		return Items.SOUL_CAMPFIRE.getDefaultInstance();
	}

	@Override
	public List<ItemStack> getCraftReferences() {
		return List.of(AllItems.ENCASED_FAN.get().getDefaultInstance());
	}
}
