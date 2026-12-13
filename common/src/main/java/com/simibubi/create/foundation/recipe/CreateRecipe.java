package com.simibubi.create.foundation.recipe;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.infrastructure.component.SequencedAssemblyJunk;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeInput;

public interface CreateRecipe<T extends RecipeInput> extends Recipe<T> {
	@Override
	default PlacementInfo placementInfo() {
		return PlacementInfo.NOT_PLACEABLE;
	}

	@Override
	default RecipeBookCategory recipeBookCategory() {
		return null;
	}

	@Override
	default String group() {
		return "";
	}

	@Override
	default boolean showNotification() {
		return true;
	}

	@Override
	default boolean isSpecial() {
		return true;
	}

	@Nullable
	static ItemStack getJunk(ItemStack stack) {
		SequencedAssemblyJunk junk = stack.get(AllDataComponents.SEQUENCED_ASSEMBLY_JUNK);
		if (junk != null && junk.hasJunk()) {
			return junk.getJunk();
		}
		return null;
	}
}
