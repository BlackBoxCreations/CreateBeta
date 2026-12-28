package com.simibubi.create.compat.jei;

import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Stream;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.infrastructure.fluids.FluidStack;
import com.simibubi.create.platform.Services;

import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.registration.ISubtypeRegistration;
import mezz.jei.api.runtime.IIngredientManager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluid;

public interface JeiPlatform {
	JeiPlatform INSTANCE = Services.load(JeiPlatform.class);

	boolean isCustom(Ingredient ingredient);

	Ingredient componentsIngredient(ItemStack stack);

	Optional<FluidStack> displayedFluid(IRecipeSlotView slot);

	Stream<FluidStack> allFluids(IIngredientManager manager);

	void registerFluidSubtype(ISubtypeRegistration registration, Fluid fluid, Function<FluidStack, @Nullable Object> data);
}
