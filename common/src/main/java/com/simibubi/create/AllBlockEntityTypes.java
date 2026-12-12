package com.simibubi.create;

import java.util.Set;

import com.google.common.collect.ImmutableSet;
import com.simibubi.create.content.contraptions.actors.contraptionControls.ContraptionControlsBlockEntity;
import com.simibubi.create.content.contraptions.actors.harvester.HarvesterBlockEntity;
import com.simibubi.create.content.contraptions.actors.psi.PortableFluidInterfaceBlockEntity;
import com.simibubi.create.content.contraptions.actors.psi.PortableItemInterfaceBlockEntity;
import com.simibubi.create.content.contraptions.actors.roller.RollerBlockEntity;
import com.simibubi.create.content.contraptions.bearing.ClockworkBearingBlockEntity;
import com.simibubi.create.content.contraptions.bearing.MechanicalBearingBlockEntity;
import com.simibubi.create.content.contraptions.bearing.WindmillBearingBlockEntity;
import com.simibubi.create.content.contraptions.chassis.ChassisBlockEntity;
import com.simibubi.create.content.contraptions.chassis.StickerBlockEntity;
import com.simibubi.create.content.contraptions.elevator.ElevatorContactBlockEntity;
import com.simibubi.create.content.contraptions.elevator.ElevatorPulleyBlockEntity;
import com.simibubi.create.content.contraptions.gantry.GantryCarriageBlockEntity;
import com.simibubi.create.content.contraptions.mounted.CartAssemblerBlockEntity;
import com.simibubi.create.content.contraptions.piston.MechanicalPistonBlockEntity;
import com.simibubi.create.content.contraptions.pulley.PulleyBlockEntity;
import com.simibubi.create.content.decoration.copycat.CopycatBlockEntity;
import com.simibubi.create.content.decoration.placard.PlacardBlockEntity;
import com.simibubi.create.content.decoration.slidingDoor.SlidingDoorBlockEntity;
import com.simibubi.create.content.decoration.steamWhistle.WhistleBlockEntity;
import com.simibubi.create.content.equipment.armor.BacktankBlockEntity;
import com.simibubi.create.content.equipment.bell.HauntedBellBlockEntity;
import com.simibubi.create.content.equipment.bell.PeculiarBellBlockEntity;
import com.simibubi.create.content.equipment.clipboard.ClipboardBlockEntity;
import com.simibubi.create.content.equipment.toolbox.ToolboxBlockEntity;
import com.simibubi.create.content.fluids.drain.ItemDrainBlockEntity;
import com.simibubi.create.content.fluids.hosePulley.HosePulleyBlockEntity;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlockEntity;
import com.simibubi.create.content.fluids.pipes.SmartFluidPipeBlockEntity;
import com.simibubi.create.content.fluids.pipes.StraightPipeBlockEntity;
import com.simibubi.create.content.fluids.pipes.valve.FluidValveBlockEntity;
import com.simibubi.create.content.fluids.pump.PumpBlockEntity;
import com.simibubi.create.content.fluids.spout.SpoutBlockEntity;
import com.simibubi.create.content.fluids.tank.CreativeFluidTankBlockEntity;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.belt.BeltBlockEntity;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;
import com.simibubi.create.content.kinetics.chainDrive.ChainGearshiftBlockEntity;
import com.simibubi.create.content.kinetics.clock.CuckooClockBlockEntity;
import com.simibubi.create.content.kinetics.crafter.MechanicalCrafterBlockEntity;
import com.simibubi.create.content.kinetics.crank.HandCrankBlockEntity;
import com.simibubi.create.content.kinetics.crank.ValveHandleBlockEntity;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelBlockEntity;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelControllerBlockEntity;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;
import com.simibubi.create.content.kinetics.drill.DrillBlockEntity;
import com.simibubi.create.content.kinetics.fan.EncasedFanBlockEntity;
import com.simibubi.create.content.kinetics.fan.NozzleBlockEntity;
import com.simibubi.create.content.kinetics.flywheel.FlywheelBlockEntity;
import com.simibubi.create.content.kinetics.gantry.GantryShaftBlockEntity;
import com.simibubi.create.content.kinetics.gauge.SpeedGaugeBlockEntity;
import com.simibubi.create.content.kinetics.gauge.StressGaugeBlockEntity;
import com.simibubi.create.content.kinetics.gearbox.GearboxBlockEntity;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlockEntity;
import com.simibubi.create.content.kinetics.millstone.MillstoneBlockEntity;
import com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlockEntity;
import com.simibubi.create.content.kinetics.motor.CreativeMotorBlockEntity;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlockEntity;
import com.simibubi.create.content.kinetics.saw.SawBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.BracketedKineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntity;
import com.simibubi.create.content.kinetics.speedController.SpeedControllerBlockEntity;
import com.simibubi.create.content.kinetics.steamEngine.PoweredShaftBlockEntity;
import com.simibubi.create.content.kinetics.steamEngine.SteamEngineBlockEntity;
import com.simibubi.create.content.kinetics.transmission.ClutchBlockEntity;
import com.simibubi.create.content.kinetics.transmission.GearshiftBlockEntity;
import com.simibubi.create.content.kinetics.transmission.sequencer.SequencedGearshiftBlockEntity;
import com.simibubi.create.content.kinetics.turntable.TurntableBlockEntity;
import com.simibubi.create.content.kinetics.waterwheel.LargeWaterWheelBlockEntity;
import com.simibubi.create.content.kinetics.waterwheel.WaterWheelBlockEntity;
import com.simibubi.create.content.logistics.chute.ChuteBlockEntity;
import com.simibubi.create.content.logistics.chute.SmartChuteBlockEntity;
import com.simibubi.create.content.logistics.crate.CreativeCrateBlockEntity;
import com.simibubi.create.content.logistics.depot.DepotBlockEntity;
import com.simibubi.create.content.logistics.depot.EjectorBlockEntity;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import com.simibubi.create.content.logistics.funnel.FunnelBlockEntity;
import com.simibubi.create.content.logistics.itemHatch.ItemHatchBlockEntity;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportBlockEntity;
import com.simibubi.create.content.logistics.packagePort.postbox.PostboxBlockEntity;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import com.simibubi.create.content.logistics.packager.repackager.RepackagerBlockEntity;
import com.simibubi.create.content.logistics.packagerLink.PackagerLinkBlockEntity;
import com.simibubi.create.content.logistics.redstoneRequester.RedstoneRequesterBlockEntity;
import com.simibubi.create.content.logistics.stockTicker.StockTickerBlockEntity;
import com.simibubi.create.content.logistics.tableCloth.TableClothBlockEntity;
import com.simibubi.create.content.logistics.tunnel.BeltTunnelBlockEntity;
import com.simibubi.create.content.logistics.tunnel.BrassTunnelBlockEntity;
import com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity;
import com.simibubi.create.content.redstone.analogLever.AnalogLeverBlockEntity;
import com.simibubi.create.content.redstone.deskBell.DeskBellBlockEntity;
import com.simibubi.create.content.redstone.diodes.PulseExtenderBlockEntity;
import com.simibubi.create.content.redstone.diodes.PulseRepeaterBlockEntity;
import com.simibubi.create.content.redstone.diodes.PulseTimerBlockEntity;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlockEntity;
import com.simibubi.create.content.redstone.link.RedstoneLinkBlockEntity;
import com.simibubi.create.content.redstone.link.controller.LecternControllerBlockEntity;
import com.simibubi.create.content.redstone.nixieTube.NixieTubeBlockEntity;
import com.simibubi.create.content.redstone.smartObserver.SmartObserverBlockEntity;
import com.simibubi.create.content.redstone.thresholdSwitch.ThresholdSwitchBlockEntity;
import com.simibubi.create.content.schematics.cannon.SchematicannonBlockEntity;
import com.simibubi.create.content.schematics.table.SchematicTableBlockEntity;
import com.simibubi.create.content.trains.bogey.StandardBogeyBlockEntity;
import com.simibubi.create.content.trains.display.FlapDisplayBlockEntity;
import com.simibubi.create.content.trains.observer.TrackObserverBlockEntity;
import com.simibubi.create.content.trains.signal.SignalBlockEntity;
import com.simibubi.create.content.trains.station.StationBlockEntity;
import com.simibubi.create.content.trains.track.FakeTrackBlockEntity;
import com.simibubi.create.content.trains.track.TrackBlockEntity;
import com.simibubi.create.content.trains.track.TrackMaterial;
import com.simibubi.create.foundation.registry.entry.BlockEntityEntry;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ColorCollection;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;


public class AllBlockEntityTypes {
	public static final BlockEntityEntry<BracketedKineticBlockEntity> BRACKETED_KINETIC = new BlockEntityEntry<>(register(
		"bracketed_kinetic",
		BracketedKineticBlockEntity::new,
		AllBlocks.SHAFT.get(),
		AllBlocks.COGWHEEL.get(),
		AllBlocks.LARGE_COGWHEEL.get()
	));
	public static final BlockEntityEntry<CreativeMotorBlockEntity> MOTOR = new BlockEntityEntry<>(register(
		"motor",
		CreativeMotorBlockEntity::new,
		AllBlocks.CREATIVE_MOTOR.get()
	));
	public static final BlockEntityEntry<SequencedGearshiftBlockEntity> SEQUENCED_GEARSHIFT = new BlockEntityEntry<>(register("sequenced_gearshift",
		SequencedGearshiftBlockEntity::new,
		AllBlocks.SEQUENCED_GEARSHIFT.get()
	));
	public static final BlockEntityEntry<PoweredShaftBlockEntity> POWERED_SHAFT = new BlockEntityEntry<>(register(
		"powered_shaft",
		PoweredShaftBlockEntity::new,
		AllBlocks.POWERED_SHAFT.get()
	));
	public static final BlockEntityEntry<GantryShaftBlockEntity> GANTRY_SHAFT = new BlockEntityEntry<>(register(
		"gantry_shaft",
		GantryShaftBlockEntity::new,
		AllBlocks.GANTRY_SHAFT.get()
	));
	public static final BlockEntityEntry<SteamEngineBlockEntity> STEAM_ENGINE = new BlockEntityEntry<>(register(
		"steam_engine",
		SteamEngineBlockEntity::new,
		AllBlocks.STEAM_ENGINE.get()
	));
	public static final BlockEntityEntry<GantryCarriageBlockEntity> GANTRY_PINION = new BlockEntityEntry<>(register(
		"gantry_pinion",
		GantryCarriageBlockEntity::new,
		AllBlocks.GANTRY_CARRIAGE.get()
	));
	public static final BlockEntityEntry<SpeedControllerBlockEntity> ROTATION_SPEED_CONTROLLER = new BlockEntityEntry<>(register("rotation_speed_controller",
		SpeedControllerBlockEntity::new,
		AllBlocks.ROTATION_SPEED_CONTROLLER.get()
	));
	public static final BlockEntityEntry<GearboxBlockEntity> GEARBOX = new BlockEntityEntry<>(register(
		"gearbox",
		GearboxBlockEntity::new,
		AllBlocks.GEARBOX.get()
	));
	public static final BlockEntityEntry<WaterWheelBlockEntity> WATER_WHEEL = new BlockEntityEntry<>(register(
		"water_wheel",
		WaterWheelBlockEntity::new,
		AllBlocks.WATER_WHEEL.get()
	));
	public static final BlockEntityEntry<LargeWaterWheelBlockEntity> LARGE_WATER_WHEEL = new BlockEntityEntry<>(register(
		"large_water_wheel",
		LargeWaterWheelBlockEntity::new,
		AllBlocks.LARGE_WATER_WHEEL.get()
	));
	public static final BlockEntityEntry<ItemVaultBlockEntity> ITEM_VAULT = new BlockEntityEntry<>(register(
		"item_vault",
		ItemVaultBlockEntity::new,
		AllBlocks.ITEM_VAULT.get()
	));
	public static final BlockEntityEntry<ArmBlockEntity> MECHANICAL_ARM = new BlockEntityEntry<>(register(
		"mechanical_arm",
		ArmBlockEntity::new,
		AllBlocks.MECHANICAL_ARM.get()
	));
	public static final BlockEntityEntry<DepotBlockEntity> DEPOT = new BlockEntityEntry<>(register(
		"depot",
		DepotBlockEntity::new,
		AllBlocks.DEPOT.get()
	));
	public static final BlockEntityEntry<BeltBlockEntity> BELT = new BlockEntityEntry<>(register("belt", BeltBlockEntity::new, AllBlocks.BELT.get()));
	public static final BlockEntityEntry<ClutchBlockEntity> CLUTCH = new BlockEntityEntry<>(register(
		"clutch",
		ClutchBlockEntity::new,
		AllBlocks.CLUTCH.get()
	));
	public static final BlockEntityEntry<GearshiftBlockEntity> GEARSHIFT = new BlockEntityEntry<>(register(
		"gearshift",
		GearshiftBlockEntity::new,
		AllBlocks.GEARSHIFT.get()
	));
	public static final BlockEntityEntry<KineticBlockEntity> ENCASED_SHAFT = new BlockEntityEntry<>(register(
		"encased_shaft",
		KineticBlockEntity::encased,
		AllBlocks.ANDESITE_ENCASED_SHAFT.get(),
		AllBlocks.BRASS_ENCASED_SHAFT.get(),
		AllBlocks.ENCASED_CHAIN_DRIVE.get(),
		AllBlocks.METAL_GIRDER_ENCASED_SHAFT.get()
	));
	public static final BlockEntityEntry<ChainGearshiftBlockEntity> ADJUSTABLE_CHAIN_GEARSHIFT = new BlockEntityEntry<>(register("adjustable_chain_gearshift",
		ChainGearshiftBlockEntity::new,
		AllBlocks.ADJUSTABLE_CHAIN_GEARSHIFT.get()
	));
	public static final BlockEntityEntry<ChainConveyorBlockEntity> CHAIN_CONVEYOR = new BlockEntityEntry<>(register(
		"chain_conveyor",
		ChainConveyorBlockEntity::new,
		AllBlocks.CHAIN_CONVEYOR.get()
	));
	public static final BlockEntityEntry<SimpleKineticBlockEntity> ENCASED_COGWHEEL = new BlockEntityEntry<>(register(
		"encased_cogwheel",
		SimpleKineticBlockEntity::small,
		AllBlocks.ANDESITE_ENCASED_COGWHEEL.get(),
		AllBlocks.BRASS_ENCASED_COGWHEEL.get()
	));
	public static final BlockEntityEntry<SimpleKineticBlockEntity> ENCASED_LARGE_COGWHEEL = new BlockEntityEntry<>(register(
		"encased_large_cogwheel",
		SimpleKineticBlockEntity::large,
		AllBlocks.ANDESITE_ENCASED_LARGE_COGWHEEL.get(),
		AllBlocks.BRASS_ENCASED_LARGE_COGWHEEL.get()
	));
	public static final BlockEntityEntry<HandCrankBlockEntity> HAND_CRANK = new BlockEntityEntry<>(register(
		"hand_crank",
		HandCrankBlockEntity::new,
		AllBlocks.HAND_CRANK.get()
	));
	public static final BlockEntityEntry<ValveHandleBlockEntity> VALVE_HANDLE = new BlockEntityEntry<>(register(
		"valve_handle",
		ValveHandleBlockEntity::new,
		AllBlocks.VALVE_HANDLE,
		AllBlocks.COPPER_VALVE_HANDLE.get()
	));
	public static final BlockEntityEntry<ChassisBlockEntity> CHASSIS = new BlockEntityEntry<>(register(
		"chassis",
		ChassisBlockEntity::new,
		AllBlocks.RADIAL_CHASSIS.get(),
		AllBlocks.LINEAR_CHASSIS.get(),
		AllBlocks.SECONDARY_LINEAR_CHASSIS.get()
	));
	public static final BlockEntityEntry<WindmillBearingBlockEntity> WINDMILL_BEARING = new BlockEntityEntry<>(register(
		"windmill_bearing",
		WindmillBearingBlockEntity::new,
		AllBlocks.WINDMILL_BEARING.get()
	));
	public static final BlockEntityEntry<MechanicalBearingBlockEntity> MECHANICAL_BEARING = new BlockEntityEntry<>(register(
		"mechanical_bearing",
		MechanicalBearingBlockEntity::new,
		AllBlocks.MECHANICAL_BEARING.get()
	));
	public static final BlockEntityEntry<MechanicalPistonBlockEntity> MECHANICAL_PISTON = new BlockEntityEntry<>(register(
		"mechanical_piston",
		MechanicalPistonBlockEntity::new,
		AllBlocks.MECHANICAL_PISTON.get(),
		AllBlocks.STICKY_MECHANICAL_PISTON.get()
	));
	public static final BlockEntityEntry<PumpBlockEntity> MECHANICAL_PUMP = new BlockEntityEntry<>(register(
		"mechanical_pump",
		PumpBlockEntity::new,
		AllBlocks.MECHANICAL_PUMP.get()
	));
	public static final BlockEntityEntry<FluidPipeBlockEntity> FLUID_PIPE = new BlockEntityEntry<>(register(
		"fluid_pipe",
		FluidPipeBlockEntity::pipe,
		AllBlocks.FLUID_PIPE.get()
	));
	public static final BlockEntityEntry<FluidPipeBlockEntity> ENCASED_FLUID_PIPE = new BlockEntityEntry<>(register(
		"encased_fluid_pipe",
		FluidPipeBlockEntity::encased,
		AllBlocks.ENCASED_FLUID_PIPE.get()
	));
	public static final BlockEntityEntry<StraightPipeBlockEntity> GLASS_FLUID_PIPE = new BlockEntityEntry<>(register(
		"glass_fluid_pipe",
		StraightPipeBlockEntity::new,
		AllBlocks.GLASS_FLUID_PIPE.get()
	));
	public static final BlockEntityEntry<BlazeBurnerBlockEntity> HEATER = new BlockEntityEntry<>(register(
		"blaze_heater",
		BlazeBurnerBlockEntity::new,
		AllBlocks.BLAZE_BURNER.get()
	));
	public static final BlockEntityEntry<FluidTankBlockEntity> FLUID_TANK = new BlockEntityEntry<>(register(
		"fluid_tank",
		FluidTankBlockEntity::tank,
		AllBlocks.FLUID_TANK.get()
	));
	public static final BlockEntityEntry<CreativeFluidTankBlockEntity> CREATIVE_FLUID_TANK = new BlockEntityEntry<>(register("creative_fluid_tank",
		CreativeFluidTankBlockEntity::new,
		AllBlocks.CREATIVE_FLUID_TANK.get()
	));
	public static final BlockEntityEntry<MechanicalPressBlockEntity> MECHANICAL_PRESS = new BlockEntityEntry<>(register(
		"mechanical_press",
		MechanicalPressBlockEntity::new,
		AllBlocks.MECHANICAL_PRESS.get()
	));
	public static final BlockEntityEntry<EjectorBlockEntity> WEIGHTED_EJECTOR = new BlockEntityEntry<>(register(
		"weighted_ejector",
		EjectorBlockEntity::new,
		AllBlocks.WEIGHTED_EJECTOR.get()
	));
	public static final BlockEntityEntry<PulleyBlockEntity> ROPE_PULLEY = new BlockEntityEntry<>(register(
		"rope_pulley",
		PulleyBlockEntity::new,
		AllBlocks.ROPE_PULLEY.get()
	));
	public static final BlockEntityEntry<MillstoneBlockEntity> MILLSTONE = new BlockEntityEntry<>(register(
		"millstone",
		MillstoneBlockEntity::new,
		AllBlocks.MILLSTONE.get()
	));
	public static final BlockEntityEntry<EncasedFanBlockEntity> ENCASED_FAN = new BlockEntityEntry<>(register(
		"encased_fan",
		EncasedFanBlockEntity::new,
		AllBlocks.ENCASED_FAN.get()
	));
	public static final BlockEntityEntry<PeculiarBellBlockEntity> PECULIAR_BELL = new BlockEntityEntry<>(register(
		"peculiar_bell",
		PeculiarBellBlockEntity::new,
		AllBlocks.PECULIAR_BELL.get()
	));
	public static final BlockEntityEntry<HauntedBellBlockEntity> HAUNTED_BELL = new BlockEntityEntry<>(register(
		"cursed_bell",
		HauntedBellBlockEntity::new,
		AllBlocks.HAUNTED_BELL.get()
	));
	public static final BlockEntityEntry<SawBlockEntity> SAW = new BlockEntityEntry<>(register(
		"saw",
		SawBlockEntity::new,
		AllBlocks.MECHANICAL_SAW.get()
	));
	public static final BlockEntityEntry<BasinBlockEntity> BASIN = new BlockEntityEntry<>(register(
		"basin",
		BasinBlockEntity::new,
		AllBlocks.BASIN.get()
	));
	public static final BlockEntityEntry<FunnelBlockEntity> FUNNEL = new BlockEntityEntry<>(register(
		"funnel",
		FunnelBlockEntity::new,
		AllBlocks.ANDESITE_FUNNEL.get(),
		AllBlocks.ANDESITE_BELT_FUNNEL.get(),
		AllBlocks.BRASS_FUNNEL.get(),
		AllBlocks.BRASS_BELT_FUNNEL.get()
	));
	public static final BlockEntityEntry<BeltTunnelBlockEntity> ANDESITE_TUNNEL = new BlockEntityEntry<>(register(
		"andesite_tunnel",
		BeltTunnelBlockEntity::andesite,
		AllBlocks.ANDESITE_TUNNEL.get()
	));
	public static final BlockEntityEntry<BrassTunnelBlockEntity> BRASS_TUNNEL = new BlockEntityEntry<>(register(
		"brass_tunnel",
		BrassTunnelBlockEntity::new,
		AllBlocks.BRASS_TUNNEL.get()
	));
	public static final BlockEntityEntry<ChuteBlockEntity> CHUTE = new BlockEntityEntry<>(register(
		"chute",
		ChuteBlockEntity::new,
		AllBlocks.CHUTE.get()
	));
	public static final BlockEntityEntry<SmartChuteBlockEntity> SMART_CHUTE = new BlockEntityEntry<>(register(
		"smart_chute",
		SmartChuteBlockEntity::new,
		AllBlocks.SMART_CHUTE.get()
	));
	public static final BlockEntityEntry<CartAssemblerBlockEntity> CART_ASSEMBLER = new BlockEntityEntry<>(register(
		"cart_assembler",
		CartAssemblerBlockEntity::new,
		AllBlocks.CART_ASSEMBLER.get()
	));
	public static final BlockEntityEntry<HarvesterBlockEntity> HARVESTER = new BlockEntityEntry<>(register(
		"harvester",
		HarvesterBlockEntity::new,
		AllBlocks.MECHANICAL_HARVESTER.get()
	));
	public static final BlockEntityEntry<PortableFluidInterfaceBlockEntity> PORTABLE_FLUID_INTERFACE = new BlockEntityEntry<>(register("portable_fluid_interface",
		PortableFluidInterfaceBlockEntity::new,
		AllBlocks.PORTABLE_FLUID_INTERFACE.get()
	));
	public static final BlockEntityEntry<PortableItemInterfaceBlockEntity> PORTABLE_STORAGE_INTERFACE = new BlockEntityEntry<>(register("portable_storage_interface",
		PortableItemInterfaceBlockEntity::new,
		AllBlocks.PORTABLE_STORAGE_INTERFACE.get()
	));
	public static final BlockEntityEntry<SpeedGaugeBlockEntity> SPEEDOMETER = new BlockEntityEntry<>(register(
		"speedometer",
		SpeedGaugeBlockEntity::new,
		AllBlocks.SPEEDOMETER.get()
	));
	public static final BlockEntityEntry<StressGaugeBlockEntity> STRESSOMETER = new BlockEntityEntry<>(register(
		"stressometer",
		StressGaugeBlockEntity::new,
		AllBlocks.STRESSOMETER.get()
	));
	public static final BlockEntityEntry<CuckooClockBlockEntity> CUCKOO_CLOCK = new BlockEntityEntry<>(register(
		"cuckoo_clock",
		CuckooClockBlockEntity::new,
		AllBlocks.CUCKOO_CLOCK.get(),
		AllBlocks.MYSTERIOUS_CUCKOO_CLOCK.get()
	));
	public static final BlockEntityEntry<MechanicalMixerBlockEntity> MECHANICAL_MIXER = new BlockEntityEntry<>(register(
		"mechanical_mixer",
		MechanicalMixerBlockEntity::new,
		AllBlocks.MECHANICAL_MIXER.get()
	));
	public static final BlockEntityEntry<HosePulleyBlockEntity> HOSE_PULLEY = new BlockEntityEntry<>(register(
		"hose_pulley",
		HosePulleyBlockEntity::new,
		AllBlocks.HOSE_PULLEY.get()
	));
	public static final BlockEntityEntry<SpoutBlockEntity> SPOUT = new BlockEntityEntry<>(register(
		"spout",
		SpoutBlockEntity::new,
		AllBlocks.SPOUT.get()
	));
	public static final BlockEntityEntry<ItemDrainBlockEntity> ITEM_DRAIN = new BlockEntityEntry<>(register(
		"item_drain",
		ItemDrainBlockEntity::new,
		AllBlocks.ITEM_DRAIN.get()
	));
	public static final BlockEntityEntry<WhistleBlockEntity> STEAM_WHISTLE = new BlockEntityEntry<>(register(
		"steam_whistle",
		WhistleBlockEntity::new,
		AllBlocks.STEAM_WHISTLE.get()
	));
	public static final BlockEntityEntry<BacktankBlockEntity> BACKTANK = new BlockEntityEntry<>(register(
		"backtank",
		BacktankBlockEntity::new,
		AllBlocks.COPPER_BACKTANK.get(),
		AllBlocks.NETHERITE_BACKTANK.get()
	));
	public static final BlockEntityEntry<DeployerBlockEntity> DEPLOYER = new BlockEntityEntry<>(register(
		"deployer",
		DeployerBlockEntity::new,
		AllBlocks.DEPLOYER.get()
	));
	public static final BlockEntityEntry<TurntableBlockEntity> TURNTABLE = new BlockEntityEntry<>(register(
		"turntable",
		TurntableBlockEntity::new,
		AllBlocks.TURNTABLE.get()
	));
	public static final BlockEntityEntry<DrillBlockEntity> DRILL = new BlockEntityEntry<>(register(
		"drill",
		DrillBlockEntity::new,
		AllBlocks.MECHANICAL_DRILL.get()
	));
	public static final BlockEntityEntry<ClockworkBearingBlockEntity> CLOCKWORK_BEARING = new BlockEntityEntry<>(register(
		"clockwork_bearing",
		ClockworkBearingBlockEntity::new,
		AllBlocks.CLOCKWORK_BEARING.get()
	));
	public static final BlockEntityEntry<CrushingWheelBlockEntity> CRUSHING_WHEEL = new BlockEntityEntry<>(register(
		"crushing_wheel",
		CrushingWheelBlockEntity::new,
		AllBlocks.CRUSHING_WHEEL.get()
	));
	public static final BlockEntityEntry<CrushingWheelControllerBlockEntity> CRUSHING_WHEEL_CONTROLLER = new BlockEntityEntry<>(register("crushing_wheel_controller",
		CrushingWheelControllerBlockEntity::new,
		AllBlocks.CRUSHING_WHEEL_CONTROLLER.get()
	));
	public static final BlockEntityEntry<FlapDisplayBlockEntity> FLAP_DISPLAY = new BlockEntityEntry<>(register(
		"flap_display",
		FlapDisplayBlockEntity::new,
		AllBlocks.DISPLAY_BOARD.get()
	));
	public static final BlockEntityEntry<ClipboardBlockEntity> CLIPBOARD = new BlockEntityEntry<>(register(
		"clipboard",
		ClipboardBlockEntity::new,
		AllBlocks.CLIPBOARD.get()
	));
	public static final BlockEntityEntry<DisplayLinkBlockEntity> DISPLAY_LINK = new BlockEntityEntry<>(register(
		"display_link",
		DisplayLinkBlockEntity::new,
		AllBlocks.DISPLAY_LINK.get()
	));
	public static final BlockEntityEntry<NixieTubeBlockEntity> NIXIE_TUBE = new BlockEntityEntry<>(register(
		"nixie_tube",
		NixieTubeBlockEntity::new,
		AllBlocks.NIXIE_TUBE
	));
	public static final BlockEntityEntry<FluidValveBlockEntity> FLUID_VALVE = new BlockEntityEntry<>(register(
		"fluid_valve",
		FluidValveBlockEntity::new,
		AllBlocks.FLUID_VALVE.get()
	));
	public static final BlockEntityEntry<SmartFluidPipeBlockEntity> SMART_FLUID_PIPE = new BlockEntityEntry<>(register(
		"smart_fluid_pipe",
		SmartFluidPipeBlockEntity::new,
		AllBlocks.SMART_FLUID_PIPE.get()
	));
	public static final BlockEntityEntry<AnalogLeverBlockEntity> ANALOG_LEVER = new BlockEntityEntry<>(register(
		"analog_lever",
		AnalogLeverBlockEntity::new,
		AllBlocks.ANALOG_LEVER.get()
	));
	public static final BlockEntityEntry<RedstoneLinkBlockEntity> REDSTONE_LINK = new BlockEntityEntry<>(register(
		"redstone_link",
		RedstoneLinkBlockEntity::new,
		AllBlocks.REDSTONE_LINK.get()
	));
	public static final BlockEntityEntry<PulseRepeaterBlockEntity> PULSE_REPEATER = new BlockEntityEntry<>(register(
		"pulse_repeater",
		PulseRepeaterBlockEntity::new,
		AllBlocks.PULSE_REPEATER.get()
	));
	public static final BlockEntityEntry<PulseExtenderBlockEntity> PULSE_EXTENDER = new BlockEntityEntry<>(register(
		"pulse_extender",
		PulseExtenderBlockEntity::new,
		AllBlocks.PULSE_EXTENDER.get()
	));
	public static final BlockEntityEntry<PulseTimerBlockEntity> PULSE_TIMER = new BlockEntityEntry<>(register(
		"pulse_timer",
		PulseTimerBlockEntity::new,
		AllBlocks.PULSE_TIMER.get()
	));
	public static final BlockEntityEntry<SmartObserverBlockEntity> SMART_OBSERVER = new BlockEntityEntry<>(register(
		"content_observer",
		SmartObserverBlockEntity::new,
		AllBlocks.SMART_OBSERVER.get()
	));
	public static final BlockEntityEntry<ThresholdSwitchBlockEntity> THRESHOLD_SWITCH = new BlockEntityEntry<>(register(
		"stockpile_switch",
		ThresholdSwitchBlockEntity::new,
		AllBlocks.THRESHOLD_SWITCH.get()
	));
	public static final BlockEntityEntry<StickerBlockEntity> STICKER = new BlockEntityEntry<>(register(
		"sticker",
		StickerBlockEntity::new,
		AllBlocks.STICKER.get()
	));
	public static final BlockEntityEntry<ContraptionControlsBlockEntity> CONTRAPTION_CONTROLS = new BlockEntityEntry<>(register("contraption_controls",
		ContraptionControlsBlockEntity::new,
		AllBlocks.CONTRAPTION_CONTROLS.get()
	));
	public static final BlockEntityEntry<ElevatorPulleyBlockEntity> ELEVATOR_PULLEY = new BlockEntityEntry<>(register(
		"elevator_pulley",
		ElevatorPulleyBlockEntity::new,
		AllBlocks.ELEVATOR_PULLEY.get()
	));
	public static final BlockEntityEntry<ElevatorContactBlockEntity> ELEVATOR_CONTACT = new BlockEntityEntry<>(register(
		"elevator_contact",
		ElevatorContactBlockEntity::new,
		AllBlocks.ELEVATOR_CONTACT.get()
	));
	public static final BlockEntityEntry<SlidingDoorBlockEntity> SLIDING_DOOR = new BlockEntityEntry<>(register(
		"sliding_door",
		SlidingDoorBlockEntity::new,
		AllBlocks.ANDESITE_DOOR.get(),
		AllBlocks.BRASS_DOOR.get(),
		AllBlocks.COPPER_DOOR.get(),
		AllBlocks.TRAIN_DOOR.get(),
		AllBlocks.FRAMED_GLASS_DOOR.get()
	));
	public static final BlockEntityEntry<NozzleBlockEntity> NOZZLE = new BlockEntityEntry<>(register(
		"nozzle",
		NozzleBlockEntity::new,
		AllBlocks.NOZZLE.get()
	));
	public static final BlockEntityEntry<DeskBellBlockEntity> DESK_BELL = new BlockEntityEntry<>(register(
		"desk_bell",
		DeskBellBlockEntity::new,
		AllBlocks.DESK_BELL.get()
	));
	public static final BlockEntityEntry<MechanicalCrafterBlockEntity> MECHANICAL_CRAFTER = new BlockEntityEntry<>(register(
		"mechanical_crafter",
		MechanicalCrafterBlockEntity::new,
		AllBlocks.MECHANICAL_CRAFTER.get()
	));
	public static final BlockEntityEntry<CreativeCrateBlockEntity> CREATIVE_CRATE = new BlockEntityEntry<>(register(
		"creative_crate",
		CreativeCrateBlockEntity::new,
		AllBlocks.CREATIVE_CRATE.get()
	));
	public static final BlockEntityEntry<TrackBlockEntity> TRACK = new BlockEntityEntry<>(register(
		"track",
		TrackBlockEntity::new,
		TrackMaterial.allBlocks()
	));
	public static final BlockEntityEntry<FakeTrackBlockEntity> FAKE_TRACK = new BlockEntityEntry<>(register(
		"fake_track",
		FakeTrackBlockEntity::new,
		AllBlocks.FAKE_TRACK.get()
	));
	public static final BlockEntityEntry<StandardBogeyBlockEntity> BOGEY = new BlockEntityEntry<>(register(
		"bogey",
		StandardBogeyBlockEntity::new,
		AllBlocks.SMALL_BOGEY.get(),
		AllBlocks.LARGE_BOGEY.get()
	));
	public static final BlockEntityEntry<SignalBlockEntity> TRACK_SIGNAL = new BlockEntityEntry<>(register(
		"track_signal",
		SignalBlockEntity::new,
		AllBlocks.TRACK_SIGNAL.get()
	));
	public static final BlockEntityEntry<StationBlockEntity> TRACK_STATION = new BlockEntityEntry<>(register(
		"track_station",
		StationBlockEntity::new,
		AllBlocks.TRACK_STATION.get()
	));
	public static final BlockEntityEntry<TrackObserverBlockEntity> TRACK_OBSERVER = new BlockEntityEntry<>(register(
		"track_observer",
		TrackObserverBlockEntity::new,
		AllBlocks.TRACK_OBSERVER.get()
	));
	public static final BlockEntityEntry<RollerBlockEntity> MECHANICAL_ROLLER = new BlockEntityEntry<>(register(
		"mechanical_roller",
		RollerBlockEntity::new,
		AllBlocks.MECHANICAL_ROLLER.get()
	));
	public static final BlockEntityEntry<LecternControllerBlockEntity> LECTERN_CONTROLLER = new BlockEntityEntry<>(register(
		"lectern_controller",
		LecternControllerBlockEntity::new,
		AllBlocks.LECTERN_CONTROLLER.get()
	));
	public static final BlockEntityEntry<PackagerBlockEntity> PACKAGER = new BlockEntityEntry<>(register(
		"packager",
		PackagerBlockEntity::new,
		AllBlocks.PACKAGER.get()
	));
	public static final BlockEntityEntry<PackagerLinkBlockEntity> PACKAGER_LINK = new BlockEntityEntry<>(register(
		"packager_link",
		PackagerLinkBlockEntity::new,
		AllBlocks.STOCK_LINK.get()
	));
	public static final BlockEntityEntry<RedstoneRequesterBlockEntity> REDSTONE_REQUESTER = new BlockEntityEntry<>(register(
		"redstone_requester",
		RedstoneRequesterBlockEntity::new,
		AllBlocks.REDSTONE_REQUESTER.get()
	));
	public static final BlockEntityEntry<RepackagerBlockEntity> REPACKAGER = new BlockEntityEntry<>(register(
		"repackager",
		RepackagerBlockEntity::new,
		AllBlocks.REPACKAGER.get()
	));
	public static final BlockEntityEntry<StockTickerBlockEntity> STOCK_TICKER = new BlockEntityEntry<>(register(
		"stock_ticker",
		StockTickerBlockEntity::new,
		AllBlocks.STOCK_TICKER.get()
	));
	public static final BlockEntityEntry<TableClothBlockEntity> TABLE_CLOTH = new BlockEntityEntry<>(register(
		"table_cloth",
		TableClothBlockEntity::new,
		AllBlocks.TABLE_CLOTH,
		AllBlocks.ANDESITE_TABLE_CLOTH.get(),
		AllBlocks.BRASS_TABLE_CLOTH.get(),
		AllBlocks.COPPER_TABLE_CLOTH.get()
	));
	public static final BlockEntityEntry<PostboxBlockEntity> PACKAGE_POSTBOX = new BlockEntityEntry<>(register(
		"package_postbox",
		PostboxBlockEntity::new,
		AllBlocks.POSTBOX
	));
	public static final BlockEntityEntry<FrogportBlockEntity> PACKAGE_FROGPORT = new BlockEntityEntry<>(register(
		"package_frogport",
		FrogportBlockEntity::new,
		AllBlocks.PACKAGE_FROGPORT.get()
	));
	public static final BlockEntityEntry<FactoryPanelBlockEntity> FACTORY_PANEL = new BlockEntityEntry<>(register(
		"factory_panel",
		FactoryPanelBlockEntity::new,
		AllBlocks.FACTORY_GAUGE.get()
	));
	public static final BlockEntityEntry<FlywheelBlockEntity> FLYWHEEL = new BlockEntityEntry<>(register(
		"flywheel",
		FlywheelBlockEntity::new,
		AllBlocks.FLYWHEEL.get()
	));
	public static final BlockEntityEntry<ItemHatchBlockEntity> ITEM_HATCH = new BlockEntityEntry<>(register(
		"item_hatch",
		ItemHatchBlockEntity::new,
		AllBlocks.ITEM_HATCH.get()
	));
	public static final BlockEntityEntry<PlacardBlockEntity> PLACARD = new BlockEntityEntry<>(register(
		"placard",
		PlacardBlockEntity::new,
		AllBlocks.PLACARD.get()
	));
	public static final BlockEntityEntry<ToolboxBlockEntity> TOOLBOX = new BlockEntityEntry<>(register(
		"toolbox",
		ToolboxBlockEntity::new,
		AllBlocks.TOOLBOX
	));
	public static final BlockEntityEntry<SchematicTableBlockEntity> SCHEMATIC_TABLE = new BlockEntityEntry<>(register(
		"schematic_table",
		SchematicTableBlockEntity::new,
		AllBlocks.SCHEMATIC_TABLE.get()
	));
	public static final BlockEntityEntry<SchematicannonBlockEntity> SCHEMATICANNON = new BlockEntityEntry<>(register(
		"schematicannon",
		SchematicannonBlockEntity::new,
		AllBlocks.SCHEMATICANNON.get()
	));
	public static final BlockEntityEntry<CopycatBlockEntity> COPYCAT = new BlockEntityEntry<>(register(
		"copycat",
		CopycatBlockEntity::new,
		AllBlocks.COPYCAT_STEP.get(),
		AllBlocks.COPYCAT_PANEL.get()
	));

	private static <T extends BlockEntity> BlockEntityType<T> register(
		String id,
		BlockEntityType.BlockEntitySupplier<T> factory,
		ColorCollection<? extends Block> collection,
		Block... blocks
	) {
		ImmutableSet.Builder<Block> builder = ImmutableSet.builderWithExpectedSize(DyeColor.VALUES.size() + blocks.length);
		collection.forEach(builder::add);
		builder.add(blocks);
		return register(id, factory, builder.build());
	}

	private static <T extends BlockEntity> BlockEntityType<T> register(
		String id,
		BlockEntityType.BlockEntitySupplier<T> factory,
		Block... blocks
	) {
		return register(id, factory, Set.of(blocks));
	}

	private static <T extends BlockEntity> BlockEntityType<T> register(
		String id,
		BlockEntityType.BlockEntitySupplier<T> factory,
		Set<Block> blocks
	) {
		return Registry.register(
			BuiltInRegistries.BLOCK_ENTITY_TYPE,
			Identifier.fromNamespaceAndPath(Create.ID, id),
			new BlockEntityType<>(factory, blocks)
		);
	}

	public static void register() {
	}
}
