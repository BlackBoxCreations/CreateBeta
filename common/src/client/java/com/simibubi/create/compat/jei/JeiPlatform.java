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

/**
 * The bits of the JEI plugin that differ per loader: JEI's fluid ingredient type and custom ingredients. Each loader
 * registers its own implementation as a service.
 */
public interface JeiPlatform {
	JeiPlatform INSTANCE = Services.load(JeiPlatform.class);

	/**
	 * Whether the ingredient is a loader custom ingredient rather than a plain list of items or a tag.
	 */
	boolean isCustom(Ingredient ingredient);

	/**
	 * An ingredient that matches this item with exactly these components.
	 */
	Ingredient componentsIngredient(ItemStack stack);

	Optional<FluidStack> displayedFluid(IRecipeSlotView slot);

	Stream<FluidStack> allFluids(IIngredientManager manager);

	void registerFluidSubtype(ISubtypeRegistration registration, Fluid fluid, Function<FluidStack, @Nullable Object> data);
}
