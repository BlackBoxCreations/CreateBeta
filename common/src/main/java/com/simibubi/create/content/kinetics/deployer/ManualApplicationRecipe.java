package com.simibubi.create.content.kinetics.deployer;

import java.util.List;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.AllRecipeSerializers;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

public record ManualApplicationRecipe(List<ProcessingOutput> results, boolean keepHeldItem, Ingredient target,
									  Ingredient ingredient) implements ItemApplicationRecipe {
	public static final MapCodec<ManualApplicationRecipe> MAP_CODEC = ItemApplicationRecipe.createCodec(
		ManualApplicationRecipe::new);
	public static final StreamCodec<RegistryFriendlyByteBuf, ManualApplicationRecipe> STREAM_CODEC = ItemApplicationRecipe.createStreamCodec(
		ManualApplicationRecipe::new);
	public static final RecipeSerializer<ManualApplicationRecipe> SERIALIZER = new RecipeSerializer<>(
		MAP_CODEC,
		STREAM_CODEC
	);

	@Override
	public RecipeSerializer<ManualApplicationRecipe> getSerializer() {
		return AllRecipeSerializers.ITEM_APPLICATION;
	}

	@Override
	public RecipeType<ManualApplicationRecipe> getType() {
		return AllRecipeTypes.ITEM_APPLICATION;
	}
}
