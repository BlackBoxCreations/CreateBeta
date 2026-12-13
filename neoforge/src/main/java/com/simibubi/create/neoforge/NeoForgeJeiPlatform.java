package com.simibubi.create.neoforge;

import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Stream;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.compat.jei.JeiPlatform;
import com.simibubi.create.infrastructure.fluids.FluidStack;

import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.registration.ISubtypeRegistration;
import mezz.jei.api.runtime.IIngredientManager;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluid;

import net.neoforged.neoforge.common.crafting.DataComponentIngredient;

public class NeoForgeJeiPlatform implements JeiPlatform {
	@Override
	public boolean isCustom(Ingredient ingredient) {
		return ingredient.isCustom();
	}

	@Override
	public Ingredient componentsIngredient(ItemStack stack) {
		return DataComponentIngredient.of(false, stack);
	}

	@Override
	public Optional<FluidStack> displayedFluid(IRecipeSlotView slot) {
		return slot.getDisplayedIngredient(NeoForgeTypes.FLUID_STACK).map(stack -> toStack(stack.getFluid(), stack.getAmount(), stack.getComponentsPatch()));
	}

	@Override
	public Stream<FluidStack> allFluids(IIngredientManager manager) {
		return manager.getAllIngredients(NeoForgeTypes.FLUID_STACK).stream().map(stack -> toStack(stack.getFluid(), stack.getAmount(), stack.getComponentsPatch()));
	}

	@Override
	public void registerFluidSubtype(ISubtypeRegistration registration, Fluid fluid, Function<FluidStack, @Nullable Object> data) {
		registration.registerSubtypeInterpreter(NeoForgeTypes.FLUID_STACK, fluid, (ingredient, context) -> data.apply(toStack(ingredient.getFluid(), ingredient.getAmount(), ingredient.getComponentsPatch())));
	}

	private static FluidStack toStack(Fluid fluid, int amount, DataComponentPatch components) {
		return new FluidStack(fluid, amount, components);
	}
}
