package com.simibubi.create.compat.eiv.display;

import java.util.List;

import com.simibubi.create.compat.eiv.CreateDisplay;
import com.simibubi.create.compat.eiv.EivCommonPlugin;
import com.simibubi.create.content.kinetics.saw.CuttingRecipe;

import de.crafty.eiv.common.api.recipe.EivRecipeType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

public class SawingDisplay extends CreateDisplay {
	public ItemStack result;
	public List<ItemStack> ingredient;

	public SawingDisplay() {
	}

	public SawingDisplay(RecipeHolder<CuttingRecipe> entry) {
		CuttingRecipe recipe = entry.value();
		result = recipe.result();
		ingredient = getItemStacks(recipe.ingredient());
	}

	@Override
	public void writeToTag(CompoundTag tag) {
		RegistryOps<Tag> ops = getServerOps();
		tag.store("result", ItemStack.CODEC, ops, result);
		tag.store("ingredient", STACKS_CODEC, ops, ingredient);
	}

	@Override
	public void loadFromTag(CompoundTag tag) {
		RegistryOps<Tag> ops = getClientOps();
		result = tag.read("result", ItemStack.CODEC, ops).orElseThrow();
		ingredient = tag.read("ingredient", STACKS_CODEC, ops).orElseThrow();
	}

	@Override
	public EivRecipeType<SawingDisplay> getRecipeType() {
		return EivCommonPlugin.SAWING;
	}
}
