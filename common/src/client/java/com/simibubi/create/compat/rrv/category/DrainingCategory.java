package com.simibubi.create.compat.rrv.category;

import java.util.List;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.Create;
import com.simibubi.create.compat.rrv.CreateCategory;
import com.simibubi.create.compat.rrv.view.DrainingView;
import com.simibubi.create.content.fluids.transfer.EmptyingRecipe;
import com.simibubi.create.foundation.fluid.FluidHelper;
import com.simibubi.create.infrastructure.fluids.BucketFluidInventory;
import com.simibubi.create.infrastructure.fluids.FluidItemInventory;
import com.simibubi.create.infrastructure.fluids.FluidStack;

import cc.cassian.rrv.api.recipe.ReliableClientRecipe;
import cc.cassian.rrv.client.recipe.ClientRecipeManager;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.material.Fluid;

public class DrainingCategory extends CreateCategory {
	public static final DrainingCategory INSTANCE = new DrainingCategory();

	public static void register(ClientRecipeManager recipeManager, List<ReliableClientRecipe> output) {
		for (RecipeHolder<EmptyingRecipe> entry : recipeManager.getRecipesForType(AllRecipeTypes.EMPTYING)) {
			output.add(new DrainingView(entry.id().identifier(), entry.value()));
		}
		for (Fluid fluid : BuiltInRegistries.FLUID) {
			if (fluid.isSource(fluid.defaultFluidState())) {
				Item bucket = FluidHelper.getBucket(fluid);
				if (bucket == Items.AIR) {
					continue;
				}
				registerGenericItem(bucket.getDefaultInstance(), output);
			}
		}
		registerGenericItem(Items.MILK_BUCKET.getDefaultInstance(), output);
	}

	private static void registerGenericItem(ItemStack stack, List<ReliableClientRecipe> output) {
		try (FluidItemInventory capability = FluidHelper.getFluidInventory(stack)) {
			if (capability == null) {
				return;
			}
			FluidStack fluid = capability.extractAny(BucketFluidInventory.CAPACITY);
			if (fluid.isEmpty()) {
				return;
			}
			Identifier itemName = BuiltInRegistries.ITEM.getKey(stack.getItem());
			Identifier fluidName = BuiltInRegistries.FLUID.getKey(fluid.getFluid());
			Identifier id = Identifier.fromNamespaceAndPath(
				Create.ID,
				"empty_" + itemName.getNamespace() + "_" + itemName.getPath() + "_with_" + fluidName.getNamespace() + "_" + fluidName.getPath()
			);
			output.add(new DrainingView(id, capability.getContainer(), fluid, stack));
		}
	}

	public DrainingCategory() {
		super("draining");
	}

	@Override
	public int getDisplayHeight() {
		return 44;
	}

	@Override
	public ItemStack getIcon() {
		return AllItems.ITEM_DRAIN.get().getDefaultInstance();
	}

	@Override
	public ItemStack getSubIcon() {
		return Items.WATER_BUCKET.getDefaultInstance();
	}

	@Override
	public List<ItemStack> getCraftReferences() {
		return List.of(AllItems.ITEM_DRAIN.get().getDefaultInstance());
	}
}
