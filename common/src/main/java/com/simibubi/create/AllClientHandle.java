package com.simibubi.create;

import java.util.UUID;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.elevator.ElevatorContactBlockEntity;
import com.simibubi.create.content.equipment.clipboard.ClipboardBlockEntity;
import com.simibubi.create.content.equipment.clipboard.ClipboardContent;
import com.simibubi.create.content.fluids.PipeConnection;
import com.simibubi.create.content.kinetics.steamEngine.SteamEngineBlockEntity;
import com.simibubi.create.content.kinetics.transmission.sequencer.SequencedGearshiftBlockEntity;
import com.simibubi.create.content.logistics.factoryBoard.PanelSlot;
import com.simibubi.create.content.logistics.factoryBoard.ServerFactoryPanelBehaviour;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlockEntity;
import com.simibubi.create.content.redstone.link.controller.LecternControllerBlockEntity;
import com.simibubi.create.content.redstone.thresholdSwitch.ThresholdSwitchBlockEntity;
import com.simibubi.create.content.trains.GlobalRailwayManager;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.content.trains.track.TrackBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public class AllClientHandle {
	public static AllClientHandle INSTANCE = new AllClientHandle();

	private static void warn() {
		Create.LOGGER.warn("Ignore the client call {}", Thread.currentThread().getStackTrace()[2].toString());
	}

	public boolean isClient() {
		return false;
	}

	public boolean shiftDown() {
		return false;
	}

	public void buildDebugInfo() {
		warn();
	}

	@Nullable
	public Player getPlayer() {
		warn();
		return null;
	}

	public void queueUpdate(BlockEntity entity) {
		warn();
	}

	public void addAirFlowParticle(Level world, BlockPos airCurrentPos, double x, double y, double z) {
		warn();
	}

	public void enableClientPlayerSound(Entity entity, float clamp) {
		warn();
	}

	public void showWaterBounds(Axis axis, BlockPlaceContext ctx) {
		warn();
	}

	public float getServerSpeed() {
		warn();
		return 1;
	}

	public void resetClientContraption(Contraption contraption) {
	}

	public void invalidateClientContraptionChildren(Contraption contraption) {
	}

	@Nullable
	public BlockEntity getBlockEntityClientSide(Contraption contraption, BlockPos localPos) {
		warn();
		return null;
	}

	public void spawnPipeParticles(
		Level world,
		BlockPos pos,
		PipeConnection.Flow flow,
		boolean openEnd,
		Direction side,
		int amount
	) {
		warn();
	}

	public void spawnSteamEngineParticles(SteamEngineBlockEntity be) {
		warn();
	}

	public void spawnSuperGlueParticles(Level world, BlockPos pos, Direction direction, boolean fullBlock) {
		warn();
	}

	public void tickBlazeBurnerAnimation(BlazeBurnerBlockEntity be) {
		warn();
	}

	public void createBasinFluidParticles(Level world, BasinBlockEntity blockEntity) {
		warn();
	}

	public void cartClicked(Player player, AbstractMinecart minecart) {
		warn();
	}

	public void advertiseToAddressHelper(ClipboardBlockEntity blockEntity) {
		warn();
	}

	public void updateClipboardScreen(UUID lastEdit, BlockPos pos, ClipboardContent content) {
		warn();
	}

	public GlobalRailwayManager getGlobalRailwayManager() {
		warn();
		return null;
	}

	public void registerToCurveInteraction(TrackBlockEntity be) {
		warn();
	}

	public void removeFromCurveInteraction(TrackBlockEntity be) {
		warn();
	}

	public void invalidateCarriage(CarriageContraptionEntity entity) {
		warn();
	}

	public void startControlling(Player player, AbstractContraptionEntity be, BlockPos pos) {
		warn();
	}

	public void tickBlazeBurnerMovement(MovementContext context) {
		warn();
	}

	public void cannonDontAnimateItem(InteractionHand hand) {
		warn();
	}

	public void tryToggleActive(LecternControllerBlockEntity controller) {
		warn();
	}

	public void toggleLinkedControllerBindMode(BlockPos pos) {
		warn();
	}

	public void toggleLinkedControllerActive() {
		warn();
	}

	public void factoryPanelMoveToSlot(SmartBlockEntity be, PanelSlot slot) {
		warn();
	}

	public boolean factoryPanelClicked(Level world, Player player, ServerFactoryPanelBehaviour behaviour) {
		warn();
		return false;
	}

	public void zapperDontAnimateItem(InteractionHand hand) {
		warn();
	}

	public void openSequencedGearshiftScreen(SequencedGearshiftBlockEntity be) {
		warn();
	}

	public void openClipboardScreen(Player player, DataComponentMap components, @Nullable BlockPos pos) {
		warn();
	}

	public void openDisplayLinkScreen(DisplayLinkBlockEntity be, Player player) {
		warn();
	}

	public void openThresholdSwitchScreen(ThresholdSwitchBlockEntity be, Player player) {
		warn();
	}

	public void openElevatorContactScreen(ElevatorContactBlockEntity be, Player player) {
		warn();
	}

	public void openStationScreen(Level world, BlockPos pos, Player player) {
		warn();
	}

	public void openFactoryPanelScreen(ServerFactoryPanelBehaviour behaviour, Player player) {
		warn();
	}

	public void openSymmetryWandScreen(ItemStack stack, InteractionHand hand) {
		warn();
	}

	public void openSchematicEditScreen() {
		warn();
	}

	public void openWorldshaperScreen(ItemStack item, InteractionHand hand) {
		warn();
	}
}
