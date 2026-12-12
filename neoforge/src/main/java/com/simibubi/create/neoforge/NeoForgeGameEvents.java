package com.simibubi.create.neoforge;

import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.AllServerReloadListeners;
import com.simibubi.create.AllSynchedDatas;
import com.simibubi.create.content.equipment.armor.DivingHelmetItem;
import com.simibubi.create.content.fluids.FluidBottleItemHook;
import com.simibubi.create.content.processing.burner.BlazeBurnerHandler;
import com.simibubi.create.content.trains.entity.CarriageEntityHandler;
import com.simibubi.create.foundation.events.CommonEvents;
import com.simibubi.create.infrastructure.command.AllCommands;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Game events Create listens to on NeoForge, where Fabric uses mixins into the same spots.
 */
public class NeoForgeGameEvents {
	public static void register(IEventBus bus) {
		bus.addListener(NeoForgeGameEvents::breathe);
		bus.addListener(NeoForgeGameEvents::addReloadListeners);
		bus.addListener(EventPriority.LOWEST, NeoForgeGameEvents::deathDrops);
		bus.addListener(NeoForgeGameEvents::enteringSection);
		bus.addListener(NeoForgeGameEvents::syncRecipes);
		bus.addListener(NeoForgeGameEvents::projectileImpact);
		bus.addListener(NeoForgeGameEvents::rightClickItem);
		bus.addListener(NeoForgeGameEvents::registerCommands);
		bus.addListener(NeoForgeGameEvents::serverTick);
		bus.addListener(NeoForgeGameEvents::levelTick);
		bus.addListener(NeoForgeGameEvents::loadLevel);
		bus.addListener(NeoForgeGameEvents::unloadLevel);
		bus.addListener(NeoForgeGameEvents::serverStopping);
		bus.addListener(NeoForgeGameEvents::serverStopped);
		bus.addListener(NeoForgeGameEvents::playerLoggedIn);
		bus.addListener(NeoForgeGameEvents::playerTick);
		bus.addListener(NeoForgeGameEvents::entityTick);
		bus.addListener(EventPriority.LOWEST, NeoForgeGameEvents::entityJoin);
		bus.addListener(NeoForgeGameEvents::entityLeave);
		bus.addListener(NeoForgeGameEvents::equipmentChange);
		bus.addListener(NeoForgeGameEvents::visibility);
		bus.addListener(NeoForgeGameEvents::experienceDrop);
		bus.addListener(NeoForgeGameEvents::rightClickBlock);
	}

	/**
	 * Clients only get the recipe types a mod sends them, and recipe viewers like JEI build Create's pages from those.
	 * Sent always, so a client with JEI sees Create's recipes on a server that doesn't have JEI installed.
	 */
	private static void syncRecipes(OnDatapackSyncEvent event) {
		event.sendRecipes(
			AllRecipeTypes.CRUSHING,
			AllRecipeTypes.CUTTING,
			AllRecipeTypes.MILLING,
			AllRecipeTypes.MIXING,
			AllRecipeTypes.COMPACTING,
			AllRecipeTypes.PRESSING,
			AllRecipeTypes.SANDPAPER_POLISHING,
			AllRecipeTypes.SPLASHING,
			AllRecipeTypes.HAUNTING,
			AllRecipeTypes.DEPLOYING,
			AllRecipeTypes.FILLING,
			AllRecipeTypes.EMPTYING,
			AllRecipeTypes.ITEM_APPLICATION,
			AllRecipeTypes.MECHANICAL_CRAFTING,
			AllRecipeTypes.SEQUENCED_ASSEMBLY,
			AllRecipeTypes.POTION
		);
	}

	private static void enteringSection(EntityEvent.EnteringSection event) {
		CarriageEntityHandler.onEntityEnterSection(event.getEntity(), event.getPackedOldPos(), event.getPackedNewPos());
	}

	/**
	 * NeoForge collects a dying entity's drops into a list of its own before they reach the world, so this is where a
	 * deployer takes the loot of what it killed and a crushing wheel stops it from scattering. On Fabric the same
	 * mixins that catch the items being added to the world do it.
	 */
	private static void deathDrops(LivingDropsEvent event) {
		LivingEntity entity = event.getEntity();
		if (AllSynchedDatas.CRUSH_DROP.get(entity)) {
			event.getDrops().forEach(drop -> drop.setDeltaMovement(Vec3.ZERO));
			return;
		}
		AllSynchedDatas.CAPTURE_DROPS.get(entity).ifPresent(captured -> {
			event.getDrops().forEach(drop -> captured.add(drop.getItem()));
			event.setCanceled(true);
		});
	}

	private static void registerCommands(RegisterCommandsEvent event) {
		AllCommands.register(event.getDispatcher());
	}

	private static void rightClickItem(PlayerInteractEvent.RightClickItem event) {
		if (FluidBottleItemHook.preventWaterBottlesFromCreatesFluids(event.getLevel(), event.getEntity(), event.getItemStack())) {
			event.setCancellationResult(InteractionResult.PASS);
			event.setCanceled(true);
		}
	}

	private static void projectileImpact(ProjectileImpactEvent event) {
		if (BlazeBurnerHandler.onThrowableImpact(event.getProjectile(), event.getRayTraceResult())) {
			event.setCanceled(true);
		}
	}

	private static void addReloadListeners(AddServerReloadListenersEvent event) {
		AllServerReloadListeners.all().forEach(listener -> event.addListener(listener.getId(), listener));
	}

	/**
	 * A diving helmet with a filled backtank lets a player breathe under water, and keeps track of air while diving
	 * in lava.
	 */
	private static void breathe(LivingBreatheEvent event) {
		if (!(event.getEntity() instanceof ServerPlayer player) || player.getAbilities().invulnerable) {
			return;
		}
		ServerLevel level = player.level();
		if (player.isEyeInFluid(FluidTags.WATER)) {
			if (!event.canBreathe() && DivingHelmetItem.breatheUnderwater(player, level)) {
				event.setCanBreathe(true);
			}
		} else if (player.isInLava()) {
			DivingHelmetItem.breatheInLava(player, level);
		}
	}

	private static void serverTick(ServerTickEvent.Post event) {
		CommonEvents.onServerTick(event.getServer());
	}

	private static void levelTick(LevelTickEvent.Post event) {
		if (event.getLevel() instanceof ServerLevel level) {
			CommonEvents.onServerWorldTick(level);
		}
	}

	/**
	 * Client levels load and unload through Create's client hooks, so only server levels are passed on here.
	 */
	private static void loadLevel(LevelEvent.Load event) {
		if (event.getLevel() instanceof ServerLevel level) {
			CommonEvents.onLoadWorld(level);
		}
	}

	private static void unloadLevel(LevelEvent.Unload event) {
		if (event.getLevel() instanceof ServerLevel level) {
			CommonEvents.onUnloadWorld(level);
		}
	}

	private static void serverStopping(ServerStoppingEvent event) {
		CommonEvents.serverStopping(event.getServer());
	}

	private static void serverStopped(ServerStoppedEvent event) {
		CommonEvents.serverStopped(event.getServer());
	}

	private static void playerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) {
			CommonEvents.playerLoggedIn(player);
		}
	}

	private static void playerTick(PlayerTickEvent.Post event) {
		if (event.getEntity() instanceof ServerPlayer player) {
			CommonEvents.onPlayerTick(player);
		}
	}

	private static void entityTick(EntityTickEvent.Pre event) {
		if (event.getEntity().level() instanceof ServerLevel level) {
			CommonEvents.onEntityTick(event.getEntity(), level);
		}
	}

	/**
	 * Runs last and only for joins nobody cancelled, so a contraption or minecart another mod keeps out of the level
	 * is never tracked.
	 */
	private static void entityJoin(EntityJoinLevelEvent event) {
		if (event.getLevel() instanceof ServerLevel) {
			CommonEvents.onEntityAdded(event.getEntity(), event.loadedFromDisk());
		}
	}

	private static void entityLeave(EntityLeaveLevelEvent event) {
		if (event.getLevel() instanceof ServerLevel level) {
			CommonEvents.onEntityLeaveLevel(event.getEntity(), level);
		}
	}

	private static void equipmentChange(LivingEquipmentChangeEvent event) {
		CommonEvents.onLivingEquipmentChange(event.getEntity());
	}

	private static void visibility(LivingEvent.LivingVisibilityEvent event) {
		if (CommonEvents.playersStealthWhenWearingCardboard(event.getEntity())) {
			event.modifyVisibility(0);
		}
	}

	private static void experienceDrop(LivingExperienceDropEvent event) {
		if (CommonEvents.deployerKillsDoNotSpawnXP(event.getEntity())) {
			event.setCanceled(true);
		}
	}

	/**
	 * Fires on both sides, so Create's handlers see the client's click as well as the server's.
	 */
	private static void rightClickBlock(PlayerInteractEvent.RightClickBlock event) {
		InteractionResult result = CommonEvents.onRightClickBlock(event.getLevel(), event.getEntity(), event.getItemStack(), event.getHand(), event.getHitVec());
		if (result != null) {
			event.setCanceled(true);
			event.setCancellationResult(result);
		}
	}
}
