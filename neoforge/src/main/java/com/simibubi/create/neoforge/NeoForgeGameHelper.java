package com.simibubi.create.neoforge;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.google.gson.JsonElement;
import com.mojang.authlib.GameProfile;
import com.mojang.serialization.DynamicOps;
import com.simibubi.create.content.kinetics.deployer.DeployerNeoForgeFakePlayer;
import com.simibubi.create.content.kinetics.deployer.DeployerPlayer;
import com.simibubi.create.platform.services.IGameHelper;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluid;

import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.common.crafting.DataComponentIngredient;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegistryBuilder;

public class NeoForgeGameHelper implements IGameHelper {
	private static final List<Registry<?>> REGISTRIES = new ArrayList<>();

	@Override
	public boolean isLoaderFakePlayer(Entity entity) {
		return entity instanceof FakePlayer;
	}

	@Override
	public DeployerPlayer createLoaderDeployerPlayer(ServerLevel level, GameProfile profile) {
		return new DeployerNeoForgeFakePlayer(level, profile);
	}

	@Override
	public <T> Registry<T> createRegistry(
		ResourceKey<? extends Registry<T>> key,
		boolean intrusiveHolders,
		@Nullable Runnable onBake
	) {
		RegistryBuilder<T> builder = new RegistryBuilder<>(key).sync(true);
		if (intrusiveHolders) {
			builder.withIntrusiveHolders();
		}
		if (onBake != null) {
			builder.onBake(registry -> onBake.run());
		}
		Registry<T> registry = builder.create();
		REGISTRIES.add(registry);
		return registry;
	}

	@Override
	public JsonElement componentsIngredient(DynamicOps<JsonElement> ops, Holder<Item> item, DataComponentPatch components) {
		return Ingredient.CODEC.encodeStart(ops, DataComponentIngredient.of(false, components, HolderSet.direct(item)))
			.getOrThrow();
	}

	/**
	 * Hands Create's registries to NeoForge; they have to exist by the time this event fires.
	 */
	@Override
	public Fluid.Properties extendFluidProperties(Fluid.Properties properties) {
		return properties.sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY);
	}

	public static void registerRegistries(NewRegistryEvent event) {
		REGISTRIES.forEach(event::register);
	}
}
