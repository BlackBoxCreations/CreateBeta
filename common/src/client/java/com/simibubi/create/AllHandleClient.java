package com.simibubi.create;

import static com.simibubi.create.Create.LOGGER;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.systems.RenderSystem;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllClientHandle;
import com.simibubi.create.AllHandleClient;
import com.simibubi.create.AllKeys;
import com.simibubi.create.AllMenuScreens;
import com.simibubi.create.AllMovementBehaviours;
import com.simibubi.create.AllParticleTypes;
import com.simibubi.create.AllSpecialTextures;
import com.simibubi.create.AllSynchedDatas;
import com.simibubi.create.CreateClient;
import com.simibubi.create.compat.computercraft.AbstractComputerBehaviour;
import com.simibubi.create.compat.computercraft.AttachedComputerPacket;
import com.simibubi.create.compat.trainmap.TrainMapSyncClient;
import com.simibubi.create.compat.trainmap.TrainMapSyncPacket;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.ContraptionBlockChangedPacket;
import com.simibubi.create.content.contraptions.ContraptionColliderClient;
import com.simibubi.create.content.contraptions.ContraptionColliderLockPacket;
import com.simibubi.create.content.contraptions.ContraptionDisassemblyPacket;
import com.simibubi.create.content.contraptions.ContraptionRelocationPacket;
import com.simibubi.create.content.contraptions.ContraptionStallPacket;
import com.simibubi.create.content.contraptions.MountedStorageSyncPacket;
import com.simibubi.create.content.contraptions.OrientedContraptionEntity;
import com.simibubi.create.content.contraptions.actors.contraptionControls.ContraptionControlsMovement;
import com.simibubi.create.content.contraptions.actors.contraptionControls.ContraptionDisableActorPacket;
import com.simibubi.create.content.contraptions.actors.trainControls.ControlsHandler;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.elevator.ElevatorContactBlockEntity;
import com.simibubi.create.content.contraptions.elevator.ElevatorContactScreen;
import com.simibubi.create.content.contraptions.elevator.ElevatorContraption;
import com.simibubi.create.content.contraptions.elevator.ElevatorFloorListPacket;
import com.simibubi.create.content.contraptions.gantry.GantryContraptionEntity;
import com.simibubi.create.content.contraptions.gantry.GantryContraptionUpdatePacket;
import com.simibubi.create.content.contraptions.glue.GlueEffectPacket;
import com.simibubi.create.content.contraptions.glue.SuperGlueSelectionHandler;
import com.simibubi.create.content.contraptions.minecart.CouplingHandlerClient;
import com.simibubi.create.content.contraptions.render.ClientContraption;
import com.simibubi.create.content.contraptions.sync.ContraptionSeatMappingPacket;
import com.simibubi.create.content.contraptions.sync.LimbSwingUpdatePacket;
import com.simibubi.create.content.decoration.slidingDoor.SlidingDoorBlock;
import com.simibubi.create.content.equipment.bell.SoulPulseEffect;
import com.simibubi.create.content.equipment.bell.SoulPulseEffectPacket;
import com.simibubi.create.content.equipment.blueprint.BlueprintOverlayRenderer;
import com.simibubi.create.content.equipment.clipboard.ClipboardBlockEntity;
import com.simibubi.create.content.equipment.clipboard.ClipboardContent;
import com.simibubi.create.content.equipment.clipboard.ClipboardScreen;
import com.simibubi.create.content.equipment.potatoCannon.PotatoCannonPacket;
import com.simibubi.create.content.equipment.symmetryWand.SymmetryEffectPacket;
import com.simibubi.create.content.equipment.symmetryWand.SymmetryHandlerClient;
import com.simibubi.create.content.equipment.symmetryWand.SymmetryWandScreen;
import com.simibubi.create.content.equipment.zapper.ShootableGadgetRenderHandler;
import com.simibubi.create.content.equipment.zapper.ZapperBeamPacket;
import com.simibubi.create.content.equipment.zapper.ZapperRenderHandler.LaserBeam;
import com.simibubi.create.content.equipment.zapper.terrainzapper.WorldshaperScreen;
import com.simibubi.create.content.fluids.FluidFX;
import com.simibubi.create.content.fluids.PipeConnection;
import com.simibubi.create.content.fluids.particle.FluidParticleData;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.content.fluids.transfer.FluidSplashPacket;
import com.simibubi.create.content.kinetics.chainConveyor.ClientboundChainConveyorRidingPacket;
import com.simibubi.create.content.kinetics.fan.AirCurrentClient;
import com.simibubi.create.content.kinetics.fan.AirFlowParticleData;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPointHandler;
import com.simibubi.create.content.kinetics.steamEngine.PoweredShaftBlockEntity;
import com.simibubi.create.content.kinetics.steamEngine.SteamEngineBlock;
import com.simibubi.create.content.kinetics.steamEngine.SteamEngineBlockEntity;
import com.simibubi.create.content.kinetics.steamEngine.SteamEngineRenderer;
import com.simibubi.create.content.kinetics.transmission.sequencer.SequencedGearshiftBlockEntity;
import com.simibubi.create.content.kinetics.transmission.sequencer.SequencedGearshiftScreen;
import com.simibubi.create.content.logistics.AddressEditBoxHelper;
import com.simibubi.create.content.logistics.box.PackageDestroyPacket;
import com.simibubi.create.content.logistics.depot.EjectorTargetHandler;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelConnection;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelConnectionHandler;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelEffectPacket;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelScreen;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelSlotPositioning;
import com.simibubi.create.content.logistics.factoryBoard.PanelSlot;
import com.simibubi.create.content.logistics.factoryBoard.ServerFactoryPanelBehaviour;
import com.simibubi.create.content.logistics.funnel.FunnelBlockEntity;
import com.simibubi.create.content.logistics.funnel.FunnelFlapPacket;
import com.simibubi.create.content.logistics.packagePort.PackagePortTargetSelectionHandler;
import com.simibubi.create.content.logistics.packagerLink.PackagerLinkBlockEntity;
import com.simibubi.create.content.logistics.packagerLink.WiFiEffectPacket;
import com.simibubi.create.content.logistics.redstoneRequester.RedstoneRequesterBlockEntity;
import com.simibubi.create.content.logistics.redstoneRequester.RedstoneRequesterEffectPacket;
import com.simibubi.create.content.logistics.stockTicker.LogisticalStockResponsePacket;
import com.simibubi.create.content.logistics.stockTicker.StockTickerBlockEntity;
import com.simibubi.create.content.logistics.tableCloth.ShopUpdatePacket;
import com.simibubi.create.content.logistics.tableCloth.TableClothBlockEntity;
import com.simibubi.create.content.logistics.tunnel.BeltTunnelBlockEntity;
import com.simibubi.create.content.logistics.tunnel.TunnelFlapPacket;
import com.simibubi.create.content.processing.basin.BasinBlock;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerMovementRenderBehaviour;
import com.simibubi.create.content.processing.burner.BlazeBurnerRenderer;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlockEntity;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkScreen;
import com.simibubi.create.content.redstone.link.controller.LecternControllerBlockEntity;
import com.simibubi.create.content.redstone.link.controller.LinkedControllerClientHandler;
import com.simibubi.create.content.redstone.thresholdSwitch.ThresholdSwitchBlockEntity;
import com.simibubi.create.content.redstone.thresholdSwitch.ThresholdSwitchScreen;
import com.simibubi.create.content.schematics.client.SchematicEditScreen;
import com.simibubi.create.content.trains.GlobalRailwayManager;
import com.simibubi.create.content.trains.TrainHUD;
import com.simibubi.create.content.trains.entity.AddTrainPacket;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.content.trains.entity.RemoveTrainPacket;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.entity.TrainIconType;
import com.simibubi.create.content.trains.entity.TrainPromptPacket;
import com.simibubi.create.content.trains.graph.EdgeData;
import com.simibubi.create.content.trains.graph.EdgePointType;
import com.simibubi.create.content.trains.graph.TrackEdge;
import com.simibubi.create.content.trains.graph.TrackGraph;
import com.simibubi.create.content.trains.graph.TrackGraphRequestPacket;
import com.simibubi.create.content.trains.graph.TrackGraphRollCallPacket;
import com.simibubi.create.content.trains.graph.TrackGraphSyncPacket;
import com.simibubi.create.content.trains.graph.TrackNode;
import com.simibubi.create.content.trains.graph.TrackNodeLocation;
import com.simibubi.create.content.trains.signal.SignalEdgeGroup;
import com.simibubi.create.content.trains.signal.SignalEdgeGroupPacket;
import com.simibubi.create.content.trains.signal.TrackEdgePoint;
import com.simibubi.create.content.trains.station.AssemblyScreen;
import com.simibubi.create.content.trains.station.GlobalStation;
import com.simibubi.create.content.trains.station.StationBlock;
import com.simibubi.create.content.trains.station.StationBlockEntity;
import com.simibubi.create.content.trains.station.StationScreen;
import com.simibubi.create.content.trains.track.BezierConnection;
import com.simibubi.create.content.trains.track.TrackBlockEntity;
import com.simibubi.create.content.trains.track.TrackBlockOutline;
import com.simibubi.create.content.trains.track.TrackMaterial;
import com.simibubi.create.foundation.blockEntity.RemoveBlockEntityPacket;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.SyncedBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import com.simibubi.create.foundation.render.PlayerSkyhookRenderer;
import com.simibubi.create.foundation.utility.CreateLang;
import com.simibubi.create.foundation.utility.DyeHelper;
import com.simibubi.create.foundation.utility.ServerSpeedProviderClient;
import com.simibubi.create.infrastructure.command.HighlightPacket;
import com.simibubi.create.infrastructure.config.AllConfigsClient;
import com.simibubi.create.infrastructure.debugInfo.DebugInformation;
import com.simibubi.create.infrastructure.debugInfo.ServerDebugInfoPacket;
import com.simibubi.create.infrastructure.debugInfo.element.DebugInfoSection;
import com.simibubi.create.infrastructure.fluids.FluidStack;
import com.simibubi.create.infrastructure.fluids.FluidUnits;
import com.simibubi.create.infrastructure.packet.s2c.ArmPlacementRequestPacket;
import com.simibubi.create.infrastructure.packet.s2c.BlueprintPreviewPacket;
import com.simibubi.create.infrastructure.packet.s2c.EjectorPlacementRequestPacket;
import com.simibubi.create.infrastructure.packet.s2c.HonkReturnPacket;
import com.simibubi.create.infrastructure.packet.s2c.OpenScreenPacket;
import com.simibubi.create.infrastructure.packet.s2c.PackagePortPlacementRequestPacket;
import com.simibubi.create.infrastructure.packet.s2c.ServerSpeedPacket;
import com.simibubi.create.infrastructure.packet.s2c.TrainEditReturnPacket;
import com.simibubi.create.infrastructure.packet.s2c.TrainHUDControlUpdatePacket;

import dev.engine_room.flywheel.api.backend.Backend;
import dev.engine_room.flywheel.api.backend.BackendManager;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import dev.engine_room.flywheel.impl.Flywheel;
import dev.engine_room.flywheel.lib.visualization.VisualizationHelper;
import io.netty.buffer.Unpooled;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.data.Couple;
import net.createmod.catnip.data.Pair;
import net.createmod.catnip.gui.ScreenOpener;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.math.VecHelper;
import net.createmod.catnip.outliner.Outliner;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;

public class AllHandleClient extends AllClientHandle {

	public static void register() {
		INSTANCE = new AllHandleClient();
	}

	@Override
	public boolean isClient() {
		return true;
	}

	@Override
	public boolean shiftDown() {
		return AllKeys.shiftDown();
	}

	public static void onSymmetryEffect(SymmetryEffectPacket packet) {
		Minecraft mc = Minecraft.getInstance();
		BlockPos mirror = packet.mirror();
		if (mc.player.position().distanceTo(Vec3.atLowerCornerOf(mirror)) > 100) {
			return;
		}
		for (BlockPos to : packet.positions()) {
			SymmetryHandlerClient.drawEffect(mc, mirror, to);
		}
	}

	public static void onLogisticalStockResponse(LogisticalStockResponsePacket packet) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level.getBlockEntity(packet.pos()) instanceof StockTickerBlockEntity stbe) {
			stbe.receiveStockPacket(packet.items(), packet.lastPacket());
		}
	}

	public static void onTrainEditReturn(TrainEditReturnPacket packet) {
		Train train = CreateClient.RAILWAYS.trains.get(packet.id());
		if (train == null) {
			return;
		}
		if (!packet.name().isBlank()) {
			train.name = Component.literal(packet.name());
		}
		train.icon = TrainIconType.byId(packet.iconType());
		train.mapColorIndex = packet.mapColor();
	}

	public static void onTrainMapSync(TrainMapSyncPacket packet) {
		TrainMapSyncClient.receive(packet);
	}

	public static void onTrainHUDControlUpdate(TrainHUDControlUpdatePacket packet) {
		Train train = CreateClient.RAILWAYS.trains.get(packet.trainId());
		if (train == null) {
			return;
		}

		if (packet.throttle() != null) {
			train.throttle = packet.throttle();
		}

		train.speed = packet.speed();
		train.fuelTicks = packet.fuelTicks();
	}

	public static void onTrainHonkReturn(HonkReturnPacket packet) {
		Train train = CreateClient.RAILWAYS.trains.get(packet.trainId());
		if (train == null) {
			return;
		}

		if (packet.isHonk()) {
			train.honkTicks = train.honkTicks == 0 ? 20 : 13;
		} else {
			train.honkTicks = train.honkTicks > 5 ? 6 : 0;
		}
	}

	public static void onElevatorFloorList(ElevatorFloorListPacket packet) {
		Minecraft mc = Minecraft.getInstance();
		Entity entityByID = mc.level.getEntity(packet.entityId());
		if (!(entityByID instanceof AbstractContraptionEntity ace)) {
			return;
		}
		if (!(ace.getContraption() instanceof ElevatorContraption ec)) {
			return;
		}

		ec.namesList = packet.floors();
		ec.syncControlDisplays();
	}

	public static void onContraptionColliderLock(ContraptionColliderLockPacket packet) {
		ContraptionColliderClient.lockPacketReceived(packet.contraption(), packet.sender(), packet.offset());
	}

	public static void onWiFiEffect(WiFiEffectPacket packet) {
		Minecraft mc = Minecraft.getInstance();
		BlockEntity blockEntity = mc.level.getBlockEntity(packet.pos());
		if (blockEntity instanceof PackagerLinkBlockEntity plbe) {
			plbe.playEffect();
		}
		if (blockEntity instanceof StockTickerBlockEntity plbe) {
			plbe.playEffect();
		}
	}

	public static void onControlsStopControlling() {
		ControlsHandler.stopControlling(Minecraft.getInstance());
	}

	public static void onServerSpeed(ServerSpeedPacket packet) {
		if (!ServerSpeedProviderClient.initialized) {
			ServerSpeedProviderClient.initialized = true;
			ServerSpeedProviderClient.clientTimer = 0;
			return;
		}
		float target = (float) packet.speed() / Math.max(ServerSpeedProviderClient.clientTimer, 1);
		ServerSpeedProviderClient.modifier.chase(Math.min(target, 1), 0.25, LerpedFloat.Chaser.EXP);
		ServerSpeedProviderClient.clientTimer = -1;
	}

	private static <T extends ShootableGadgetRenderHandler> void onShootGadget(
		@Nullable Entity renderViewEntity,
		Vec3 location,
		InteractionHand hand,
		boolean self,
		T handler,
		Consumer<T> handleAdditional
	) {
		if (renderViewEntity == null) {
			return;
		}
		if (renderViewEntity.position().distanceTo(location) > 100) {
			return;
		}

		handleAdditional.accept(handler);
		if (self) {
			handler.shoot(hand, location);
		} else {
			handler.playSound(hand, location);
		}
	}

	public static void onZapperBeam(ZapperBeamPacket packet) {
		Minecraft mc = Minecraft.getInstance();
		onShootGadget(
			mc.getCameraEntity(),
			packet.location(),
			packet.hand(),
			packet.self(),
			CreateClient.ZAPPER_RENDER_HANDLER,
			handler -> {
				handler.addBeam(mc, new LaserBeam(packet.location(), packet.target()));
			}
		);
	}

	public static void onPotatoCannon(PotatoCannonPacket packet) {
		Minecraft mc = Minecraft.getInstance();
		onShootGadget(
			mc.getCameraEntity(),
			packet.location(),
			packet.hand(),
			packet.self(),
			CreateClient.POTATO_CANNON_RENDER_HANDLER,
			handler -> {
				handler.beforeShoot(packet.pitch(), packet.location(), packet.motion(), packet.item());
			}
		);
	}

	public static void onContraptionStall(ContraptionStallPacket packet) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level.getEntity(packet.entityId()) instanceof AbstractContraptionEntity ce) {
			ce.handleStallInformation(packet.x(), packet.y(), packet.z(), packet.angle());
		}
	}

	public static void onContraptionDisassembly(ContraptionDisassemblyPacket packet) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level.getEntity(packet.entityId()) instanceof AbstractContraptionEntity ce) {
			ce.moveCollidedEntitiesOnDisassembly(packet.transform());
		}
	}

	public static void onContraptionBlockChanged(ContraptionBlockChangedPacket packet) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level.getEntity(packet.entityId()) instanceof AbstractContraptionEntity ce) {
			Contraption contraption = ce.getContraption();
			if (contraption == null) {
				return;
			}
			Map<BlockPos, StructureTemplate.StructureBlockInfo> blocks = contraption.getBlocks();
			BlockPos localPos = packet.localPos();
			if (!blocks.containsKey(localPos)) {
				return;
			}
			StructureTemplate.StructureBlockInfo info = blocks.get(localPos);
			BlockState newState = packet.newState();
			blocks.put(localPos, new StructureTemplate.StructureBlockInfo(info.pos(), newState, info.nbt()));
			if (info.state() != newState && !(newState.getBlock() instanceof SlidingDoorBlock)) {
				ClientContraption.resetClientContraption(contraption);
			}
			contraption.invalidateColliders();
		}
	}

	public static void onGlueEffect(GlueEffectPacket packet) {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (!player.blockPosition().closerThan(packet.pos(), 100)) {
			return;
		}
		SuperGlueSelectionHandler.spawnParticles(player.level(), packet.pos(), packet.direction(), packet.fullBlock());
	}

	public static void onContraptionSeatMapping(ContraptionSeatMappingPacket packet) {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		Entity entityByID = player.level().getEntity(packet.entityId());
		if (!(entityByID instanceof AbstractContraptionEntity contraptionEntity)) {
			return;
		}

		if (packet.dismountedId() == player.getId()) {
			Vec3 transformedVector = contraptionEntity.getPassengerPosition(player, 1);
			if (transformedVector != null) {
				AllSynchedDatas.CONTRAPTION_DISMOUNT_LOCATION.set(player, Optional.of(transformedVector));
			}
		}

		contraptionEntity.getContraption().setSeatMapping(packet.mapping());
	}

	public static void onLimbSwingUpdate(LimbSwingUpdatePacket packet) {
		Minecraft mc = Minecraft.getInstance();
		ClientLevel world = mc.level;
		Entity entity = world.getEntity(packet.entityId());
		if (!(entity instanceof Player player)) {
			return;
		}
		AllSynchedDatas.LAST_OVERRIDE_LIMB_SWING_UPDATE.set(player, 0);
		AllSynchedDatas.OVERRIDE_LIMB_SWING.set(player, packet.limbSwing());
		Vec3 position = packet.position();
		player.moveOrInterpolateTo(position, player.getYRot(), player.getXRot());
	}

	public static void onFluidSplash(FluidSplashPacket packet) {
		Minecraft mc = Minecraft.getInstance();
		BlockPos pos = packet.pos();
		if (mc.player.position().distanceTo(new Vec3(pos.getX(), pos.getY(), pos.getZ())) > 100) {
			return;
		}
		FluidFX.splash(mc.level, pos, packet.fluid());
	}

	public static void onMountedStorageSync(MountedStorageSyncPacket packet) {
		Minecraft mc = Minecraft.getInstance();
		Entity entity = mc.level.getEntity(packet.contraptionId());
		if (!(entity instanceof AbstractContraptionEntity contraption)) {
			return;
		}

		contraption.getContraption().getStorage().handleSync(packet, contraption);
	}

	public static void onGantryContraptionUpdate(GantryContraptionUpdatePacket packet) {
		Minecraft mc = Minecraft.getInstance();
		Entity entity = mc.level.getEntity(packet.entityID());
		if (!(entity instanceof GantryContraptionEntity ce)) {
			return;
		}
		ce.axisMotion = packet.motion();
		ce.clientOffsetDiff = packet.coord() - ce.getAxisCoord();
		ce.sequencedOffsetLimit = packet.sequenceLimit();
	}

	public static void onHighlight(HighlightPacket packet) {
		Minecraft mc = Minecraft.getInstance();
		if (!mc.level.isLoaded(packet.pos())) {
			return;
		}

		Outliner.getInstance().showAABB("highlightCommand", Shapes.block().bounds().move(packet.pos()), 200)
			.lineWidth(1 / 32.0f).colored(0xEeEeEe)
			.withFaceTexture(AllSpecialTextures.SELECTION);
	}

	public static void onTunnelFlap(TunnelFlapPacket packet) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level.getBlockEntity(packet.pos()) instanceof BeltTunnelBlockEntity blockEntity) {
			packet.flaps().forEach(flap -> {
				blockEntity.flap(flap.getFirst(), flap.getSecond());
			});
		}
	}

	public static void onFunnelFlap(FunnelFlapPacket packet) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level.getBlockEntity(packet.pos()) instanceof FunnelBlockEntity blockEntity) {
			blockEntity.flap(packet.inwards());
		}
	}

	public static void onSoulPulseEffect(SoulPulseEffectPacket packet) {
		CreateClient.SOUL_PULSE_EFFECT_HANDLER.addPulse(new SoulPulseEffect(
			packet.pos(),
			packet.distance(),
			packet.canOverlap()
		));
	}

	public static void onSignalEdgeGroup(SignalEdgeGroupPacket packet) {
		Map<UUID, SignalEdgeGroup> signalEdgeGroups = CreateClient.RAILWAYS.signalEdgeGroups;
		List<UUID> ids = packet.ids();
		for (int i = 0; i < ids.size(); i++) {
			UUID id = ids.get(i);
			if (!packet.add()) {
				signalEdgeGroups.remove(id);
				continue;
			}

			SignalEdgeGroup group = new SignalEdgeGroup(id);
			signalEdgeGroups.put(id, group);
			if (i < packet.colors().size()) {
				group.color = packet.colors().get(i);
			}
		}
	}

	public static void onRemoveTrain(RemoveTrainPacket packet) {
		CreateClient.RAILWAYS.trains.remove(packet.id());
	}

	public static void onRemoveBlockEntity(RemoveBlockEntityPacket packet) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level.getBlockEntity(packet.pos()) instanceof SyncedBlockEntity be) {
			if (!be.hasLevel()) {
				be.setRemoved();
				return;
			}

			be.getLevel().removeBlockEntity(packet.pos());
		}
	}

	public static void onTrainPrompt(TrainPromptPacket packet) {
		TrainHUD.currentPrompt = packet.text();
		TrainHUD.currentPromptShadow = packet.shadow();
		TrainHUD.promptKeepAlive = 30;
	}

	public static void onContraptionRelocation(ContraptionRelocationPacket packet) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level.getEntity(packet.entityId()) instanceof OrientedContraptionEntity oce) {
			oce.nonDamageTicks = 10;
		}
	}

	public static void onTrackGraphRollCall(TrackGraphRollCallPacket packet) {
		Minecraft mc = Minecraft.getInstance();
		GlobalRailwayManager manager = CreateClient.RAILWAYS;
		Set<UUID> unusedIds = new HashSet<>(manager.trackNetworks.keySet());
		List<Integer> failedIds = new ArrayList<>();
		Map<Integer, UUID> idByNetId = new HashMap<>();
		manager.trackNetworks.forEach((uuid, g) -> idByNetId.put(g.netId, uuid));

		for (TrackGraphRollCallPacket.Entry entry : packet.entries()) {
			UUID uuid = idByNetId.get(entry.netId());
			if (uuid == null) {
				failedIds.add(entry.netId());
				continue;
			}
			unusedIds.remove(uuid);
			TrackGraph trackGraph = manager.trackNetworks.get(uuid);
			if (trackGraph.getChecksum() == entry.checksum()) {
				continue;
			}
			LOGGER.warn("Track network: {} failed its checksum; Requesting refresh", uuid.toString().substring(0, 6));
			failedIds.add(entry.netId());
		}

		for (Integer failed : failedIds) {
			CatnipServices.NETWORK.sendToServer(new TrackGraphRequestPacket(failed));
		}
		for (UUID unused : unusedIds) {
			manager.trackNetworks.remove(unused);
		}
	}

	public static void onArmPlacementRequest(ArmPlacementRequestPacket packet) {
		Minecraft mc = Minecraft.getInstance();
		ArmInteractionPointHandler.flushSettings(mc.player, packet.pos());
	}

	public static void onEjectorPlacementRequest(EjectorPlacementRequestPacket packet) {
		EjectorTargetHandler.flushSettings(packet.pos());
	}

	public static void onPackagePortPlacementRequest(PackagePortPlacementRequestPacket packet) {
		Minecraft mc = Minecraft.getInstance();
		PackagePortTargetSelectionHandler.flushSettings(mc.player, packet.pos());
	}

	public static void onContraptionDisableActor(ContraptionDisableActorPacket packet) {
		Minecraft mc = Minecraft.getInstance();
		Entity entityByID = mc.level.getEntity(packet.entityId());
		if (!(entityByID instanceof AbstractContraptionEntity ace)) {
			return;
		}

		Contraption contraption = ace.getContraption();
		List<ItemStack> disabledActors = contraption.getDisabledActors();
		ItemStack filter = packet.filter();
		if (filter.isEmpty()) {
			disabledActors.clear();
		}

		if (!packet.enable()) {
			disabledActors.add(filter);
			contraption.setActorsActive(filter, false);
			return;
		}

		disabledActors.removeIf(next -> ContraptionControlsMovement.isSameFilter(next, filter) || next.isEmpty());

		contraption.setActorsActive(filter, true);
	}

	public static void onAttachedComputer(AttachedComputerPacket packet) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level.getBlockEntity(packet.pos()) instanceof SmartBlockEntity be) {
			AbstractComputerBehaviour computer = be.getBehaviour(AbstractComputerBehaviour.TYPE);
			if (computer != null) {
				computer.setHasAttachedComputer(packet.hasAttachedComputer());
			}
		}
	}

	public static void onServerDebugInfo(ServerDebugInfoPacket packet) {
		Minecraft mc = Minecraft.getInstance();
		StringBuilder output = new StringBuilder();
		List<DebugInfoSection> clientInfo = DebugInformation.getClientInfo();

		ServerDebugInfoPacket.printInfo("Client", mc.player, clientInfo, output);
		output.append("\n\n");
		output.append(packet.serverInfo());

		String text = output.toString();
		mc.keyboardHandler.setClipboard(text);
		mc.player.sendSystemMessage(Component.translatable("create.command.debuginfo.saved_to_clipboard")
			.withColor(DyeHelper.getDyeColors(DyeColor.LIME).getFirst()));
	}

	public static void onPackageDestroy(PackageDestroyPacket packet) {
		Minecraft mc = Minecraft.getInstance();
		ClientLevel world = mc.level;
		Vec3 motion = VecHelper.offsetRandomly(Vec3.ZERO, world.getRandom(), 0.125f);
		Vec3 pos = packet.location().add(motion.scale(4));
		world.addParticle(
			new ItemParticleOption(ParticleTypes.ITEM, ItemStackTemplate.fromNonEmptyStack(packet.box())),
			pos.x,
			pos.y,
			pos.z,
			motion.x,
			motion.y,
			motion.z
		);
	}

	public static void onFactoryPanelEffect(FactoryPanelEffectPacket packet) {
		Minecraft mc = Minecraft.getInstance();
		ClientLevel world = mc.level;
		BlockState blockState = world.getBlockState(packet.fromPos().pos());
		if (!AllBlocks.FACTORY_GAUGE.has(blockState)) {
			return;
		}
		ServerFactoryPanelBehaviour panelBehaviour = ServerFactoryPanelBehaviour.at(world, packet.toPos());
		if (panelBehaviour != null) {
			panelBehaviour.bulb.setValue(1);
			FactoryPanelConnection connection = panelBehaviour.targetedBy.get(packet.fromPos());
			if (connection != null) {
				connection.success = packet.success();
			}
		}
	}

	public static void onRedstoneRequesterEffect(RedstoneRequesterEffectPacket packet) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level.getBlockEntity(packet.pos()) instanceof RedstoneRequesterBlockEntity plbe) {
			plbe.playEffect(packet.success());
		}
	}

	public static void onClientboundChainConveyorRiding(ClientboundChainConveyorRidingPacket packet) {
		PlayerSkyhookRenderer.updatePlayerList(packet.uuids());
	}

	public static void onShopUpdate(ShopUpdatePacket packet) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level.getBlockEntity(packet.pos()) instanceof TableClothBlockEntity blockEntity) {
			if (!blockEntity.hasLevel()) {
				return;
			}

			blockEntity.invalidateItemsForRender();
		}
	}

	public static void onTrackGraphSync(TrackGraphSyncPacket packet) {
		GlobalRailwayManager manager = CreateClient.RAILWAYS;
		TrackGraph graph = manager.getOrCreateGraph(packet.graphId, packet.netId);
		manager.version++;

		if (packet.packetDeletesGraph) {
			manager.removeGraph(graph);
			return;
		}

		if (packet.fullWipe) {
			manager.removeGraph(graph);
			graph = CreateClient.RAILWAYS.sided(null).getOrCreateGraph(packet.graphId, packet.netId);
		}

		for (int nodeId : packet.removedNodes) {
			TrackNode node = graph.getNode(nodeId);
			if (node != null) {
				graph.removeNode(null, node.getLocation());
			}
		}

		for (Map.Entry<Integer, Pair<TrackNodeLocation, Vec3>> entry : packet.addedNodes.entrySet()) {
			Integer nodeId = entry.getKey();
			Pair<TrackNodeLocation, Vec3> nodeLocation = entry.getValue();
			graph.loadNode(nodeLocation.getFirst(), nodeId, nodeLocation.getSecond());
		}

		for (Pair<Pair<Couple<Integer>, TrackMaterial>, BezierConnection> pair : packet.addedEdges) {
			Couple<@Nullable TrackNode> nodes = pair.getFirst().getFirst().map(graph::getNode);
			TrackNode node1 = nodes.getFirst();
			TrackNode node2 = nodes.getSecond();
			if (node1 != null && node2 != null) {
				graph.putConnection(
					node1,
					node2,
					new TrackEdge(node1, node2, pair.getSecond(), pair.getFirst().getSecond())
				);
			}
		}

		for (TrackEdgePoint edgePoint : packet.addedEdgePoints) {
			graph.edgePoints.put(edgePoint.getType(), edgePoint);
		}

		for (UUID uuid : packet.removedEdgePoints) {
			for (EdgePointType<?> type : EdgePointType.TYPES.values()) {
				graph.edgePoints.remove(type, uuid);
			}
		}

		handleEdgeData(packet.updatedEdgeData, graph);

		if (!packet.splitSubGraphs.isEmpty()) {
			graph.findDisconnectedGraphs(null, packet.splitSubGraphs).forEach(manager::putGraph);
		}
	}

	private static void handleEdgeData(Map<Couple<Integer>, Pair<Integer, List<UUID>>> updatedEdgeData, TrackGraph graph) {
		for (Map.Entry<Couple<Integer>, Pair<Integer, List<UUID>>> entry : updatedEdgeData.entrySet()) {
			List<UUID> idList = entry.getValue().getSecond();
			int groupType = entry.getValue().getFirst();

			Couple<@Nullable TrackNode> nodes = entry.getKey().map(graph::getNode);
			if (nodes.either(Objects::isNull)) {
				continue;
			}
			TrackEdge edge = graph.getConnectionsFrom(nodes.getFirst()).get(nodes.getSecond());
			if (edge == null) {
				continue;
			}

			EdgeData edgeData = new EdgeData(edge);
			if (groupType == TrackGraphSyncPacket.NULL_GROUP) {
				edgeData.setSingleSignalGroup(null, null, null);
			} else if (groupType == TrackGraphSyncPacket.PASSIVE_GROUP) {
				edgeData.setSingleSignalGroup(null, null, EdgeData.passiveGroup);
			} else {
				edgeData.setSingleSignalGroup(null, null, idList.getFirst());
			}

			List<TrackEdgePoint> points = edgeData.getPoints();
			edge.edgeData = edgeData;

			for (int i = groupType == TrackGraphSyncPacket.GROUP ? 1 : 0; i < idList.size(); i++) {
				UUID uuid = idList.get(i);
				for (EdgePointType<?> type : EdgePointType.TYPES.values()) {
					TrackEdgePoint point = graph.edgePoints.get(type, uuid);
					if (point == null) {
						continue;
					}
					points.add(point);
					break;
				}
			}
		}
	}

	public static void onAddTrain(AddTrainPacket packet) {
		Train train = packet.train();
		CreateClient.RAILWAYS.trains.put(train.id, train);
	}

	public static void onOpenScreen(OpenScreenPacket packet) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.getConnection() instanceof ClientPacketListener handler) {
			RegistryFriendlyByteBuf extraData = new RegistryFriendlyByteBuf(
				Unpooled.wrappedBuffer(packet.data()),
				handler.registryAccess()
			);
			AllMenuScreens.open(mc, packet.menu(), packet.id(), packet.name(), extraData);
			extraData.release();
		}
	}

	public static void onBlueprintPreview(BlueprintPreviewPacket packet) {
		BlueprintOverlayRenderer.updatePreview(packet.available(), packet.missing(), packet.result());
	}

	@Override
	public void buildDebugInfo() {
		DebugInfoSection.builder("Graphics").put("Flywheel Version", DebugInformation.getVersionOfMod(Flywheel.MOD_ID))
			.put("Flywheel Backend", () -> Backend.REGISTRY.getIdOrThrow(BackendManager.currentBackend()).toString())
			.put("Graphics Backend", () -> RenderSystem.getDevice().getDeviceInfo().backendName())
			.put("Graphics Device", () -> RenderSystem.getDevice().getDeviceInfo().name())
			.put("Graphics Driver", () -> RenderSystem.getDevice().getDeviceInfo().driverInfo()).put(
				"Transparency",
				() -> Minecraft.getInstance().options.improvedTransparency().get() ? "shader" : "regular"
			).buildTo(DebugInformation::registerClientInfo);
	}

	@Override
	@Nullable
	public Player getPlayer() {
		return Minecraft.getInstance().player;
	}

	@Override
	public void queueUpdate(BlockEntity entity) {
		VisualizationHelper.queueUpdate(entity);
	}

	@Override
	public void addAirFlowParticle(Level world, BlockPos airCurrentPos, double x, double y, double z) {
		if (world.getRandom().nextFloat() < AllConfigsClient.client().fanParticleDensity.get()) {
			world.addParticle(new AirFlowParticleData(airCurrentPos), x, y, z, 0, 0, 0);
		}
	}

	@Override
	public void enableClientPlayerSound(Entity entity, float clamp) {
		AirCurrentClient.enableClientPlayerSound(entity, clamp);
	}

	@Override
	public void showWaterBounds(Axis axis, BlockPlaceContext context) {
		BlockPos pos = context.getClickedPos();
		Vec3 contract = Vec3.atLowerCornerOf(Direction.get(AxisDirection.POSITIVE, axis).getUnitVec3i());
		Outliner.getInstance()
			.showAABB(Pair.of("waterwheel", pos), new AABB(pos).inflate(1).deflate(contract.x, contract.y, contract.z))
			.colored(0xFF_ff5d6c);
		CreateLang.translate("large_water_wheel.not_enough_space").color(0xFF_ff5d6c).sendStatus(context.getPlayer());
	}

	@Override
	public float getServerSpeed() {
		return ServerSpeedProviderClient.get();
	}

	@Override
	public void resetClientContraption(Contraption contraption) {
		ClientContraption.resetClientContraption(contraption);
	}

	@Override
	public void invalidateClientContraptionChildren(Contraption contraption) {
		ClientContraption.invalidateClientContraptionChildren(contraption);
	}

	@Override
	@Nullable
	public BlockEntity getBlockEntityClientSide(Contraption contraption, BlockPos localPos) {
		return ClientContraption.getBlockEntityClientSide(contraption, localPos);
	}

	@Override
	public void spawnPipeParticles(
		Level world,
		BlockPos pos,
		PipeConnection.Flow flow,
		boolean openEnd,
		Direction side,
		int amount
	) {
		Minecraft mc = Minecraft.getInstance();
		if (world == mc.level) {
			if (isRenderEntityWithoutDistance(mc, pos)) {
				return;
			}
		}
		if (openEnd) {
			spawnPouringLiquid(world, pos, flow, side, amount);
		} else if (world.getRandom().nextFloat() < PipeConnection.IDLE_PARTICLE_SPAWN_CHANCE) {
			spawnRimParticles(world, pos, flow.fluid, side, amount);
		}
	}

	private static boolean isRenderEntityWithoutDistance(Minecraft mc, BlockPos pos) {
		Entity renderViewEntity = mc.getCameraEntity();
		if (renderViewEntity == null) {
			return true;
		}
		Vec3 center = VecHelper.getCenterOf(pos);
		return renderViewEntity.position().distanceTo(center) > PipeConnection.MAX_PARTICLE_RENDER_DISTANCE;
	}

	private static void spawnRimParticles(Level world, BlockPos pos, FluidStack fluid, Direction side, int amount) {
		ParticleOptions particle = FluidFX.getDrippingParticle(fluid);
		FluidFX.spawnRimParticles(world, pos, side, amount, particle, PipeConnection.RIM_RADIUS);
	}

	private static void spawnPouringLiquid(
		Level world,
		BlockPos pos,
		PipeConnection.Flow flow,
		Direction side,
		int amount
	) {
		ParticleOptions particle = FluidFX.getFluidParticle(flow.fluid);
		Vec3 directionVec = Vec3.atLowerCornerOf(side.getUnitVec3i());
		FluidFX.spawnPouringLiquid(world, pos, amount, particle, PipeConnection.RIM_RADIUS, directionVec, flow.inbound);
	}

	@Override
	public void spawnSteamEngineParticles(SteamEngineBlockEntity be) {
		Float targetAngle = SteamEngineRenderer.getTargetAngle(be);
		PoweredShaftBlockEntity ste = be.target.get();
		if (ste == null) {
			return;
		}
		if (!ste.isPoweredBy(be.getBlockPos()) || ste.engineEfficiency == 0) {
			return;
		}
		if (targetAngle == null) {
			return;
		}

		float angle = AngleHelper.deg(targetAngle);
		angle += angle < 0 ? -180 + 75 : 360 - 75;
		angle %= 360;

		PoweredShaftBlockEntity shaft = be.getShaft();
		if (shaft == null || shaft.getSpeed() == 0) {
			return;
		}

		if (angle >= 0 && !(be.prevAngle > 180 && angle < 180)) {
			be.prevAngle = angle;
			return;
		}
		if (angle < 0 && !(be.prevAngle < -180 && angle > -180)) {
			be.prevAngle = angle;
			return;
		}

		FluidTankBlockEntity sourceBE = be.source.get();
		if (sourceBE != null) {
			FluidTankBlockEntity controller = sourceBE.getControllerBE();
			if (controller != null && controller.boiler != null) {
				controller.boiler.queueSoundOnSide(be.getBlockPos(), SteamEngineBlock.getFacing(be.getBlockState()));
			}
		}

		Direction facing = SteamEngineBlock.getFacing(be.getBlockState());

		Level world = be.getLevel();
		Vec3 offset = VecHelper.rotate(
			new Vec3(0, 0, 1).add(VecHelper.offsetRandomly(Vec3.ZERO, world.getRandom(), 1)
				.multiply(1, 1, 0).normalize().scale(0.5f)), AngleHelper.verticalAngle(facing), Axis.X
		);
		offset = VecHelper.rotate(offset, AngleHelper.horizontalAngle(facing), Axis.Y);
		Vec3 v = offset.scale(0.5f).add(Vec3.atCenterOf(be.getBlockPos()));
		Vec3 m = offset.subtract(Vec3.atLowerCornerOf(facing.getUnitVec3i()).scale(0.75f));
		world.addParticle(AllParticleTypes.STEAM_JET, v.x, v.y, v.z, m.x, m.y, m.z);

		be.prevAngle = angle;
	}

	@Override
	public void spawnSuperGlueParticles(Level world, BlockPos pos, Direction direction, boolean fullBlock) {
		SuperGlueSelectionHandler.spawnParticles(world, pos, direction, fullBlock);
	}

	@Override
	public void tickBlazeBurnerAnimation(BlazeBurnerBlockEntity be) {
		if (!VisualizationManager.supportsVisualization(be.getLevel())) {
			BlazeBurnerRenderer.tickAnimation(be);
		}
	}

	@Override
	public void createBasinFluidParticles(Level world, BasinBlockEntity blockEntity) {
		RandomSource r = world.getRandom();

		if (!blockEntity.visualizedOutputFluids.isEmpty()) {
			createBasinOutputFluidParticles(world, blockEntity, r);
		}

		if (!blockEntity.areFluidsMoving && r.nextFloat() > 1 / 8.0f) {
			return;
		}

		int segments = 0;
		for (SmartFluidTankBehaviour behaviour : blockEntity.getTanks()) {
			if (behaviour == null) {
				continue;
			}
			for (SmartFluidTankBehaviour.TankSegment tankSegment : behaviour.getTanks()) {
				if (!tankSegment.isEmpty(0)) {
					segments++;
				}
			}
		}
		if (segments < 2) {
			return;
		}

		float totalUnits = blockEntity.getTotalFluidUnits(0);
		if (totalUnits == 0) {
			return;
		}
		float fluidLevel = Math.clamp(totalUnits / (2 * FluidUnits.BUCKET), 0, 1);
		float rim = 2 / 16.0f;
		float space = 12 / 16.0f;
		BlockPos pos = blockEntity.getBlockPos();
		float surface = pos.getY() + rim + space * fluidLevel + 1 / 32.0f;

		if (blockEntity.areFluidsMoving) {
			createBasinMovingFluidParticles(world, blockEntity, surface, segments);
			return;
		}

		for (SmartFluidTankBehaviour behaviour : blockEntity.getTanks()) {
			if (behaviour == null) {
				continue;
			}
			for (SmartFluidTankBehaviour.TankSegment tankSegment : behaviour.getTanks()) {
				if (tankSegment.isEmpty(0)) {
					continue;
				}
				float x = pos.getX() + rim + space * r.nextFloat();
				float z = pos.getZ() + rim + space * r.nextFloat();
				FluidStack stack = tankSegment.getRenderedFluid();
				world.addAlwaysVisibleParticle(
					new FluidParticleData(AllParticleTypes.BASIN_FLUID, stack.getFluid(), stack.getComponentChanges()),
					x,
					surface,
					z,
					0,
					0,
					0
				);
			}
		}
	}

	private static void createBasinOutputFluidParticles(Level world, BasinBlockEntity blockEntity, RandomSource r) {
		BlockState blockState = blockEntity.getBlockState();
		if (!(blockState.getBlock() instanceof BasinBlock)) {
			return;
		}
		Direction direction = blockState.getValue(BasinBlock.FACING);
		if (direction == Direction.DOWN) {
			return;
		}
		Vec3 directionVec = Vec3.atLowerCornerOf(direction.getUnitVec3i());
		Vec3 outVec = VecHelper.getCenterOf(blockEntity.getBlockPos())
			.add(directionVec.scale(0.65).subtract(0, 1 / 4.0f, 0));
		Vec3 outMotion = directionVec.scale(1 / 16.0f).add(0, -1 / 16.0f, 0);

		for (int i = 0; i < 2; i++) {
			blockEntity.visualizedOutputFluids.forEach(ia -> {
				FluidStack fluidStack = ia.getValue();
				ParticleOptions fluidParticle = FluidFX.getFluidParticle(fluidStack);
				Vec3 m = VecHelper.offsetRandomly(outMotion, r, 1 / 16.0f);
				world.addAlwaysVisibleParticle(fluidParticle, outVec.x, outVec.y, outVec.z, m.x, m.y, m.z);
			});
		}
	}

	private static void createBasinMovingFluidParticles(
		Level world,
		BasinBlockEntity blockEntity,
		float surface,
		int segments
	) {
		Vec3 pointer = new Vec3(1, 0, 0).scale(1 / 16.0f);
		float interval = 360.0f / segments;
		Vec3 centerOf = VecHelper.getCenterOf(blockEntity.getBlockPos());
		float intervalOffset = AnimationTickHolder.getTicks() * 18 % 360;

		int currentSegment = 0;
		for (SmartFluidTankBehaviour behaviour : blockEntity.getTanks()) {
			if (behaviour == null) {
				continue;
			}
			for (SmartFluidTankBehaviour.TankSegment tankSegment : behaviour.getTanks()) {
				if (tankSegment.isEmpty(0)) {
					continue;
				}
				float angle = interval * (1 + currentSegment) + intervalOffset;
				Vec3 vec = centerOf.add(VecHelper.rotate(pointer, angle, Axis.Y));
				FluidStack stack = tankSegment.getRenderedFluid();
				world.addAlwaysVisibleParticle(
					new FluidParticleData(AllParticleTypes.BASIN_FLUID, stack.getFluid(), stack.getComponentChanges()),
					vec.x(),
					surface,
					vec.z(),
					1,
					0,
					0
				);
				currentSegment++;
			}
		}
	}

	@Override
	public void cartClicked(Player player, AbstractMinecart minecart) {
		CouplingHandlerClient.onCartClicked((LocalPlayer) player, minecart);
	}

	@Override
	public void advertiseToAddressHelper(ClipboardBlockEntity blockEntity) {
		AddressEditBoxHelper.advertiseClipboard(blockEntity);
	}

	@Override
	public void updateClipboardScreen(UUID lastEdit, BlockPos pos, ClipboardContent content) {
		Minecraft mc = Minecraft.getInstance();
		if (!(mc.gui.screen() instanceof ClipboardScreen cs)) {
			return;
		}
		if (mc.player.getUUID().equals(lastEdit)) {
			return;
		}
		if (!pos.equals(cs.targetedBlock)) {
			return;
		}
		cs.reopenWith(content);
	}

	@Override
	public GlobalRailwayManager getGlobalRailwayManager() {
		return CreateClient.RAILWAYS;
	}

	@Override
	public void registerToCurveInteraction(TrackBlockEntity be) {
		TrackBlockOutline.registerToCurveInteraction(be);
	}

	@Override
	public void removeFromCurveInteraction(TrackBlockEntity be) {
		TrackBlockOutline.removeFromCurveInteraction(be);
	}

	@Override
	@SuppressWarnings("unchecked")
	public void invalidateCarriage(CarriageContraptionEntity entity) {
		entity.updateRenderedPortalCutoff();
		AtomicReference<@Nullable ClientContraption> clientContraption = (AtomicReference<ClientContraption>) entity.getContraption().clientContraption;
		ClientContraption maybeNullClientContraption = clientContraption.getAcquire();
		if (maybeNullClientContraption != null) {
			maybeNullClientContraption.invalidateStructure();
			maybeNullClientContraption.invalidateChildren();
		}
	}

	@Override
	public void startControlling(Player player, AbstractContraptionEntity be, BlockPos pos) {
		ControlsHandler.startControlling((LocalPlayer) player, be, pos);
	}

	@Override
	public void tickBlazeBurnerMovement(MovementContext context) {
		BlazeBurnerMovementRenderBehaviour render = AllMovementBehaviours.BLAZE_BURNER.getAttachRender();
		render.tick(context);
	}

	@Override
	public void cannonDontAnimateItem(InteractionHand hand) {
		CreateClient.POTATO_CANNON_RENDER_HANDLER.dontAnimateItem(hand);
	}

	@Override
	public void tryToggleActive(LecternControllerBlockEntity controller) {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		UUID uuid = player.getUUID();
		if (controller.user == null && uuid.equals(controller.prevUser)) {
			LinkedControllerClientHandler.deactivateInLectern(player);
		} else if (controller.prevUser == null && uuid.equals(controller.user)) {
			LinkedControllerClientHandler.activateInLectern(controller.getBlockPos());
		}
	}

	@Override
	public void toggleLinkedControllerBindMode(BlockPos pos) {
		LinkedControllerClientHandler.toggleBindMode(pos);
	}

	@Override
	public void toggleLinkedControllerActive() {
		LinkedControllerClientHandler.toggle();
	}

	@Override
	public void factoryPanelMoveToSlot(SmartBlockEntity be, PanelSlot slot) {
		FactoryPanelBehaviour behaviour = (FactoryPanelBehaviour) be.getBehaviour(FilteringBehaviour.TYPE);
		if (behaviour.getSlotPositioning() instanceof FactoryPanelSlotPositioning fpsp) {
			fpsp.slot = slot;
		}
	}

	@Override
	public boolean factoryPanelClicked(Level world, Player player, ServerFactoryPanelBehaviour behaviour) {
		return FactoryPanelConnectionHandler.panelClicked(world, player, behaviour);
	}

	@Override
	public void zapperDontAnimateItem(InteractionHand hand) {
		CreateClient.ZAPPER_RENDER_HANDLER.dontAnimateItem(hand);
	}

	@Override
	public void openSequencedGearshiftScreen(SequencedGearshiftBlockEntity be) {
		ScreenOpener.open(new SequencedGearshiftScreen(be));
	}

	@Override
	public void openClipboardScreen(Player player, DataComponentMap components, @Nullable BlockPos pos) {
		if (Minecraft.getInstance().player == player) {
			ScreenOpener.open(new ClipboardScreen(player.getInventory().getSelectedSlot(), components, pos));
		}
	}

	@Override
	public void openDisplayLinkScreen(DisplayLinkBlockEntity be, Player player) {
		if (!(player instanceof LocalPlayer)) {
			return;
		}
		if (be.targetOffset.equals(BlockPos.ZERO)) {
			player.sendOverlayMessage(CreateLang.translateDirect("display_link.invalid"));
			return;
		}
		ScreenOpener.open(new DisplayLinkScreen(be));
	}

	@Override
	public void openThresholdSwitchScreen(ThresholdSwitchBlockEntity be, Player player) {
		if (player instanceof LocalPlayer) {
			ScreenOpener.open(new ThresholdSwitchScreen(be));
		}
	}

	@Override
	public void openElevatorContactScreen(ElevatorContactBlockEntity be, Player player) {
		if (player instanceof LocalPlayer) {
			ScreenOpener.open(new ElevatorContactScreen(
				be.getBlockPos(),
				be.shortName,
				be.longName,
				be.doorControls.mode
			));
		}
	}

	@Override
	public void openStationScreen(Level world, BlockPos pos, Player player) {
		if (!(player instanceof LocalPlayer)) {
			return;
		}
		if (world.getBlockEntity(pos) instanceof StationBlockEntity be) {
			GlobalStation station = be.getStation();
			BlockState blockState = be.getBlockState();
			if (station == null || blockState == null) {
				return;
			}
			boolean assembling = blockState.getBlock() == AllBlocks.TRACK_STATION.get() && blockState.getValue(StationBlock.ASSEMBLING);
			ScreenOpener.open(assembling ? new AssemblyScreen(be, station) : new StationScreen(be, station));
		}
	}

	@Override
	public void openFactoryPanelScreen(ServerFactoryPanelBehaviour behaviour, Player player) {
		if (player instanceof LocalPlayer) {
			ScreenOpener.open(new FactoryPanelScreen(behaviour));
		}
	}

	@Override
	public void openSymmetryWandScreen(ItemStack stack, InteractionHand hand) {
		ScreenOpener.open(new SymmetryWandScreen(stack, hand));
	}

	@Override
	public void openSchematicEditScreen() {
		ScreenOpener.open(new SchematicEditScreen());
	}

	@Override
	public void openWorldshaperScreen(ItemStack item, InteractionHand hand) {
		ScreenOpener.open(new WorldshaperScreen(item, hand));
	}
}
