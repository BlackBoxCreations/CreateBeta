package com.simibubi.create.compat.rrv.category;

import java.util.List;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.compat.rrv.CreateCategory;
import com.simibubi.create.compat.rrv.view.PressingView;
import com.simibubi.create.content.kinetics.press.PressingRecipe;

import cc.cassian.rrv.api.recipe.ReliableClientRecipe;
import cc.cassian.rrv.client.recipe.ClientRecipeManager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

public class PressingCategory extends CreateCategory {
	public static final PressingCategory INSTANCE = new PressingCategory();

	public static void register(ClientRecipeManager recipeManager, List<ReliableClientRecipe> output) {
		for (RecipeHolder<PressingRecipe> entry : recipeManager.getRecipesForType(AllRecipeTypes.PRESSING)) {
			output.add(new PressingView(entry.id().identifier(), entry.value()));
		}
	}

	public PressingCategory() {
		super("pressing");
	}

	@Override
	public int getDisplayHeight() {
		return 72;
	}

	@Override
	public ItemStack getIcon() {
		return AllItems.MECHANICAL_PRESS.get().getDefaultInstance();
	}

	@Override
	public @Nullable ItemStack getSubIcon() {
		return AllItems.IRON_SHEET.get().getDefaultInstance();
	}

	@Override
	public List<ItemStack> getCraftReferences() {
		return List.of(AllItems.MECHANICAL_PRESS.get().getDefaultInstance());
	}
}
