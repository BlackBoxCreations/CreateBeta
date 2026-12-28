package com.simibubi.create.compat.rrv.category;

import java.util.Collection;
import java.util.List;
import java.util.function.Supplier;

import com.google.common.base.Suppliers;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.compat.rrv.CreateCategory;
import com.simibubi.create.compat.rrv.view.CrushingView;
import com.simibubi.create.content.kinetics.crusher.CrushingRecipe;
import com.simibubi.create.content.kinetics.millstone.MillingRecipe;

import cc.cassian.rrv.api.recipe.ReliableClientRecipe;
import cc.cassian.rrv.client.recipe.ClientRecipeManager;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient;
import net.fabricmc.fabric.api.recipe.v1.ingredient.FabricIngredient;
import net.minecraft.client.Minecraft;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;

public class CrushingCategory extends CreateCategory {
	public static final CrushingCategory INSTANCE = new CrushingCategory();

	public static void register(ClientRecipeManager recipeManager, List<ReliableClientRecipe> output) {
		Collection<RecipeHolder<CrushingRecipe>> crushingRecipes = recipeManager.getRecipesForType(AllRecipeTypes.CRUSHING);
		for (RecipeHolder<CrushingRecipe> entry : crushingRecipes) {
			output.add(new CrushingView(entry.id().identifier(), entry.value()));
		}
		Supplier<ContextMap> context = Suppliers.memoize(() -> SlotDisplayContext.fromLevel(Minecraft.getInstance().level));
		for (RecipeHolder<MillingRecipe> entry : recipeManager.getRecipesForType(AllRecipeTypes.MILLING)) {
			MillingRecipe recipe = entry.value();
			Ingredient ingredient = recipe.ingredient();
			CustomIngredient customIngredient = ((FabricIngredient) ingredient).getCustomIngredient();
			ItemStack firstInput;
			if (customIngredient == null) {
				firstInput = ingredient.values.stream().findFirst().map(item -> item.value().getDefaultInstance())
					.orElse(ItemStack.EMPTY);
			} else {
				firstInput = customIngredient.display().resolveForFirstStack(context.get());
			}
			if (!firstInput.isEmpty() && crushingRecipes.stream()
				.anyMatch(e -> e.value().ingredient().test(firstInput))) {
				continue;
			}
			output.add(new CrushingView(entry.id().identifier(), entry.value()));
		}
	}

	public CrushingCategory() {
		super("crushing");
	}

	@Override
	public int getDisplayHeight() {
		return 98;
	}

	@Override
	public ItemStack getIcon() {
		return AllItems.CRUSHING_WHEEL.get().getDefaultInstance();
	}

	@Override
	public ItemStack getSubIcon() {
		return AllItems.CRUSHED_GOLD.get().getDefaultInstance();
	}

	@Override
	public List<ItemStack> getCraftReferences() {
		return List.of(AllItems.CRUSHING_WHEEL.get().getDefaultInstance());
	}
}
