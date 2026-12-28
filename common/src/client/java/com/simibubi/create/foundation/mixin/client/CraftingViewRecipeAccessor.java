package com.simibubi.create.foundation.mixin.client;

import java.util.HashMap;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import de.crafty.eiv.common.builtin.shaped.CraftingViewRecipe;
import de.crafty.eiv.common.recipe.inventory.SlotContent;

@Mixin(CraftingViewRecipe.class)
public interface CraftingViewRecipeAccessor {
	@Accessor(value = "ingredientSlotContents", remap = false)
	HashMap<Integer, SlotContent> getIngredientSlotContents();
}
