package com.simibubi.create.fabric.mixin;

import java.net.Proxy;
import java.util.Map;
import java.util.Optional;
import java.util.function.BooleanSupplier;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.datafixers.DataFixer;
import com.simibubi.create.foundation.events.CommonEvents;
import com.simibubi.create.infrastructure.worldgen.AllPlacedFeatures;

import net.createmod.catnip.platform.FabricNetworkHelper;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.Services;
import net.minecraft.server.WorldStem;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.progress.LevelLoadListener;
import net.minecraft.server.notifications.NotificationManager;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.LevelStorageSource;

@Mixin(MinecraftServer.class)
public abstract class MinecraftServerMixin {
	@Shadow
	public abstract RegistryAccess.Frozen registryAccess();

	@SuppressWarnings("OptionalUsedAsFieldOrParameterType")
	@Inject(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/LayeredRegistryAccess;compositeAccess()Lnet/minecraft/core/RegistryAccess$Frozen;", ordinal = 0))
	private void addBiomeFeatures(
		Thread serverThread,
		LevelStorageSource.LevelStorageAccess storageSource,
		PackRepository packRepository,
		WorldStem worldStem,
		Optional<GameRules> gameRules,
		Proxy proxy,
		DataFixer fixerUpper,
		Services services,
		LevelLoadListener levelLoadListener,
		boolean propagatesCrashes,
		NotificationManager notificationManager,
		long minRekeyTimeMs,
		CallbackInfo ci
	) {
		if ((Object) this instanceof DedicatedServer) {
			AllPlacedFeatures.register(registryAccess());
		}
	}

	@Inject(method = "tickServer(Ljava/util/function/BooleanSupplier;)V", at = @At("TAIL"))
	private void onServerTick(BooleanSupplier haveTime, CallbackInfo ci) {
		CommonEvents.onServerTick((MinecraftServer) (Object) this);
	}

	@Inject(method = "runServer()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/MinecraftServer;stopServer()V"))
	private void serverStopping(CallbackInfo ci) {
		CommonEvents.serverStopping((MinecraftServer) (Object) this);
	}

	@Inject(method = "tickChildren(Ljava/util/function/BooleanSupplier;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;tick(Ljava/util/function/BooleanSupplier;)V", shift = At.Shift.AFTER))
	private void onServerWorldTick(BooleanSupplier haveTime, CallbackInfo ci, @Local ServerLevel level) {
		CommonEvents.onServerWorldTick(level);
	}

	/**
	 * Every level but the overworld counts as loaded once it is in the server's level map. The overworld waits for
	 * its saved data storage, below, where NeoForge fires its load event too.
	 */
	@WrapOperation(method = "createLevels()V", at = @At(value = "INVOKE", target = "Ljava/util/Map;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"))
	private <K, V> V onLoadWorld(Map<K, V> map, K key, V value, Operation<V> original) {
		V result = original.call(map, key, value);
		if (value instanceof ServerLevel level && level.dimension() != Level.OVERWORLD) {
			CommonEvents.onLoadWorld(level);
		}
		return result;
	}

	@Inject(method = "createLevels()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/storage/ServerLevelData;isInitialized()Z"))
	private void onLoadOverworld(CallbackInfo ci) {
		FabricNetworkHelper.setServer((MinecraftServer) (Object) this);
		CommonEvents.onLoadWorld(((MinecraftServer) (Object) this).overworld());
	}

	@Inject(method = "stopServer()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;close()V"))
	private void onUnloadWorld(CallbackInfo ci, @Local ServerLevel level) {
		CommonEvents.onUnloadWorld(level);
	}

	@Inject(method = "runServer()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/MinecraftServer;onServerExit()V"))
	private void serverStopped(CallbackInfo ci) {
		CommonEvents.serverStopped((MinecraftServer) (Object) this);
		FabricNetworkHelper.setServer(null);
	}
}
