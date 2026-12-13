package com.simibubi.create.platform.services;

import org.jspecify.annotations.Nullable;

import com.google.gson.JsonElement;
import com.mojang.authlib.GameProfile;
import com.mojang.serialization.DynamicOps;
import com.simibubi.create.content.kinetics.deployer.DeployerPlayer;
import com.simibubi.create.platform.Services;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;

/**
 * Loader hooks that work with the game's own classes. Loaded the first time it is used, which has to be after the
 * game itself is loaded; for anything earlier see {@link IPlatformHelper}.
 */
public interface IGameHelper {
	IGameHelper INSTANCE = Services.load(IGameHelper.class);

	/**
	 * Whether the entity is a fake player of the loader or of another mod, so player-only logic can skip it.
	 */
	boolean isLoaderFakePlayer(Entity entity);

	/**
	 * Adds whatever the loader keeps on fluid properties beyond vanilla's, like NeoForge's bucket sounds.
	 */
	Fluid.Properties extendFluidProperties(Fluid.Properties properties);

	/**
	 * A deployer player built on the loader's own fake player, so other mods treat it as one. {@code null} when the
	 * loader has none, and Create uses its own.
	 */
	@Nullable DeployerPlayer createLoaderDeployerPlayer(ServerLevel level, GameProfile profile);

	/**
	 * Creates one of Create's own registries and adds it to the game's registry of registries, the way the loader
	 * expects: synced to clients where the loader syncs registries.
	 *
	 * @param intrusiveHolders whether entries get their holder when they are created, like blocks and items
	 * @param onBake           runs once the registry is complete, and again whenever the loader rebuilds it
	 */
	<T> Registry<T> createRegistry(
		ResourceKey<? extends Registry<T>> key,
		boolean intrusiveHolders,
		@Nullable Runnable onBake
	);

	/**
	 * An ingredient, written as recipe JSON, that matches the item only while it carries the given components. Each
	 * loader has its own format for this.
	 */
	JsonElement componentsIngredient(DynamicOps<JsonElement> ops, Holder<Item> item, DataComponentPatch components);
}
