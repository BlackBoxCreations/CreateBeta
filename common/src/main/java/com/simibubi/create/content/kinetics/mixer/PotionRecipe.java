package com.simibubi.create.content.kinetics.mixer;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.AllRecipeSerializers;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.Create;
import com.simibubi.create.content.fluids.potion.PotionFluidHandler;
import com.simibubi.create.content.processing.RecipeLoader;
import com.simibubi.create.content.processing.basin.BasinInput;
import com.simibubi.create.content.processing.basin.BasinRecipe;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.SizedIngredient;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.ServerFilteringBehaviour;
import com.simibubi.create.foundation.fluid.FluidIngredient;
import com.simibubi.create.foundation.fluid.FluidPotionIngredient;
import com.simibubi.create.infrastructure.component.BottleType;
import com.simibubi.create.infrastructure.fluids.FluidStack;
import com.simibubi.create.infrastructure.fluids.FluidUnits;

import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryLoadTask.PendingRegistration;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.BrewingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;


public record PotionRecipe(FluidStack result, FluidIngredient fluidIngredient,
						   Ingredient ingredient) implements BasinRecipe {
	public static final MapCodec<PotionRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec((RecordCodecBuilder.Instance<PotionRecipe> instance) -> instance.group(
		FluidStack.CODEC.fieldOf("result").forGetter(PotionRecipe::result),
		FluidIngredient.CODEC.fieldOf("fluid_ingredient").forGetter(PotionRecipe::fluidIngredient),
		Ingredient.CODEC.fieldOf("ingredient").forGetter(PotionRecipe::ingredient)
	).apply(instance, PotionRecipe::new));
	public static final StreamCodec<RegistryFriendlyByteBuf, PotionRecipe> STREAM_CODEC = StreamCodec.composite(
		FluidStack.PACKET_CODEC,
		PotionRecipe::result,
		FluidIngredient.PACKET_CODEC,
		PotionRecipe::fluidIngredient,
		Ingredient.CONTENTS_STREAM_CODEC,
		PotionRecipe::ingredient,
		PotionRecipe::new
	);
	public static final RecipeSerializer<PotionRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

	public static void createFromBrewing(PendingRegistration<Recipe<?>> entry, BrewingRecipe recipe) {
		FluidIngredient fluidIngredient = FluidPotionIngredient.of(recipe.getInput(), FluidUnits.BUCKET);
		if (fluidIngredient == null) {
			return;
		}
		Ingredient ingredient = recipe.getReagent().ingredient();
		ItemStackTemplate output = recipe.getOutput();
		BottleType type = PotionFluidHandler.bottleTypeFromItem(output.item().value());
		PotionContents potionContents = output.components().get(DataComponentMap.EMPTY, DataComponents.POTION_CONTENTS);
		if (potionContents == null) {
			potionContents = PotionContents.EMPTY;
		}
		FluidStack result = PotionFluidHandler.getFluidStack(FluidUnits.BUCKET, potionContents, type);
		Identifier id = entry.key().identifier();
		RecipeLoader.addRecipe(
			Identifier.fromNamespaceAndPath(Create.ID, id.getNamespace() + "/" + id.getPath()),
			new PotionRecipe(result, fluidIngredient, ingredient)
		);
	}

	@Override
	public int getIngredientSize() {
		return 2;
	}

	@Override
	public List<SizedIngredient> ingredients() {
		return List.of(new SizedIngredient(ingredient, 1));
	}

	@Override
	public List<FluidIngredient> fluidIngredients() {
		return List.of(fluidIngredient);
	}

	@Override
	public HeatCondition heat() {
		return HeatCondition.HEATED;
	}

	@Override
	public boolean matches(BasinInput input, Level world) {
		if (!HeatCondition.HEATED.testBlazeBurner(input.heat())) {
			return false;
		}
		ServerFilteringBehaviour filter = input.filter();
		if (filter == null) {
			return false;
		}
		if (!filter.test(result)) {
			return false;
		}
		List<ItemStack> outputs = BasinRecipe.tryCraft(input, ingredient);
		if (outputs == null) {
			return false;
		}
		if (!BasinRecipe.matchFluidIngredient(input, fluidIngredient)) {
			return false;
		}
		return input.acceptOutputs(outputs, List.of(result), true);
	}

	@Override
	public boolean apply(BasinInput input) {
		if (!HeatCondition.HEATED.testBlazeBurner(input.heat())) {
			return false;
		}
		Deque<Runnable> changes = new ArrayDeque<>();
		List<ItemStack> outputs = BasinRecipe.prepareCraft(input, ingredient, changes);
		if (outputs == null) {
			return false;
		}
		if (!BasinRecipe.prepareFluidCraft(input, fluidIngredient, changes)) {
			return false;
		}
		List<FluidStack> fluids = List.of(result);
		if (!input.acceptOutputs(outputs, fluids, true)) {
			return false;
		}
		changes.forEach(Runnable::run);
		return input.acceptOutputs(outputs, fluids, false);
	}

	@Override
	public RecipeSerializer<PotionRecipe> getSerializer() {
		return AllRecipeSerializers.POTION;
	}

	@Override
	public RecipeType<PotionRecipe> getType() {
		return AllRecipeTypes.POTION;
	}
}