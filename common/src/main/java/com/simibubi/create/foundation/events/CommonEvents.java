package com.simibubi.create.foundation.events;

import java.util.Objects;
import java.util.stream.Stream;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.Create;
import com.simibubi.create.compat.trainmap.TrainMapSync;
import com.simibubi.create.content.contraptions.ContraptionHandler;
import com.simibubi.create.content.contraptions.actors.trainControls.ControlsServerHandler;
import com.simibubi.create.content.contraptions.minecart.CouplingPhysics;
import com.simibubi.create.content.contraptions.minecart.capability.CapabilityMinecartController;
import com.simibubi.create.content.equipment.armor.CardboardArmorHandler;
import com.simibubi.create.content.equipment.armor.DivingBootsItem;
import com.simibubi.create.content.equipment.armor.NetheriteDivingHandler;
import com.simibubi.create.content.equipment.bell.HauntedBellPulser;
import com.simibubi.create.content.equipment.clipboard.ClipboardValueSettingsHandler;
import com.simibubi.create.content.equipment.toolbox.ToolboxHandler;
import com.simibubi.create.content.equipment.wrench.WrenchEventHandler;
import com.simibubi.create.content.kinetics.chainConveyor.ServerChainConveyorHandler;
import com.simibubi.create.content.kinetics.deployer.DeployerPlayer;
import com.simibubi.create.content.kinetics.deployer.ManualApplicationHelper;
import com.simibubi.create.content.kinetics.drill.CobbleGenOptimisation;
import com.simibubi.create.content.redstone.link.controller.LinkedControllerServerHandler;
import com.simibubi.create.foundation.blockEntity.behaviour.edgeInteraction.EdgeInteractionHandler;
import com.simibubi.create.foundation.utility.ServerSpeedProvider;
import com.simibubi.create.foundation.utility.TickBasedCache;

import net.createmod.catnip.data.WorldAttached;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Create's game-wide hooks, called by each loader at the matching moment: NeoForge forwards its events here, Fabric
 * calls in from a few mixins.
 */
public class CommonEvents {

	public static void onServerTick(MinecraftServer server) {
		Create.SCHEMATIC_RECEIVER.tick();
		ServerSpeedProvider.serverTick(server);
		Create.RAILWAYS.sync.serverTick(server);
		ServerChainConveyorHandler.tick(server);
		TrainMapSync.serverTick(server);
		TickBasedCache.tick();
	}

	public static void onServerWorldTick(ServerLevel world) {
		ContraptionHandler.tick(world);
		CapabilityMinecartController.tick(world);
		CouplingPhysics.tick(world);
		LinkedControllerServerHandler.tick(world);
		ControlsServerHandler.tick(world);
		Create.RAILWAYS.tick(world);
		Create.LOGISTICS.tick(world);
	}

	/**
	 * A server level just loaded. The overworld also loads the train and logistics networks, once its saved data
	 * storage is ready.
	 */
	public static void onLoadWorld(ServerLevel world) {
		Create.REDSTONE_LINK_NETWORK_HANDLER.onLoadWorld(world);
		Create.TORQUE_PROPAGATOR.onLoadWorld(world);
		if (world.dimension() == Level.OVERWORLD) {
			MinecraftServer server = world.getServer();
			Create.RAILWAYS.levelLoaded(server);
			Create.LOGISTICS.levelLoaded(server);
		}
	}

	public static void onUnloadWorld(LevelAccessor world) {
		Create.REDSTONE_LINK_NETWORK_HANDLER.onUnloadWorld(world);
		Create.TORQUE_PROPAGATOR.onUnloadWorld(world);
		WorldAttached.invalidateWorld(world);
		CobbleGenOptimisation.invalidateWorld(world);
	}

	public static void serverStopping(MinecraftServer server) {
		Create.SCHEMATIC_RECEIVER.shutdown();
	}

	public static void serverStopped(MinecraftServer server) {
		Create.SERVER = null;
	}

	public static void playerLoggedIn(ServerPlayer player) {
		Create.RAILWAYS.playerLogin(player.level().getServer(), player);
	}

	public static void onPlayerTick(ServerPlayer player) {
		HauntedBellPulser.hauntedBellCreatesPulse(player);
	}

	public static void onEntityTick(Entity entity, ServerLevel world) {
		CapabilityMinecartController.entityTick(entity);
		DivingBootsItem.accelerateDescentUnderwater(entity);
		CardboardArmorHandler.mobsMayLoseTargetWhenItIsWearingCardboard(entity);
		ToolboxHandler.entityTick(entity, world);
	}

	/**
	 * An entity joins a server level, either newly spawned or, with loaded set, read back from disk.
	 */
	public static void onEntityAdded(Entity entity, boolean loaded) {
		ContraptionHandler.addSpawnedContraptionsToCollisionList(entity);
		if (!loaded) {
			CapabilityMinecartController.attach(entity);
		}
	}

	public static void onEntityLeaveLevel(Entity entity, ServerLevel world) {
		if (!entity.isAlive()) {
			CapabilityMinecartController.onEntityDeath(world, entity);
		}
	}

	public static void onLivingEquipmentChange(LivingEntity entity) {
		if (entity instanceof Player player) {
			CardboardArmorHandler.playerChangesEquipment(player);
			NetheriteDivingHandler.onEquipmentChange(player);
		}
	}

	/**
	 * Whether mobs should not see this entity at all: it is crouching in a full set of cardboard armor.
	 */
	public static boolean playersStealthWhenWearingCardboard(LivingEntity entity) {
		return CardboardArmorHandler.testForStealth(entity);
	}

	/**
	 * Whether a death drops no experience, because a deployer landed the last hit.
	 */
	public static boolean deployerKillsDoNotSpawnXP(LivingEntity entity) {
		return entity.getLastHurtByPlayer() instanceof DeployerPlayer;
	}

	/**
	 * A player right-clicks a block, on either side, before the block or item gets to act. A result means Create
	 * handled the click and the game should stop there with it.
	 */
	@Nullable
	public static InteractionResult onRightClickBlock(Level level, Player player, ItemStack stack, InteractionHand hand, BlockHitResult hit) {
		if (player.isSpectator()) {
			return null;
		}
		BlockPos pos = hit.getBlockPos();
		return Stream.<RightClickBlockHandle>of(
				WrenchEventHandler::useOwnWrenchLogicForCreateBlocks,
				ClipboardValueSettingsHandler::rightClickToCopy,
				ManualApplicationHelper::manualApplicationRecipesApplyInWorld,
				EdgeInteractionHandler::onBlockActivated
			).map(handler -> handler.onRightClickBlock(level, player, stack, hand, hit, pos)).filter(Objects::nonNull)
			.findFirst().orElse(null);
	}

	@FunctionalInterface
	private interface RightClickBlockHandle {
		@Nullable
		InteractionResult onRightClickBlock(Level level, Player player, ItemStack stack, InteractionHand hand, BlockHitResult hit, BlockPos pos);
	}
}
