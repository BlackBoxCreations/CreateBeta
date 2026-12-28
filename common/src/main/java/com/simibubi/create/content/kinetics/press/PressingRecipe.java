package com.simibubi.create.content.kinetics.press;

import java.util.List;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.AllRecipeSerializers;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.recipe.CreateSingleStackRollableRecipe;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

public record PressingRecipe(List<ProcessingOutput> results,
							 Ingredient ingredient) implements CreateSingleStackRollableRecipe {
	public static final MapCodec<PressingRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
		ProcessingOutput.CODEC.listOf(1, 2).fieldOf("results").forGetter(PressingRecipe::results),
		Ingredient.CODEC.fieldOf("ingredient").forGetter(PressingRecipe::ingredient)
	).apply(instance, PressingRecipe::new));
	public static final StreamCodec<RegistryFriendlyByteBuf, PressingRecipe> STREAM_CODEC = StreamCodec.composite(
		ProcessingOutput.STREAM_CODEC.apply(ByteBufCodecs.list()),
		PressingRecipe::results,
		Ingredient.CONTENTS_STREAM_CODEC,
		PressingRecipe::ingredient,
		PressingRecipe::new
	);
	public static final RecipeSerializer<PressingRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

	@Override
	public RecipeSerializer<PressingRecipe> getSerializer() {
		return AllRecipeSerializers.PRESSING;
	}

	@Override
	public RecipeType<PressingRecipe> getType() {
		return AllRecipeTypes.PRESSING;
	}
}
