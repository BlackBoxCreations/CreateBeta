package com.simibubi.create.content.processing;

import java.util.Optional;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.BiFunction;
import java.util.stream.Stream;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Lifecycle;
import com.simibubi.create.Create;
import com.simibubi.create.content.kinetics.mixer.PotionRecipe;
import com.simibubi.create.platform.Services;

import net.minecraft.core.RegistrationInfo;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryLoadTask.PendingRegistration;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.repository.KnownPack;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.item.crafting.BrewingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;


public class RecipeLoader {
	public static final ConcurrentLinkedQueue<PendingRegistration<Recipe<?>>> recipes = new ConcurrentLinkedQueue<>();
	public static final RegistrationInfo registrationInfo = new RegistrationInfo(
		Optional.of(new KnownPack(
			Create.ID,
			"recipes",
			Create.VERSION
		)), Lifecycle.stable()
	);

	public static void addRecipe(Identifier id, Recipe<?> recipe) {
		recipes.add(new PendingRegistration<>(
			ResourceKey.create(Registries.RECIPE, id),
			Either.left(recipe),
			registrationInfo
		));
	}

	public static void onLoadRecipe(PendingRegistration<Recipe<?>> value, Recipe<?> recipe) {
		RecipeType<? extends Recipe<?>> type = recipe.getType();
		if (type == RecipeType.BREWING) {
			PotionRecipe.createFromBrewing(value, (BrewingRecipe) recipe);
		}
	}

	/**
	 * Adds Create's generated recipes, and drops any recipe that failed to parse. 26.3 loads recipes as a registry,
	 * where one broken file stops the world from loading; recipes used to be skipped with an error instead, and
	 * Create's recipes for other mods count on that when one of those mods renames an item.
	 */
	@SuppressWarnings("unchecked")
	public static <T> Stream<PendingRegistration<T>> onLoaded(Stream<PendingRegistration<T>> stream) {
		return Stream.concat(stream.filter(RecipeLoader::parsed), (Stream<PendingRegistration<T>>) (Object) recipes.stream());
	}

	private static boolean parsed(PendingRegistration<?> entry) {
		return entry.value().map(
			recipe -> true, error -> {
				if (Services.PLATFORM.isSkippedRegistryEntry(error)) {
					return true;
				}
				Create.LOGGER.error("Parsing error loading recipe {}", entry.key().identifier(), error);
				return false;
			}
		);
	}

	@SuppressWarnings("unchecked")
	public static <V> BiFunction<Identifier, Resource, V> createTask(BiFunction<Identifier, Resource, V> operation) {
		RecipeLoader.recipes.clear();
		return (BiFunction<Identifier, Resource, V>) new RecipeLoaderTask((BiFunction<Identifier, Resource, PendingRegistration<Recipe<?>>>) operation);
	}
}
