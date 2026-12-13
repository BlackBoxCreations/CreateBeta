package com.simibubi.create.compat.rrv.category;

import java.util.List;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.Create;
import com.simibubi.create.compat.rrv.CreateCategory;
import com.simibubi.create.compat.rrv.view.SpoutFillingView;
import com.simibubi.create.content.fluids.transfer.FillingRecipe;
import com.simibubi.create.foundation.fluid.FluidHelper;
import com.simibubi.create.infrastructure.fluids.BucketFluidInventory;
import com.simibubi.create.infrastructure.fluids.FluidItemInventory;
import com.simibubi.create.infrastructure.fluids.FluidStack;

import cc.cassian.rrv.api.recipe.ReliableClientRecipe;
import cc.cassian.rrv.client.recipe.ClientRecipeManager;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;


public class SpoutFillingCategory extends CreateCategory {
	public static final SpoutFillingCategory INSTANCE = new SpoutFillingCategory();

	public static void register(ClientRecipeManager recipeManager, List<ReliableClientRecipe> output) {
		for (RecipeHolder<FillingRecipe> entry : recipeManager.getRecipesForType(AllRecipeTypes.FILLING)) {
			output.add(new SpoutFillingView(entry.id().identifier(), entry.value()));
		}
		for (Fluid fluid : BuiltInRegistries.FLUID) {
			FluidState fluidState = fluid.defaultFluidState();
			if (fluid.isSource(fluidState)) {
				registerGenericItem(fluid, output);
			}
		}
	}

	private static void registerGenericItem(Fluid fluid, List<ReliableClientRecipe> output) {
		ItemStack item = Items.BUCKET.getDefaultInstance();
		try (FluidItemInventory capability = FluidHelper.getFluidInventory(item)) {
			if (capability == null) {
				return;
			}
			int insert = capability.insert(new FluidStack(fluid, BucketFluidInventory.CAPACITY));
			if (insert == 0) {
				return;
			}
			ItemStack result = capability.getContainer();
			if (result.isEmpty()) {
				return;
			}
			if (result.is(Items.BUCKET)) {
				return;
			}
			Identifier fluidName = BuiltInRegistries.FLUID.getKey(fluid);
			Identifier id = Identifier.fromNamespaceAndPath(
				Create.ID,
				"fill_minecraft_bucket_with_" + fluidName.getNamespace() + "_" + fluidName.getPath()
			);
			FluidStack fluidStack = new FluidStack(fluid, BucketFluidInventory.CAPACITY);
			output.add(new SpoutFillingView(id, result, fluidStack, item));
		}
	}

	public SpoutFillingCategory() {
		super("spout_filling");
	}

	@Override
	public int getDisplayHeight() {
		return 66;
	}

	@Override
	public ItemStack getIcon() {
		return AllItems.SPOUT.get().getDefaultInstance();
	}

	@Override
	public ItemStack getSubIcon() {
		return Items.WATER_BUCKET.getDefaultInstance();
	}

	@Override
	public List<ItemStack> getCraftReferences() {
		return List.of(AllItems.SPOUT.get().getDefaultInstance());
	}
}

