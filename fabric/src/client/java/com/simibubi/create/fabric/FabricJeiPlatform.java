package com.simibubi.create.fabric;

import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Stream;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.compat.jei.JeiPlatform;
import com.simibubi.create.infrastructure.fluids.FluidStack;

import mezz.jei.api.fabric.constants.FabricTypes;
import mezz.jei.api.fabric.ingredients.fluids.IJeiFluidIngredient;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.registration.ISubtypeRegistration;
import mezz.jei.api.runtime.IIngredientManager;
import net.fabricmc.fabric.api.recipe.v1.ingredient.DefaultCustomIngredients;
import net.fabricmc.fabric.api.recipe.v1.ingredient.FabricIngredient;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluid;

public class FabricJeiPlatform implements JeiPlatform {
	@Override
	public boolean isCustom(Ingredient ingredient) {
		return ((FabricIngredient) ingredient).getCustomIngredient() != null;
	}

	@Override
	public Ingredient componentsIngredient(ItemStack stack) {
		return DefaultCustomIngredients.components(stack);
	}

	@Override
	public Optional<FluidStack> displayedFluid(IRecipeSlotView slot) {
		return slot.getDisplayedIngredient(FabricTypes.FLUID_STACK).map(FabricJeiPlatform::toStack);
	}

	@Override
	public Stream<FluidStack> allFluids(IIngredientManager manager) {
		return manager.getAllIngredients(FabricTypes.FLUID_STACK).stream().map(FabricJeiPlatform::toStack);
	}

	@Override
	public void registerFluidSubtype(ISubtypeRegistration registration, Fluid fluid, Function<FluidStack, @Nullable Object> data) {
		registration.registerSubtypeInterpreter(FabricTypes.FLUID_STACK, fluid, (ingredient, context) -> data.apply(toStack(ingredient)));
	}

	private static FluidStack toStack(IJeiFluidIngredient ingredient) {
		FluidVariant variant = ingredient.getFluidVariant();
		return new FluidStack(variant.getFluid(), ingredient.getAmount(), variant.getComponentsPatch());
	}
}
