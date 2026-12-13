package com.simibubi.create.fabric;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.google.gson.JsonElement;
import com.mojang.authlib.GameProfile;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Lifecycle;
import com.simibubi.create.content.kinetics.deployer.DeployerFabricFakePlayer;
import com.simibubi.create.content.kinetics.deployer.DeployerPlayer;
import com.simibubi.create.foundation.recipe.ComponentsIngredient;
import com.simibubi.create.platform.services.IGameHelper;

import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Holder;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluid;

public class FabricGameHelper implements IGameHelper {
	private static final boolean FAKE_PLAYER_API = FabricLoader.getInstance().isModLoaded("fabric-events-interaction-v0");
	private static final List<Runnable> BAKE_CALLBACKS = new ArrayList<>();

	@Override
	public boolean isLoaderFakePlayer(Entity entity) {
		return FAKE_PLAYER_API && entity instanceof FakePlayer;
	}

	@Override
	public @Nullable DeployerPlayer createLoaderDeployerPlayer(ServerLevel level, GameProfile profile) {
		return FAKE_PLAYER_API ? new DeployerFabricFakePlayer(level, profile) : null;
	}

	@Override
	@SuppressWarnings("unchecked")
	public <T> Registry<T> createRegistry(
		ResourceKey<? extends Registry<T>> key,
		boolean intrusiveHolders,
		@Nullable Runnable onBake
	) {
		MappedRegistry<T> registry = new MappedRegistry<>(key, Lifecycle.stable(), intrusiveHolders);
		((WritableRegistry<WritableRegistry<?>>) BuiltInRegistries.REGISTRY).register(
			(ResourceKey<WritableRegistry<?>>) (Object) key,
			registry,
			RegistrationInfo.BUILT_IN
		);
		if (onBake != null) {
			BAKE_CALLBACKS.add(onBake);
		}
		return registry;
	}

	@Override
	public JsonElement componentsIngredient(DynamicOps<JsonElement> ops, Holder<Item> item, DataComponentPatch components) {
		return ComponentsIngredient.CODEC.encodeStart(ops, new ComponentsIngredient(Ingredient.of(item.value()), components))
			.getOrThrow();
	}

	/**
	 * Runs the bake callbacks of Create's registries, once the game's registries are frozen.
	 */
	@Override
	public Fluid.Properties extendFluidProperties(Fluid.Properties properties) {
		return properties;
	}

	public static void bakeRegistries() {
		BAKE_CALLBACKS.forEach(Runnable::run);
	}
}
