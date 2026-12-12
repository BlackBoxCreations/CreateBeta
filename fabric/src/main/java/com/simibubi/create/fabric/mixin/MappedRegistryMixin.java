package com.simibubi.create.fabric.mixin;

import java.util.Map;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import com.simibubi.create.LegacyIds;

import net.minecraft.core.Holder;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

/**
 * Lets lookups by an id older versions of Create used find what is registered under now, the same way NeoForge's
 * registry aliases do. Ids the registry knows are never touched.
 */
@Mixin(MappedRegistry.class)
public abstract class MappedRegistryMixin<T> {
	@Shadow
	@Final
	private Map<Identifier, Holder.Reference<T>> byLocation;

	@Unique
	private @Nullable Map<Identifier, Identifier> create$legacyIds;

	@Shadow
	public abstract ResourceKey<? extends Registry<T>> key();

	@ModifyVariable(method = "get(Lnet/minecraft/resources/Identifier;)Ljava/util/Optional;", at = @At("HEAD"), argsOnly = true)
	private Identifier create$legacyGet(Identifier id) {
		return create$resolve(id);
	}

	@ModifyVariable(method = "getValue(Lnet/minecraft/resources/Identifier;)Ljava/lang/Object;", at = @At("HEAD"), argsOnly = true)
	private Identifier create$legacyGetValue(Identifier id) {
		return create$resolve(id);
	}

	@ModifyVariable(method = "get(Lnet/minecraft/resources/ResourceKey;)Ljava/util/Optional;", at = @At("HEAD"), argsOnly = true)
	private ResourceKey<T> create$legacyGetKey(ResourceKey<T> key) {
		return create$resolve(key);
	}

	@ModifyVariable(method = "getValue(Lnet/minecraft/resources/ResourceKey;)Ljava/lang/Object;", at = @At("HEAD"), argsOnly = true)
	private ResourceKey<T> create$legacyGetValueKey(ResourceKey<T> key) {
		return create$resolve(key);
	}

	@Unique
	private ResourceKey<T> create$resolve(ResourceKey<T> key) {
		if (key == null) {
			return null;
		}
		Identifier id = key.identifier();
		Identifier resolved = create$resolve(id);
		return resolved == id ? key : ResourceKey.create(key(), resolved);
	}

	@Unique
	private Identifier create$resolve(Identifier id) {
		Map<Identifier, Identifier> table = create$legacyIds;
		if (table == null) {
			table = create$legacyIds = LegacyIds.of(key());
		}
		if (id == null || table.isEmpty() || byLocation.containsKey(id)) {
			return id;
		}
		return table.getOrDefault(id, id);
	}
}
