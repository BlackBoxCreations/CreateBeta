package com.simibubi.create.compat.rrv.category;

import java.util.List;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.compat.rrv.CreateCategory;
import com.simibubi.create.compat.rrv.view.DeployingView;
import com.simibubi.create.content.equipment.sandPaper.SandPaperPolishingRecipe;
import com.simibubi.create.content.kinetics.deployer.DeployerApplicationRecipe;
import com.simibubi.create.content.kinetics.deployer.ManualApplicationRecipe;

import cc.cassian.rrv.api.recipe.ReliableClientRecipe;
import cc.cassian.rrv.client.recipe.ClientRecipeManager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

public class DeployingCategory extends CreateCategory {
	public static final DeployingCategory INSTANCE = new DeployingCategory();

	public DeployingCategory() {
		super("deploying");
	}

	public static void register(ClientRecipeManager recipeManager, List<ReliableClientRecipe> output) {
		for (RecipeHolder<DeployerApplicationRecipe> entry : recipeManager.getRecipesForType(AllRecipeTypes.DEPLOYING)) {
			output.add(new DeployingView(entry.id().identifier(), entry.value()));
		}
		for (RecipeHolder<ManualApplicationRecipe> entry : recipeManager.getRecipesForType(AllRecipeTypes.ITEM_APPLICATION)) {
			output.add(new DeployingView(entry.id().identifier(), entry.value()));
		}
		for (RecipeHolder<SandPaperPolishingRecipe> entry : recipeManager.getRecipesForType(AllRecipeTypes.SANDPAPER_POLISHING)) {
			output.add(new DeployingView(entry.id().identifier(), entry.value()));
		}
	}

	@Override
	public int getDisplayHeight() {
		return 70;
	}

	@Override
	public ItemStack getIcon() {
		return AllItems.DEPLOYER.get().getDefaultInstance();
	}

	@Override
	public List<ItemStack> getCraftReferences() {
		return List.of(
			AllItems.DEPLOYER.get().getDefaultInstance(),
			AllItems.DEPOT.get().getDefaultInstance(),
			AllItems.BELT_CONNECTOR.get().getDefaultInstance()
		);
	}
}
