package com.simibubi.create.compat.rrv.category;

import java.util.List;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.compat.rrv.CreateCategory;
import com.simibubi.create.compat.rrv.view.FanSmokingView;
import com.simibubi.create.foundation.utility.CreateLang;

import cc.cassian.rrv.api.recipe.ReliableClientRecipe;
import cc.cassian.rrv.client.recipe.ClientRecipeManager;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmokingRecipe;

public class FanSmokingCategory extends CreateCategory {
	public static final FanSmokingCategory INSTANCE = new FanSmokingCategory();

	public static void register(ClientRecipeManager recipeManager, List<ReliableClientRecipe> output) {
		for (RecipeHolder<SmokingRecipe> entry : recipeManager.getRecipesForType(RecipeType.SMOKING)) {
			if (AllRecipeTypes.CAN_BE_AUTOMATED.test(entry)) {
				output.add(new FanSmokingView(entry.id().identifier(), entry.value()));
			}
		}
	}

	public FanSmokingCategory() {
		super("fan_smoking");
	}

	@Override
	public Component getDisplayName() {
		return CreateLang.translateDirect("recipe.fan_smoking");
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
		return Items.CAMPFIRE.getDefaultInstance();
	}

	@Override
	public List<ItemStack> getCraftReferences() {
		return List.of(AllItems.ENCASED_FAN.get().getDefaultInstance());
	}
}
