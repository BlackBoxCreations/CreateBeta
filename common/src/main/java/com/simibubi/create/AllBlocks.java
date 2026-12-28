package com.simibubi.create;

import static net.minecraft.world.level.block.Blocks.register;

import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;

import org.apache.commons.lang3.function.TriFunction;

import com.simibubi.create.content.contraptions.actors.contraptionControls.ContraptionControlsBlock;
import com.simibubi.create.content.contraptions.actors.harvester.HarvesterBlock;
import com.simibubi.create.content.contraptions.actors.plough.PloughBlock;
import com.simibubi.create.content.contraptions.actors.psi.PortableStorageInterfaceBlock;
import com.simibubi.create.content.contraptions.actors.roller.RollerBlock;
import com.simibubi.create.content.contraptions.actors.seat.SeatBlock;
import com.simibubi.create.content.contraptions.actors.trainControls.ControlsBlock;
import com.simibubi.create.content.contraptions.bearing.ClockworkBearingBlock;
import com.simibubi.create.content.contraptions.bearing.MechanicalBearingBlock;
import com.simibubi.create.content.contraptions.bearing.SailBlock;
import com.simibubi.create.content.contraptions.bearing.WindmillBearingBlock;
import com.simibubi.create.content.contraptions.chassis.LinearChassisBlock;
import com.simibubi.create.content.contraptions.chassis.RadialChassisBlock;
import com.simibubi.create.content.contraptions.chassis.StickerBlock;
import com.simibubi.create.content.contraptions.elevator.ElevatorContactBlock;
import com.simibubi.create.content.contraptions.elevator.ElevatorPulleyBlock;
import com.simibubi.create.content.contraptions.gantry.GantryCarriageBlock;
import com.simibubi.create.content.contraptions.mounted.CartAssemblerBlock;
import com.simibubi.create.content.contraptions.mounted.CartAssemblerBlock.MinecartAnchorBlock;
import com.simibubi.create.content.contraptions.piston.MechanicalPistonBlock;
import com.simibubi.create.content.contraptions.piston.MechanicalPistonHeadBlock;
import com.simibubi.create.content.contraptions.piston.PistonExtensionPoleBlock;
import com.simibubi.create.content.contraptions.pulley.PulleyBlock;
import com.simibubi.create.content.contraptions.pulley.PulleyBlock.MagnetBlock;
import com.simibubi.create.content.contraptions.pulley.PulleyBlock.RopeBlock;
import com.simibubi.create.content.decoration.CardboardBlock;
import com.simibubi.create.content.decoration.MetalLadderBlock;
import com.simibubi.create.content.decoration.MetalScaffoldingBlock;
import com.simibubi.create.content.decoration.TrainTrapdoorBlock;
import com.simibubi.create.content.decoration.bracket.BracketBlock;
import com.simibubi.create.content.decoration.copycat.CopycatPanelBlock;
import com.simibubi.create.content.decoration.copycat.CopycatStepBlock;
import com.simibubi.create.content.decoration.encasing.CasingBlock;
import com.simibubi.create.content.decoration.girder.GirderBlock;
import com.simibubi.create.content.decoration.girder.GirderEncasedShaftBlock;
import com.simibubi.create.content.decoration.palettes.ConnectedGlassBlock;
import com.simibubi.create.content.decoration.palettes.ConnectedGlassPaneBlock;
import com.simibubi.create.content.decoration.palettes.ConnectedPillarBlock;
import com.simibubi.create.content.decoration.palettes.GlassPaneBlock;
import com.simibubi.create.content.decoration.palettes.WindowBlock;
import com.simibubi.create.content.decoration.placard.PlacardBlock;
import com.simibubi.create.content.decoration.slidingDoor.SlidingDoorBlock;
import com.simibubi.create.content.decoration.steamWhistle.WhistleBlock;
import com.simibubi.create.content.decoration.steamWhistle.WhistleExtenderBlock;
import com.simibubi.create.content.equipment.armor.BacktankBlock;
import com.simibubi.create.content.equipment.bell.HauntedBellBlock;
import com.simibubi.create.content.equipment.bell.PeculiarBellBlock;
import com.simibubi.create.content.equipment.clipboard.ClipboardBlock;
import com.simibubi.create.content.equipment.toolbox.ToolboxBlock;
import com.simibubi.create.content.fluids.drain.ItemDrainBlock;
import com.simibubi.create.content.fluids.hosePulley.HosePulleyBlock;
import com.simibubi.create.content.fluids.pipes.EncasedPipeBlock;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlock;
import com.simibubi.create.content.fluids.pipes.GlassFluidPipeBlock;
import com.simibubi.create.content.fluids.pipes.SmartFluidPipeBlock;
import com.simibubi.create.content.fluids.pipes.valve.FluidValveBlock;
import com.simibubi.create.content.fluids.pump.PumpBlock;
import com.simibubi.create.content.fluids.spout.SpoutBlock;
import com.simibubi.create.content.fluids.tank.FluidTankBlock;
import com.simibubi.create.content.kinetics.belt.BeltBlock;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlock;
import com.simibubi.create.content.kinetics.chainDrive.ChainDriveBlock;
import com.simibubi.create.content.kinetics.chainDrive.ChainGearshiftBlock;
import com.simibubi.create.content.kinetics.clock.CuckooClockBlock;
import com.simibubi.create.content.kinetics.crafter.MechanicalCrafterBlock;
import com.simibubi.create.content.kinetics.crank.HandCrankBlock;
import com.simibubi.create.content.kinetics.crank.ValveHandleBlock;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelBlock;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelControllerBlock;
import com.simibubi.create.content.kinetics.deployer.DeployerBlock;
import com.simibubi.create.content.kinetics.drill.DrillBlock;
import com.simibubi.create.content.kinetics.fan.EncasedFanBlock;
import com.simibubi.create.content.kinetics.fan.NozzleBlock;
import com.simibubi.create.content.kinetics.flywheel.FlywheelBlock;
import com.simibubi.create.content.kinetics.gantry.GantryShaftBlock;
import com.simibubi.create.content.kinetics.gauge.GaugeBlock;
import com.simibubi.create.content.kinetics.gearbox.GearboxBlock;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlock;
import com.simibubi.create.content.kinetics.millstone.MillstoneBlock;
import com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlock;
import com.simibubi.create.content.kinetics.motor.CreativeMotorBlock;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlock;
import com.simibubi.create.content.kinetics.saw.SawBlock;
import com.simibubi.create.content.kinetics.simpleRelays.CogWheelBlock;
import com.simibubi.create.content.kinetics.simpleRelays.ShaftBlock;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogwheelBlock;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedShaftBlock;
import com.simibubi.create.content.kinetics.speedController.SpeedControllerBlock;
import com.simibubi.create.content.kinetics.steamEngine.PoweredShaftBlock;
import com.simibubi.create.content.kinetics.steamEngine.SteamEngineBlock;
import com.simibubi.create.content.kinetics.transmission.ClutchBlock;
import com.simibubi.create.content.kinetics.transmission.GearshiftBlock;
import com.simibubi.create.content.kinetics.transmission.sequencer.SequencedGearshiftBlock;
import com.simibubi.create.content.kinetics.turntable.TurntableBlock;
import com.simibubi.create.content.kinetics.waterwheel.LargeWaterWheelBlock;
import com.simibubi.create.content.kinetics.waterwheel.WaterWheelBlock;
import com.simibubi.create.content.kinetics.waterwheel.WaterWheelStructuralBlock;
import com.simibubi.create.content.logistics.chute.ChuteBlock;
import com.simibubi.create.content.logistics.chute.SmartChuteBlock;
import com.simibubi.create.content.logistics.crate.CreativeCrateBlock;
import com.simibubi.create.content.logistics.depot.DepotBlock;
import com.simibubi.create.content.logistics.depot.EjectorBlock;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock;
import com.simibubi.create.content.logistics.funnel.AndesiteFunnelBlock;
import com.simibubi.create.content.logistics.funnel.BeltFunnelBlock;
import com.simibubi.create.content.logistics.funnel.BrassFunnelBlock;
import com.simibubi.create.content.logistics.itemHatch.ItemHatchBlock;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportBlock;
import com.simibubi.create.content.logistics.packagePort.postbox.PostboxBlock;
import com.simibubi.create.content.logistics.packager.PackagerBlock;
import com.simibubi.create.content.logistics.packager.repackager.RepackagerBlock;
import com.simibubi.create.content.logistics.packagerLink.PackagerLinkBlock;
import com.simibubi.create.content.logistics.redstoneRequester.RedstoneRequesterBlock;
import com.simibubi.create.content.logistics.stockTicker.StockTickerBlock;
import com.simibubi.create.content.logistics.tableCloth.TableClothBlock;
import com.simibubi.create.content.logistics.tunnel.BeltTunnelBlock;
import com.simibubi.create.content.logistics.tunnel.BrassTunnelBlock;
import com.simibubi.create.content.logistics.vault.ItemVaultBlock;
import com.simibubi.create.content.materials.ExperienceBlock;
import com.simibubi.create.content.processing.basin.BasinBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.LitBlazeBurnerBlock;
import com.simibubi.create.content.redstone.RoseQuartzLampBlock;
import com.simibubi.create.content.redstone.analogLever.AnalogLeverBlock;
import com.simibubi.create.content.redstone.contact.RedstoneContactBlock;
import com.simibubi.create.content.redstone.deskBell.DeskBellBlock;
import com.simibubi.create.content.redstone.diodes.BrassDiodeBlock;
import com.simibubi.create.content.redstone.diodes.PoweredLatchBlock;
import com.simibubi.create.content.redstone.diodes.ToggleLatchBlock;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlock;
import com.simibubi.create.content.redstone.link.RedstoneLinkBlock;
import com.simibubi.create.content.redstone.link.controller.LecternControllerBlock;
import com.simibubi.create.content.redstone.nixieTube.NixieTubeBlock;
import com.simibubi.create.content.redstone.rail.ControllerRailBlock;
import com.simibubi.create.content.redstone.smartObserver.SmartObserverBlock;
import com.simibubi.create.content.redstone.thresholdSwitch.ThresholdSwitchBlock;
import com.simibubi.create.content.schematics.cannon.SchematicannonBlock;
import com.simibubi.create.content.schematics.table.SchematicTableBlock;
import com.simibubi.create.content.trains.bogey.StandardBogeyBlock;
import com.simibubi.create.content.trains.display.FlapDisplayBlock;
import com.simibubi.create.content.trains.observer.TrackObserverBlock;
import com.simibubi.create.content.trains.signal.SignalBlock;
import com.simibubi.create.content.trains.station.StationBlock;
import com.simibubi.create.content.trains.track.FakeTrackBlock;
import com.simibubi.create.content.trains.track.TrackBlock;
import com.simibubi.create.foundation.block.DyedBlockList;
import com.simibubi.create.foundation.block.WrenchableDirectionalBlock;
import com.simibubi.create.foundation.registry.entry.BlockEntry;
import com.simibubi.create.infrastructure.config.CStress;
import com.simibubi.create.infrastructure.fluids.FluidBlock;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ColorCollection;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;
import net.minecraft.world.level.block.WeatheringCopperCollection;
import net.minecraft.world.level.block.WeatheringCopperFullBlock;
import net.minecraft.world.level.block.WeatheringCopperSlabBlock;
import net.minecraft.world.level.block.WeatheringCopperStairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.sounds.BlockSoundSets;

@SuppressWarnings({"unchecked", "rawtypes"})
public class AllBlocks {
	public static final BlockEntry<CogWheelBlock> COGWHEEL = new BlockEntry<>((CogWheelBlock) register(
		AllBlockItemIds.COGWHEEL,
		CogWheelBlock::small,
		Properties.ofFullCopy(Blocks.ANDESITE).sound(BlockSoundSets.WOOD).mapColor(MapColor.DIRT)
	));
	public static final BlockEntry<CogWheelBlock> LARGE_COGWHEEL = new BlockEntry<>((CogWheelBlock) register(
		AllBlockItemIds.LARGE_COGWHEEL,
		CogWheelBlock::large,
		Properties.ofFullCopy(Blocks.ANDESITE).sound(BlockSoundSets.WOOD).mapColor(MapColor.DIRT)
	));
	@SuppressWarnings("deprecation")
	public static final BlockEntry<ShaftBlock> SHAFT = new BlockEntry<>((ShaftBlock) register(
		AllBlockItemIds.SHAFT,
		ShaftBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.METAL).forceSolidOff()
	));
	public static final BlockEntry<PoweredShaftBlock> POWERED_SHAFT = new BlockEntry<>((PoweredShaftBlock) register(
		AllBlockItemIds.POWERED_SHAFT,
		PoweredShaftBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.METAL).forceSolidOn()
	));
	public static final BlockEntry<GantryShaftBlock> GANTRY_SHAFT = new BlockEntry<>((GantryShaftBlock) register(
		AllBlockItemIds.GANTRY_SHAFT,
		GantryShaftBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.NETHER).forceSolidOn()
	));
	public static final BlockEntry<SteamEngineBlock> STEAM_ENGINE = new BlockEntry<>((SteamEngineBlock) register(
		AllBlockItemIds.STEAM_ENGINE,
		SteamEngineBlock::new,
		Properties.ofFullCopy(Blocks.COPPER_BLOCK.weathering().unaffected()).mapColor(MapColor.METAL).forceSolidOn()
	));
	public static final BlockEntry<SequencedGearshiftBlock> SEQUENCED_GEARSHIFT = new BlockEntry<>((SequencedGearshiftBlock) register(
		AllBlockItemIds.SEQUENCED_GEARSHIFT,
		SequencedGearshiftBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.TERRACOTTA_BROWN).noOcclusion()
	));
	public static final BlockEntry<GantryCarriageBlock> GANTRY_CARRIAGE = new BlockEntry<>((GantryCarriageBlock) register(
		AllBlockItemIds.GANTRY_CARRIAGE,
		GantryCarriageBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.PODZOL).noOcclusion()
	));
	public static final BlockEntry<CreativeMotorBlock> CREATIVE_MOTOR = new BlockEntry<>((CreativeMotorBlock) register(
		AllBlockItemIds.CREATIVE_MOTOR,
		CreativeMotorBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.COLOR_PURPLE).forceSolidOn()
	));
	public static final BlockEntry<SpeedControllerBlock> ROTATION_SPEED_CONTROLLER = new BlockEntry<>((SpeedControllerBlock) register(
		AllBlockItemIds.ROTATION_SPEED_CONTROLLER,
		SpeedControllerBlock::new,
		Properties.ofFullCopy(Blocks.GOLD_BLOCK).mapColor(MapColor.TERRACOTTA_YELLOW).noOcclusion()
	));
	public static final BlockEntry<GearboxBlock> GEARBOX = new BlockEntry<>((GearboxBlock) register(
		AllBlockItemIds.GEARBOX,
		GearboxBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.PODZOL).pushReaction(PushReaction.PUSH)
	));
	public static final BlockEntry<WaterWheelBlock> WATER_WHEEL = new BlockEntry<>((WaterWheelBlock) register(
		AllBlockItemIds.WATER_WHEEL,
		WaterWheelBlock::new,
		Properties.ofFullCopy(Blocks.STRIPPED_SPRUCE_WOOD).mapColor(MapColor.DIRT).noOcclusion()
	));
	public static final BlockEntry<LargeWaterWheelBlock> LARGE_WATER_WHEEL = new BlockEntry<>((LargeWaterWheelBlock) register(
		AllBlockItemIds.LARGE_WATER_WHEEL,
		LargeWaterWheelBlock::new,
		Properties.ofFullCopy(Blocks.STRIPPED_SPRUCE_WOOD).mapColor(MapColor.DIRT).noOcclusion()
	));
	public static final BlockEntry<WaterWheelStructuralBlock> WATER_WHEEL_STRUCTURAL = new BlockEntry<>((WaterWheelStructuralBlock) register(
		AllBlockItemIds.WATER_WHEEL_STRUCTURAL,
		WaterWheelStructuralBlock::new,
		Properties.ofFullCopy(Blocks.STRIPPED_SPRUCE_WOOD).mapColor(MapColor.DIRT).noOcclusion()
			.pushReaction(PushReaction.IMMOVEABLE)
	));
	public static final BlockEntry<CasingBlock> ANDESITE_CASING = new BlockEntry<>((CasingBlock) register(
		AllBlockItemIds.ANDESITE_CASING,
		CasingBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.PODZOL).sound(BlockSoundSets.WOOD)
	));
	public static final BlockEntry<CasingBlock> BRASS_CASING = new BlockEntry<>((CasingBlock) register(
		AllBlockItemIds.BRASS_CASING,
		CasingBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.TERRACOTTA_BROWN).sound(BlockSoundSets.WOOD)
	));
	public static final BlockEntry<CasingBlock> COPPER_CASING = new BlockEntry<>((CasingBlock) register(
		AllBlockItemIds.COPPER_CASING,
		CasingBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.TERRACOTTA_LIGHT_GRAY).sound(BlockSoundSets.COPPER)
	));
	public static final BlockEntry<CasingBlock> SHADOW_STEEL_CASING = new BlockEntry<>((CasingBlock) register(
		AllBlockItemIds.SHADOW_STEEL_CASING,
		CasingBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.COLOR_BLACK).sound(BlockSoundSets.WOOD)
	));
	public static final BlockEntry<CasingBlock> REFINED_RADIANCE_CASING = new BlockEntry<>((CasingBlock) register(
		AllBlockItemIds.REFINED_RADIANCE_CASING,
		CasingBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.SNOW).sound(BlockSoundSets.WOOD).lightLevel(_ -> 12)
	));
	public static final BlockEntry<CasingBlock> RAILWAY_CASING = new BlockEntry<>((CasingBlock) register(
		AllBlockItemIds.RAILWAY_CASING,
		CasingBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.TERRACOTTA_CYAN).sound(BlockSoundSets.NETHERITE_BLOCK)
	));
	public static final BlockEntry<ItemVaultBlock> ITEM_VAULT = new BlockEntry<>((ItemVaultBlock) register(
		AllBlockItemIds.ITEM_VAULT,
		ItemVaultBlock::new,
		Properties.ofFullCopy(Blocks.GOLD_BLOCK).sound(BlockSoundSets.NETHERITE_BLOCK).mapColor(MapColor.TERRACOTTA_BLUE)
			.explosionResistance(1200)
	));
	public static final BlockEntry<ArmBlock> MECHANICAL_ARM = new BlockEntry<>((ArmBlock) register(
		AllBlockItemIds.MECHANICAL_ARM,
		ArmBlock::new,
		Properties.ofFullCopy(Blocks.GOLD_BLOCK).mapColor(MapColor.TERRACOTTA_YELLOW)
	));
	public static final BlockEntry<DepotBlock> DEPOT = new BlockEntry<>((DepotBlock) register(
		AllBlockItemIds.DEPOT,
		DepotBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.COLOR_GRAY)
	));
	public static final BlockEntry<BeltBlock> BELT = new BlockEntry<>((BeltBlock) register(
		AllBlockItemIds.BELT,
		BeltBlock::new,
		Properties.of().sound(BlockSoundSets.WOOL).strength(0.8f).mapColor(MapColor.COLOR_GRAY)
	));
	public static final BlockEntry<ClutchBlock> CLUTCH = new BlockEntry<>((ClutchBlock) register(
		AllBlockItemIds.CLUTCH,
		ClutchBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.PODZOL)
	));
	public static final BlockEntry<GearshiftBlock> GEARSHIFT = new BlockEntry<>((GearshiftBlock) register(
		AllBlockItemIds.GEARSHIFT,
		GearshiftBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.PODZOL)
	));
	public static final BlockEntry<ChainDriveBlock> ENCASED_CHAIN_DRIVE = new BlockEntry<>((ChainDriveBlock) register(
		AllBlockItemIds.ENCASED_CHAIN_DRIVE,
		ChainDriveBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.PODZOL)
	));
	public static final BlockEntry<ChainGearshiftBlock> ADJUSTABLE_CHAIN_GEARSHIFT = new BlockEntry<>((ChainGearshiftBlock) register(
		AllBlockItemIds.ADJUSTABLE_CHAIN_GEARSHIFT,
		ChainGearshiftBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.NETHER)
	));
	public static final BlockEntry<ChainConveyorBlock> CHAIN_CONVEYOR = new BlockEntry<>((ChainConveyorBlock) register(
		AllBlockItemIds.CHAIN_CONVEYOR,
		ChainConveyorBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.PODZOL).noOcclusion()
	));
	public static final BlockEntry<EncasedShaftBlock> ANDESITE_ENCASED_SHAFT = new BlockEntry<>((EncasedShaftBlock) register(
		AllBlockItemIds.ANDESITE_ENCASED_SHAFT,
		EncasedShaftBlock::andesite,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.PODZOL)
	));
	public static final BlockEntry<EncasedShaftBlock> BRASS_ENCASED_SHAFT = new BlockEntry<>((EncasedShaftBlock) register(
		AllBlockItemIds.BRASS_ENCASED_SHAFT,
		EncasedShaftBlock::brass,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.TERRACOTTA_BROWN)
	));
	public static final BlockEntry<EncasedCogwheelBlock> ANDESITE_ENCASED_COGWHEEL = new BlockEntry<>((EncasedCogwheelBlock) register(
		AllBlockItemIds.ANDESITE_ENCASED_COGWHEEL,
		p -> new EncasedCogwheelBlock(p, false, ANDESITE_CASING.get()),
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.PODZOL)
	));
	public static final BlockEntry<EncasedCogwheelBlock> BRASS_ENCASED_COGWHEEL = new BlockEntry<>((EncasedCogwheelBlock) register(
		AllBlockItemIds.BRASS_ENCASED_COGWHEEL,
		p -> new EncasedCogwheelBlock(p, false, BRASS_CASING.get()),
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.TERRACOTTA_BROWN)
	));
	public static final BlockEntry<EncasedCogwheelBlock> ANDESITE_ENCASED_LARGE_COGWHEEL = new BlockEntry<>((EncasedCogwheelBlock) register(
		AllBlockItemIds.ANDESITE_ENCASED_LARGE_COGWHEEL,
		p -> new EncasedCogwheelBlock(p, true, ANDESITE_CASING.get()),
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.PODZOL)
	));
	public static final BlockEntry<EncasedCogwheelBlock> BRASS_ENCASED_LARGE_COGWHEEL = new BlockEntry<>((EncasedCogwheelBlock) register(
		AllBlockItemIds.BRASS_ENCASED_LARGE_COGWHEEL,
		p -> new EncasedCogwheelBlock(p, true, BRASS_CASING.get()),
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.TERRACOTTA_BROWN)
	));
	public static final BlockEntry<HandCrankBlock> HAND_CRANK = new BlockEntry<>((HandCrankBlock) register(
		AllBlockItemIds.HAND_CRANK,
		HandCrankBlock::new,
		Properties.ofFullCopy(Blocks.STRIPPED_SPRUCE_WOOD).mapColor(MapColor.PODZOL)
	));
	public static final BlockEntry<ValveHandleBlock> COPPER_VALVE_HANDLE = new BlockEntry<>((ValveHandleBlock) register(
		AllBlockItemIds.COPPER_VALVE_HANDLE,
		ValveHandleBlock::copper,
		Properties.ofFullCopy(Blocks.COPPER_BLOCK.weathering().unaffected()).mapColor(MapColor.TERRACOTTA_LIGHT_GRAY)
	));
	public static final ColorCollection<ValveHandleBlock> VALVE_HANDLE = (ColorCollection) ColorCollection.registerBlocks(
		AllBlockItemIds.VALVE_HANDLE,
		Blocks::register,
		ValveHandleBlock::new,
		color -> Properties.ofFullCopy(Blocks.COPPER_BLOCK.weathering().unaffected()).mapColor(MapColor.DYE_TO_DEFAULT_COLOR.pick(color))
	);
	public static final BlockEntry<RadialChassisBlock> RADIAL_CHASSIS = new BlockEntry<>((RadialChassisBlock) register(
		AllBlockItemIds.RADIAL_CHASSIS,
		RadialChassisBlock::new,
		Properties.ofFullCopy(Blocks.STRIPPED_SPRUCE_WOOD).mapColor(MapColor.DIRT)
	));
	public static final BlockEntry<LinearChassisBlock> LINEAR_CHASSIS = new BlockEntry<>((LinearChassisBlock) register(
		AllBlockItemIds.LINEAR_CHASSIS,
		LinearChassisBlock::new,
		Properties.ofFullCopy(Blocks.STRIPPED_SPRUCE_WOOD).mapColor(MapColor.TERRACOTTA_BROWN)
	));
	public static final BlockEntry<LinearChassisBlock> SECONDARY_LINEAR_CHASSIS = new BlockEntry<>((LinearChassisBlock) register(
		AllBlockItemIds.SECONDARY_LINEAR_CHASSIS,
		LinearChassisBlock::new,
		Properties.ofFullCopy(Blocks.STRIPPED_SPRUCE_WOOD).mapColor(MapColor.PODZOL)
	));
	public static final BlockEntry<WindmillBearingBlock> WINDMILL_BEARING = new BlockEntry<>((WindmillBearingBlock) register(
		AllBlockItemIds.WINDMILL_BEARING,
		WindmillBearingBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.PODZOL).noOcclusion()
	));
	public static final BlockEntry<MechanicalBearingBlock> MECHANICAL_BEARING = new BlockEntry<>((MechanicalBearingBlock) register(
		AllBlockItemIds.MECHANICAL_BEARING,
		MechanicalBearingBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.PODZOL).noOcclusion()
	));
	public static final BlockEntry<MechanicalPistonBlock> MECHANICAL_PISTON = new BlockEntry<>((MechanicalPistonBlock) register(
		AllBlockItemIds.MECHANICAL_PISTON,
		MechanicalPistonBlock::normal,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.PODZOL).noOcclusion()
	));
	public static final BlockEntry<MechanicalPistonBlock> STICKY_MECHANICAL_PISTON = new BlockEntry<>((MechanicalPistonBlock) register(
		AllBlockItemIds.STICKY_MECHANICAL_PISTON,
		MechanicalPistonBlock::sticky,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.PODZOL).noOcclusion()
	));
	public static final BlockEntry<MechanicalPistonHeadBlock> MECHANICAL_PISTON_HEAD = new BlockEntry<>((MechanicalPistonHeadBlock) register(
		AllBlockItemIds.MECHANICAL_PISTON_HEAD,
		MechanicalPistonHeadBlock::new,
		Properties.ofFullCopy(Blocks.PISTON_HEAD)
			.overrideLootTable(Optional.of(ResourceKey.create(
				Registries.LOOT_TABLE,
				Identifier.fromNamespaceAndPath(Create.ID, "blocks/mechanical_piston_head")
			))).mapColor(MapColor.DIRT).pushReaction(PushReaction.PUSH_PULL)
	));
	public static final BlockEntry<PistonExtensionPoleBlock> PISTON_EXTENSION_POLE = new BlockEntry<>((PistonExtensionPoleBlock) register(
		AllBlockItemIds.PISTON_EXTENSION_POLE,
		PistonExtensionPoleBlock::new,
		Properties.ofFullCopy(Blocks.PISTON_HEAD)
			.overrideLootTable(Optional.of(ResourceKey.create(
				Registries.LOOT_TABLE,
				Identifier.fromNamespaceAndPath(Create.ID, "blocks/piston_extension_pole")
			))).sound(BlockSoundSets.SCAFFOLDING).mapColor(MapColor.DIRT).pushReaction(PushReaction.PUSH_PULL).forceSolidOn()
	));
	public static final BlockEntry<SailBlock> SAIL_FRAME = new BlockEntry<>((SailBlock) register(
		AllBlockItemIds.SAIL_FRAME,
		SailBlock::frame,
		Properties.ofFullCopy(Blocks.STRIPPED_SPRUCE_WOOD).mapColor(MapColor.DIRT).sound(BlockSoundSets.SCAFFOLDING)
			.noOcclusion()
	));
	public static final ColorCollection<SailBlock> SAIL = (ColorCollection) ColorCollection.registerBlocks(
		AllBlockItemIds.SAIL,
		Blocks::register,
		SailBlock::new,
		color -> Properties.ofFullCopy(Blocks.STRIPPED_SPRUCE_WOOD).sound(BlockSoundSets.SCAFFOLDING).noOcclusion()
			.bounceRestitution(0.26f).mapColor(MapColor.DYE_TO_DEFAULT_COLOR.pick(color))
	);
	@SuppressWarnings("deprecation")
	public static final BlockEntry<FluidPipeBlock> FLUID_PIPE = new BlockEntry<>((FluidPipeBlock) register(
		AllBlockItemIds.FLUID_PIPE,
		FluidPipeBlock::new,
		Properties.ofFullCopy(Blocks.COPPER_BLOCK.weathering().unaffected()).forceSolidOff()
	));
	public static final BlockEntry<EncasedPipeBlock> ENCASED_FLUID_PIPE = new BlockEntry<>((EncasedPipeBlock) register(
		AllBlockItemIds.ENCASED_FLUID_PIPE,
		EncasedPipeBlock::copper,
		Properties.ofFullCopy(Blocks.COPPER_BLOCK.weathering().unaffected()).mapColor(MapColor.TERRACOTTA_LIGHT_GRAY)
			.noOcclusion()
	));
	public static final BlockEntry<GlassFluidPipeBlock> GLASS_FLUID_PIPE = new BlockEntry<>((GlassFluidPipeBlock) register(
		AllBlockItemIds.GLASS_FLUID_PIPE,
		GlassFluidPipeBlock::new,
		Properties.ofFullCopy(Blocks.COPPER_BLOCK.weathering().unaffected()).noOcclusion()
	));
	public static final BlockEntry<PumpBlock> MECHANICAL_PUMP = new BlockEntry<>((PumpBlock) register(
		AllBlockItemIds.MECHANICAL_PUMP,
		PumpBlock::new,
		Properties.ofFullCopy(Blocks.COPPER_BLOCK.weathering().unaffected()).mapColor(MapColor.STONE)
	));
	public static final BlockEntry<BlazeBurnerBlock> BLAZE_BURNER = new BlockEntry<>((BlazeBurnerBlock) register(
		AllBlockItemIds.BLAZE_BURNER,
		BlazeBurnerBlock::new,
		Properties.ofFullCopy(Blocks.GOLD_BLOCK).mapColor(MapColor.COLOR_GRAY).lightLevel(BlazeBurnerBlock::getLight)
	));
	public static final BlockEntry<LitBlazeBurnerBlock> LIT_BLAZE_BURNER = new BlockEntry<>((LitBlazeBurnerBlock) register(
		AllBlockItemIds.LIT_BLAZE_BURNER,
		LitBlazeBurnerBlock::new,
		Properties.ofFullCopy(Blocks.GOLD_BLOCK).mapColor(MapColor.COLOR_LIGHT_GRAY)
			.lightLevel(LitBlazeBurnerBlock::getLight)
	));
	public static final BlockEntry<FluidTankBlock> FLUID_TANK = new BlockEntry<>((FluidTankBlock) register(
		AllBlockItemIds.FLUID_TANK,
		FluidTankBlock::regular,
		Properties.ofFullCopy(Blocks.COPPER_BLOCK.weathering().unaffected()).noOcclusion()
			.isRedstoneConductor((_, _, _) -> true).lightLevel(FluidTankBlock::getLight)
	));
	public static final BlockEntry<FluidTankBlock> CREATIVE_FLUID_TANK = new BlockEntry<>((FluidTankBlock) register(
		AllBlockItemIds.CREATIVE_FLUID_TANK,
		FluidTankBlock::creative,
		Properties.ofFullCopy(Blocks.COPPER_BLOCK.weathering().unaffected()).noOcclusion()
			.mapColor(MapColor.COLOR_PURPLE)
	));
	public static final BlockEntry<MechanicalPressBlock> MECHANICAL_PRESS = new BlockEntry<>((MechanicalPressBlock) register(
		AllBlockItemIds.MECHANICAL_PRESS,
		MechanicalPressBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.PODZOL).noOcclusion()
	));
	public static final BlockEntry<EjectorBlock> WEIGHTED_EJECTOR = new BlockEntry<>((EjectorBlock) register(
		AllBlockItemIds.WEIGHTED_EJECTOR,
		EjectorBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.COLOR_GRAY).noOcclusion()
	));
	public static final BlockEntry<PulleyBlock> ROPE_PULLEY = new BlockEntry<>((PulleyBlock) register(
		AllBlockItemIds.ROPE_PULLEY,
		PulleyBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.PODZOL).noOcclusion()
	));
	public static final BlockEntry<RopeBlock> ROPE = new BlockEntry<>((RopeBlock) register(
		AllBlockItemIds.ROPE,
		RopeBlock::new,
		Properties.of().sound(BlockSoundSets.WOOL).mapColor(MapColor.COLOR_BROWN).pushReaction(PushReaction.IMMOVEABLE)
	));
	public static final BlockEntry<MagnetBlock> PULLEY_MAGNET = new BlockEntry<>((MagnetBlock) register(
		AllBlockItemIds.PULLEY_MAGNET,
		MagnetBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).pushReaction(PushReaction.IMMOVEABLE)
	));
	public static final BlockEntry<MillstoneBlock> MILLSTONE = new BlockEntry<>((MillstoneBlock) register(
		AllBlockItemIds.MILLSTONE,
		MillstoneBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.METAL)
	));
	public static final BlockEntry<EncasedFanBlock> ENCASED_FAN = new BlockEntry<>((EncasedFanBlock) register(
		AllBlockItemIds.ENCASED_FAN,
		EncasedFanBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.PODZOL)
	));
	public static final BlockEntry<PeculiarBellBlock> PECULIAR_BELL = new BlockEntry<>((PeculiarBellBlock) register(
		AllBlockItemIds.PECULIAR_BELL,
		PeculiarBellBlock::new,
		Properties.ofFullCopy(Blocks.GOLD_BLOCK).mapColor(MapColor.GOLD).sound(BlockSoundSets.ANVIL).noOcclusion()
			.forceSolidOn()
	));
	public static final BlockEntry<HauntedBellBlock> HAUNTED_BELL = new BlockEntry<>((HauntedBellBlock) register(
		AllBlockItemIds.HAUNTED_BELL,
		HauntedBellBlock::new,
		Properties.ofFullCopy(Blocks.GOLD_BLOCK).mapColor(MapColor.SAND).sound(BlockSoundSets.ANVIL).noOcclusion()
			.forceSolidOn()
	));
	public static final BlockEntry<Block> INDUSTRIAL_IRON_BLOCK = new BlockEntry<>(register(
		AllBlockItemIds.INDUSTRIAL_IRON_BLOCK,
		Properties.ofFullCopy(Blocks.GOLD_BLOCK).mapColor(MapColor.COLOR_GRAY).sound(BlockSoundSets.NETHERITE_BLOCK)
			.requiresCorrectToolForDrops()
	));
	public static final BlockEntry<Block> WEATHERED_IRON_BLOCK = new BlockEntry<>(register(
		AllBlockItemIds.WEATHERED_IRON_BLOCK,
		Properties.ofFullCopy(Blocks.GOLD_BLOCK).mapColor(MapColor.COLOR_GRAY).sound(BlockSoundSets.NETHERITE_BLOCK)
			.requiresCorrectToolForDrops()
	));
	public static final BlockEntry<WindowBlock> INDUSTRIAL_IRON_WINDOW = new BlockEntry<>((WindowBlock) register(
		AllBlockItemIds.INDUSTRIAL_IRON_WINDOW,
		WindowBlock::new,
		Properties.ofFullCopy(Blocks.GLASS).isValidSpawn(Blocks::never).isRedstoneConductor(Blocks::never)
			.isSuffocating(Blocks::never).mapColor(MapColor.COLOR_GRAY)
	));
	public static final BlockEntry<ConnectedGlassPaneBlock> INDUSTRIAL_IRON_WINDOW_PANE = new BlockEntry<>((ConnectedGlassPaneBlock) register(
		AllBlockItemIds.INDUSTRIAL_IRON_WINDOW_PANE,
		ConnectedGlassPaneBlock::new,
		Properties.ofFullCopy(Blocks.GLASS_PANE).mapColor(MapColor.COLOR_GRAY)
	));
	public static final BlockEntry<WindowBlock> WEATHERED_IRON_WINDOW = new BlockEntry<>((WindowBlock) register(
		AllBlockItemIds.WEATHERED_IRON_WINDOW,
		WindowBlock::translucent,
		Properties.ofFullCopy(Blocks.GLASS).isValidSpawn(Blocks::never).isRedstoneConductor(Blocks::never)
			.isSuffocating(Blocks::never).mapColor(MapColor.TERRACOTTA_LIGHT_GRAY)
	));
	public static final BlockEntry<ConnectedGlassPaneBlock> WEATHERED_IRON_WINDOW_PANE = new BlockEntry<>((ConnectedGlassPaneBlock) register(
		AllBlockItemIds.WEATHERED_IRON_WINDOW_PANE,
		ConnectedGlassPaneBlock::new,
		Properties.ofFullCopy(Blocks.GLASS_PANE).mapColor(MapColor.TERRACOTTA_LIGHT_GRAY)
	));
	public static final BlockEntry<SawBlock> MECHANICAL_SAW = new BlockEntry<>((SawBlock) register(
		AllBlockItemIds.MECHANICAL_SAW,
		SawBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.PODZOL)
	));
	public static final BlockEntry<BasinBlock> BASIN = new BlockEntry<>((BasinBlock) register(
		AllBlockItemIds.BASIN,
		BasinBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.COLOR_GRAY).sound(BlockSoundSets.NETHERITE_BLOCK)
	));
	public static final BlockEntry<AndesiteFunnelBlock> ANDESITE_FUNNEL = new BlockEntry<>((AndesiteFunnelBlock) register(
		AllBlockItemIds.ANDESITE_FUNNEL,
		AndesiteFunnelBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.STONE)
	));
	public static final BlockEntry<BeltFunnelBlock> ANDESITE_BELT_FUNNEL = new BlockEntry<>((BeltFunnelBlock) register(
		AllBlockItemIds.ANDESITE_BELT_FUNNEL,
		BeltFunnelBlock::andesite,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.STONE)
	));
	public static final BlockEntry<BrassFunnelBlock> BRASS_FUNNEL = new BlockEntry<>((BrassFunnelBlock) register(
		AllBlockItemIds.BRASS_FUNNEL,
		BrassFunnelBlock::new,
		Properties.ofFullCopy(Blocks.GOLD_BLOCK).mapColor(MapColor.TERRACOTTA_YELLOW)
	));
	public static final BlockEntry<BeltFunnelBlock> BRASS_BELT_FUNNEL = new BlockEntry<>((BeltFunnelBlock) register(
		AllBlockItemIds.BRASS_BELT_FUNNEL,
		BeltFunnelBlock::brass,
		Properties.ofFullCopy(Blocks.GOLD_BLOCK).mapColor(MapColor.TERRACOTTA_YELLOW)
	));
	public static final BlockEntry<BeltTunnelBlock> ANDESITE_TUNNEL = new BlockEntry<>((BeltTunnelBlock) register(
		AllBlockItemIds.ANDESITE_TUNNEL,
		BeltTunnelBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.STONE).noOcclusion()
	));
	public static final BlockEntry<BrassTunnelBlock> BRASS_TUNNEL = new BlockEntry<>((BrassTunnelBlock) register(
		AllBlockItemIds.BRASS_TUNNEL,
		BrassTunnelBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.TERRACOTTA_YELLOW).noOcclusion()
	));
	public static final BlockEntry<ChuteBlock> CHUTE = new BlockEntry<>((ChuteBlock) register(
		AllBlockItemIds.CHUTE,
		ChuteBlock::new,
		Properties.ofFullCopy(Blocks.GOLD_BLOCK).mapColor(MapColor.COLOR_GRAY).sound(BlockSoundSets.NETHERITE_BLOCK)
			.noOcclusion().isSuffocating(Blocks::never)
	));
	public static final BlockEntry<SmartChuteBlock> SMART_CHUTE = new BlockEntry<>((SmartChuteBlock) register(
		AllBlockItemIds.SMART_CHUTE,
		SmartChuteBlock::new,
		Properties.ofFullCopy(Blocks.GOLD_BLOCK).mapColor(MapColor.COLOR_GRAY).sound(BlockSoundSets.NETHERITE_BLOCK)
			.noOcclusion().isSuffocating(Blocks::never).isRedstoneConductor(Blocks::never)
	));
	public static final BlockEntry<ControllerRailBlock> CONTROLLER_RAIL = new BlockEntry<>((ControllerRailBlock) register(
		AllBlockItemIds.CONTROLLER_RAIL,
		ControllerRailBlock::new,
		Properties.ofFullCopy(Blocks.POWERED_RAIL).mapColor(MapColor.STONE)
	));
	public static final BlockEntry<CartAssemblerBlock> CART_ASSEMBLER = new BlockEntry<>((CartAssemblerBlock) register(
		AllBlockItemIds.CART_ASSEMBLER,
		CartAssemblerBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.COLOR_GRAY).noOcclusion()
			.pushReaction(PushReaction.IMMOVEABLE)
	));
	public static final BlockEntry<MinecartAnchorBlock> MINECART_ANCHOR = new BlockEntry<>((MinecartAnchorBlock) register(
		AllBlockItemIds.MINECART_ANCHOR,
		MinecartAnchorBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE)
	));
	public static final BlockEntry<PloughBlock> MECHANICAL_PLOUGH = new BlockEntry<>((PloughBlock) register(
		AllBlockItemIds.MECHANICAL_PLOUGH,
		PloughBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.COLOR_GRAY).forceSolidOn()
	));
	public static final BlockEntry<HarvesterBlock> MECHANICAL_HARVESTER = new BlockEntry<>((HarvesterBlock) register(
		AllBlockItemIds.MECHANICAL_HARVESTER,
		HarvesterBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.METAL).forceSolidOn()
	));
	public static final BlockEntry<PortableStorageInterfaceBlock> PORTABLE_FLUID_INTERFACE = new BlockEntry<>((PortableStorageInterfaceBlock) register(
		AllBlockItemIds.PORTABLE_FLUID_INTERFACE,
		PortableStorageInterfaceBlock::forFluids,
		Properties.ofFullCopy(Blocks.COPPER_BLOCK.weathering().unaffected()).mapColor(MapColor.TERRACOTTA_LIGHT_GRAY)
	));
	public static final BlockEntry<PortableStorageInterfaceBlock> PORTABLE_STORAGE_INTERFACE = new BlockEntry<>((PortableStorageInterfaceBlock) register(
		AllBlockItemIds.PORTABLE_STORAGE_INTERFACE,
		PortableStorageInterfaceBlock::forItems,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.PODZOL)
	));
	public static final BlockEntry<GaugeBlock> SPEEDOMETER = new BlockEntry<>((GaugeBlock) register(
		AllBlockItemIds.SPEEDOMETER,
		GaugeBlock::speed,
		Properties.ofFullCopy(Blocks.STRIPPED_SPRUCE_WOOD).mapColor(MapColor.PODZOL)
	));
	public static final BlockEntry<GaugeBlock> STRESSOMETER = new BlockEntry<>((GaugeBlock) register(
		AllBlockItemIds.STRESSOMETER,
		GaugeBlock::stress,
		Properties.ofFullCopy(Blocks.STRIPPED_SPRUCE_WOOD).mapColor(MapColor.PODZOL)
	));
	public static final BlockEntry<CuckooClockBlock> CUCKOO_CLOCK = new BlockEntry<>((CuckooClockBlock) register(
		AllBlockItemIds.CUCKOO_CLOCK,
		CuckooClockBlock::regular,
		Properties.ofFullCopy(Blocks.STRIPPED_SPRUCE_WOOD).mapColor(MapColor.TERRACOTTA_YELLOW)
	));
	public static final BlockEntry<CuckooClockBlock> MYSTERIOUS_CUCKOO_CLOCK = new BlockEntry<>((CuckooClockBlock) register(
		AllBlockItemIds.MYSTERIOUS_CUCKOO_CLOCK,
		CuckooClockBlock::mysterious,
		Properties.ofFullCopy(Blocks.STRIPPED_SPRUCE_WOOD).mapColor(MapColor.TERRACOTTA_YELLOW)
	));
	public static final BlockEntry<MechanicalMixerBlock> MECHANICAL_MIXER = new BlockEntry<>((MechanicalMixerBlock) register(
		AllBlockItemIds.MECHANICAL_MIXER,
		MechanicalMixerBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.STONE).noOcclusion()
	));
	public static final BlockEntry<HosePulleyBlock> HOSE_PULLEY = new BlockEntry<>((HosePulleyBlock) register(
		AllBlockItemIds.HOSE_PULLEY,
		HosePulleyBlock::new,
		Properties.ofFullCopy(Blocks.COPPER_BLOCK.weathering().unaffected()).mapColor(MapColor.STONE).noOcclusion()
	));
	public static final BlockEntry<SpoutBlock> SPOUT = new BlockEntry<>((SpoutBlock) register(
		AllBlockItemIds.SPOUT,
		SpoutBlock::new,
		Properties.ofFullCopy(Blocks.COPPER_BLOCK.weathering().unaffected())
	));
	public static final BlockEntry<ItemDrainBlock> ITEM_DRAIN = new BlockEntry<>((ItemDrainBlock) register(
		AllBlockItemIds.ITEM_DRAIN,
		ItemDrainBlock::new,
		Properties.ofFullCopy(Blocks.COPPER_BLOCK.weathering().unaffected())
	));
	public static final BlockEntry<WhistleBlock> STEAM_WHISTLE = new BlockEntry<>((WhistleBlock) register(
		AllBlockItemIds.STEAM_WHISTLE,
		WhistleBlock::new,
		Properties.ofFullCopy(Blocks.COPPER_BLOCK.weathering().unaffected()).mapColor(MapColor.GOLD)
	));
	public static final BlockEntry<WhistleExtenderBlock> STEAM_WHISTLE_EXTENSION = new BlockEntry<>((WhistleExtenderBlock) register(
		AllBlockItemIds.STEAM_WHISTLE_EXTENSION,
		WhistleExtenderBlock::new,
		Properties.ofFullCopy(Blocks.COPPER_BLOCK.weathering().unaffected()).mapColor(MapColor.GOLD).forceSolidOn()
	));
	public static final BlockEntry<BacktankBlock> COPPER_BACKTANK = new BlockEntry<>((BacktankBlock) register(
		AllBlockItemIds.COPPER_BACKTANK,
		BacktankBlock::new,
		Properties.ofFullCopy(Blocks.COPPER_BLOCK.weathering().unaffected())
	));
	public static final BlockEntry<BacktankBlock> NETHERITE_BACKTANK = new BlockEntry<>((BacktankBlock) register(
		AllBlockItemIds.NETHERITE_BACKTANK,
		BacktankBlock::new,
		Properties.ofFullCopy(Blocks.NETHERITE_BLOCK)
	));
	public static final BlockEntry<DeployerBlock> DEPLOYER = new BlockEntry<>((DeployerBlock) register(
		AllBlockItemIds.DEPLOYER,
		DeployerBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.PODZOL).noOcclusion()
	));
	public static final BlockEntry<TurntableBlock> TURNTABLE = new BlockEntry<>((TurntableBlock) register(
		AllBlockItemIds.TURNTABLE,
		TurntableBlock::new,
		Properties.ofFullCopy(Blocks.STRIPPED_SPRUCE_WOOD).mapColor(MapColor.PODZOL)
	));
	public static final BlockEntry<DrillBlock> MECHANICAL_DRILL = new BlockEntry<>((DrillBlock) register(
		AllBlockItemIds.MECHANICAL_DRILL,
		DrillBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.PODZOL)
	));
	public static final BlockEntry<ClockworkBearingBlock> CLOCKWORK_BEARING = new BlockEntry<>((ClockworkBearingBlock) register(
		AllBlockItemIds.CLOCKWORK_BEARING,
		ClockworkBearingBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.TERRACOTTA_BROWN).noOcclusion()
	));
	public static final BlockEntry<CrushingWheelBlock> CRUSHING_WHEEL = new BlockEntry<>((CrushingWheelBlock) register(
		AllBlockItemIds.CRUSHING_WHEEL,
		CrushingWheelBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.METAL).noOcclusion()
	));
	public static final BlockEntry<CrushingWheelControllerBlock> CRUSHING_WHEEL_CONTROLLER = new BlockEntry<>((CrushingWheelControllerBlock) register(
		AllBlockItemIds.CRUSHING_WHEEL_CONTROLLER,
		CrushingWheelControllerBlock::new,
		Properties.of().mapColor(MapColor.STONE).noOcclusion().noLootTable().air().noCollision()
			.pushReaction(PushReaction.IMMOVEABLE)
	));
	public static final BlockEntry<Block> RAW_ZINC_BLOCK = new BlockEntry<>(register(
		AllBlockItemIds.RAW_ZINC_BLOCK,
		Properties.ofFullCopy(Blocks.RAW_GOLD_BLOCK).mapColor(MapColor.GLOW_LICHEN).requiresCorrectToolForDrops()
	));
	public static final BlockEntry<Block> ZINC_BLOCK = new BlockEntry<>(register(
		AllBlockItemIds.ZINC_BLOCK,
		Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.GLOW_LICHEN).requiresCorrectToolForDrops()
	));
	public static final BlockEntry<Block> ZINC_ORE = new BlockEntry<>(register(
		AllBlockItemIds.ZINC_ORE,
		Properties.ofFullCopy(Blocks.GOLD_ORE).mapColor(MapColor.METAL).requiresCorrectToolForDrops()
			.sound(BlockSoundSets.STONE)
	));
	public static final BlockEntry<Block> DEEPSLATE_ZINC_ORE = new BlockEntry<>(register(
		AllBlockItemIds.DEEPSLATE_ZINC_ORE,
		Properties.ofFullCopy(Blocks.DEEPSLATE_GOLD_ORE).mapColor(MapColor.STONE).requiresCorrectToolForDrops()
			.sound(BlockSoundSets.DEEPSLATE)
	));
	public static final BlockEntry<Block> BRASS_BLOCK = new BlockEntry<>(register(
		AllBlockItemIds.BRASS_BLOCK,
		Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.TERRACOTTA_YELLOW).requiresCorrectToolForDrops()
	));
	public static final BlockEntry<FlapDisplayBlock> DISPLAY_BOARD = new BlockEntry<>((FlapDisplayBlock) register(
		AllBlockItemIds.DISPLAY_BOARD,
		FlapDisplayBlock::new,
		Properties.ofFullCopy(Blocks.GOLD_BLOCK).mapColor(MapColor.COLOR_GRAY)
	));
	public static final BlockEntry<ClipboardBlock> CLIPBOARD = new BlockEntry<>((ClipboardBlock) register(
		AllBlockItemIds.CLIPBOARD,
		ClipboardBlock::new,
		Properties.ofFullCopy(Blocks.STRIPPED_SPRUCE_WOOD).forceSolidOn()
	));
	public static final BlockEntry<DisplayLinkBlock> DISPLAY_LINK = new BlockEntry<>((DisplayLinkBlock) register(
		AllBlockItemIds.DISPLAY_LINK,
		DisplayLinkBlock::new,
		Properties.ofFullCopy(Blocks.GOLD_BLOCK).mapColor(MapColor.TERRACOTTA_BROWN)
	));
	public static final ColorCollection<NixieTubeBlock> NIXIE_TUBE = (ColorCollection) ColorCollection.registerBlocks(
		AllBlockItemIds.NIXIE_TUBE,
		Blocks::register,
		NixieTubeBlock::new,
		color -> Properties.ofFullCopy(Blocks.GOLD_BLOCK).lightLevel(_ -> 5).forceSolidOn()
			.mapColor(MapColor.DYE_TO_DEFAULT_COLOR.pick(color))
	);
	public static final BlockEntry<BracketBlock> WOODEN_BRACKET = new BlockEntry<>((BracketBlock) register(
		AllBlockItemIds.WOODEN_BRACKET,
		BracketBlock::new,
		Properties.of().sound(BlockSoundSets.SCAFFOLDING)
	));
	public static final BlockEntry<BracketBlock> METAL_BRACKET = new BlockEntry<>((BracketBlock) register(
		AllBlockItemIds.METAL_BRACKET,
		BracketBlock::new,
		Properties.of().sound(BlockSoundSets.NETHERITE_BLOCK)
	));
	public static final BlockEntry<GirderBlock> METAL_GIRDER = new BlockEntry<>((GirderBlock) register(
		AllBlockItemIds.METAL_GIRDER,
		GirderBlock::new,
		Properties.ofFullCopy(Blocks.GOLD_BLOCK).mapColor(MapColor.COLOR_GRAY).sound(BlockSoundSets.NETHERITE_BLOCK)
	));
	public static final BlockEntry<GirderEncasedShaftBlock> METAL_GIRDER_ENCASED_SHAFT = new BlockEntry<>((GirderEncasedShaftBlock) register(
		AllBlockItemIds.METAL_GIRDER_ENCASED_SHAFT,
		GirderEncasedShaftBlock::new,
		Properties.ofFullCopy(Blocks.GOLD_BLOCK).mapColor(MapColor.COLOR_GRAY).sound(BlockSoundSets.NETHERITE_BLOCK)
	));
	public static final BlockEntry<FluidValveBlock> FLUID_VALVE = new BlockEntry<>((FluidValveBlock) register(
		AllBlockItemIds.FLUID_VALVE,
		FluidValveBlock::new,
		Properties.ofFullCopy(Blocks.COPPER_BLOCK.weathering().unaffected()).mapColor(MapColor.COLOR_GRAY)
			.sound(BlockSoundSets.NETHERITE_BLOCK)
	));
	public static final BlockEntry<SmartFluidPipeBlock> SMART_FLUID_PIPE = new BlockEntry<>((SmartFluidPipeBlock) register(
		AllBlockItemIds.SMART_FLUID_PIPE,
		SmartFluidPipeBlock::new,
		Properties.ofFullCopy(Blocks.COPPER_BLOCK.weathering().unaffected()).mapColor(MapColor.TERRACOTTA_YELLOW)
	));
	public static final BlockEntry<AnalogLeverBlock> ANALOG_LEVER = new BlockEntry<>((AnalogLeverBlock) register(
		AllBlockItemIds.ANALOG_LEVER,
		AnalogLeverBlock::new,
		Properties.ofFullCopy(Blocks.LEVER)
	));
	public static final BlockEntry<RedstoneContactBlock> REDSTONE_CONTACT = new BlockEntry<>((RedstoneContactBlock) register(
		AllBlockItemIds.REDSTONE_CONTACT,
		RedstoneContactBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.COLOR_GRAY)
	));
	public static final BlockEntry<RedstoneLinkBlock> REDSTONE_LINK = new BlockEntry<>((RedstoneLinkBlock) register(
		AllBlockItemIds.REDSTONE_LINK,
		RedstoneLinkBlock::new,
		Properties.ofFullCopy(Blocks.STRIPPED_SPRUCE_WOOD).mapColor(MapColor.TERRACOTTA_BROWN).forceSolidOn()
	));
	public static final BlockEntry<BrassDiodeBlock> PULSE_REPEATER = new BlockEntry<>((BrassDiodeBlock) register(
		AllBlockItemIds.PULSE_REPEATER,
		BrassDiodeBlock::new,
		Properties.ofFullCopy(Blocks.REPEATER)
	));
	public static final BlockEntry<BrassDiodeBlock> PULSE_EXTENDER = new BlockEntry<>((BrassDiodeBlock) register(
		AllBlockItemIds.PULSE_EXTENDER,
		BrassDiodeBlock::new,
		Properties.ofFullCopy(Blocks.REPEATER)
	));
	public static final BlockEntry<BrassDiodeBlock> PULSE_TIMER = new BlockEntry<>((BrassDiodeBlock) register(
		AllBlockItemIds.PULSE_TIMER,
		BrassDiodeBlock::new,
		Properties.ofFullCopy(Blocks.REPEATER)
	));
	public static final BlockEntry<PoweredLatchBlock> POWERED_LATCH = new BlockEntry<>((PoweredLatchBlock) register(
		AllBlockItemIds.POWERED_LATCH,
		PoweredLatchBlock::new,
		Properties.ofFullCopy(Blocks.REPEATER)
	));
	public static final BlockEntry<ToggleLatchBlock> POWERED_TOGGLE_LATCH = new BlockEntry<>((ToggleLatchBlock) register(
		AllBlockItemIds.POWERED_TOGGLE_LATCH,
		ToggleLatchBlock::new,
		Properties.ofFullCopy(Blocks.REPEATER)
	));
	public static final BlockEntry<RoseQuartzLampBlock> ROSE_QUARTZ_LAMP = new BlockEntry<>((RoseQuartzLampBlock) register(
		AllBlockItemIds.ROSE_QUARTZ_LAMP,
		RoseQuartzLampBlock::new,
		Properties.ofFullCopy(Blocks.REDSTONE_LAMP).mapColor(MapColor.TERRACOTTA_PINK)
			.lightLevel(state -> state.getValue(RoseQuartzLampBlock.POWERING) ? 15 : 0)
	));
	public static final BlockEntry<SmartObserverBlock> SMART_OBSERVER = new BlockEntry<>((SmartObserverBlock) register(
		AllBlockItemIds.SMART_OBSERVER,
		SmartObserverBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.TERRACOTTA_BROWN).noOcclusion()
			.isRedstoneConductor(Blocks::never)
	));
	public static final BlockEntry<ThresholdSwitchBlock> THRESHOLD_SWITCH = new BlockEntry<>((ThresholdSwitchBlock) register(
		AllBlockItemIds.THRESHOLD_SWITCH,
		ThresholdSwitchBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.TERRACOTTA_BROWN).noOcclusion()
			.isRedstoneConductor(Blocks::never)
	));
	public static final BlockEntry<StickerBlock> STICKER = new BlockEntry<>((StickerBlock) register(
		AllBlockItemIds.STICKER,
		StickerBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).noOcclusion().bounceRestitution(1)
	));
	public static final BlockEntry<ContraptionControlsBlock> CONTRAPTION_CONTROLS = new BlockEntry<>((ContraptionControlsBlock) register(
		AllBlockItemIds.CONTRAPTION_CONTROLS,
		ContraptionControlsBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.PODZOL)
	));
	public static final BlockEntry<ElevatorPulleyBlock> ELEVATOR_PULLEY = new BlockEntry<>((ElevatorPulleyBlock) register(
		AllBlockItemIds.ELEVATOR_PULLEY,
		ElevatorPulleyBlock::new,
		Properties.ofFullCopy(Blocks.GOLD_BLOCK).mapColor(MapColor.TERRACOTTA_BROWN)
	));
	public static final BlockEntry<ElevatorContactBlock> ELEVATOR_CONTACT = new BlockEntry<>((ElevatorContactBlock) register(
		AllBlockItemIds.ELEVATOR_CONTACT,
		ElevatorContactBlock::new,
		Properties.ofFullCopy(Blocks.GOLD_BLOCK).mapColor(MapColor.TERRACOTTA_YELLOW)
			.lightLevel(ElevatorContactBlock::getLight)
	));
	public static final BlockEntry<SlidingDoorBlock> ANDESITE_DOOR = new BlockEntry<>((SlidingDoorBlock) register(
		AllBlockItemIds.ANDESITE_DOOR,
		SlidingDoorBlock::stone_fold,
		Properties.ofFullCopy(Blocks.IRON_DOOR).requiresCorrectToolForDrops().strength(3.0F, 6.0F)
			.mapColor(MapColor.STONE).noOcclusion()
	));
	public static final BlockEntry<SlidingDoorBlock> BRASS_DOOR = new BlockEntry<>((SlidingDoorBlock) register(
		AllBlockItemIds.BRASS_DOOR,
		SlidingDoorBlock::stone_slide,
		Properties.ofFullCopy(Blocks.IRON_DOOR).requiresCorrectToolForDrops().strength(3.0F, 6.0F)
			.mapColor(MapColor.TERRACOTTA_YELLOW).noOcclusion()
	));
	public static final BlockEntry<SlidingDoorBlock> COPPER_DOOR = new BlockEntry<>((SlidingDoorBlock) register(
		AllBlockItemIds.COPPER_DOOR,
		SlidingDoorBlock::stone_fold,
		Properties.ofFullCopy(Blocks.IRON_DOOR).requiresCorrectToolForDrops().strength(3.0F, 6.0F)
			.mapColor(MapColor.COLOR_ORANGE).noOcclusion()
	));
	public static final BlockEntry<SlidingDoorBlock> TRAIN_DOOR = new BlockEntry<>((SlidingDoorBlock) register(
		AllBlockItemIds.TRAIN_DOOR,
		SlidingDoorBlock::metal_slide,
		Properties.ofFullCopy(Blocks.IRON_BLOCK).requiresCorrectToolForDrops().strength(3.0F, 6.0F)
			.mapColor(MapColor.TERRACOTTA_CYAN).noOcclusion()
	));
	public static final BlockEntry<SlidingDoorBlock> FRAMED_GLASS_DOOR = new BlockEntry<>((SlidingDoorBlock) register(
		AllBlockItemIds.FRAMED_GLASS_DOOR,
		SlidingDoorBlock::glass_slide,
		Properties.ofFullCopy(Blocks.IRON_BLOCK).requiresCorrectToolForDrops().strength(3.0F, 6.0F)
			.mapColor(MapColor.NONE).noOcclusion()
	));
	public static final BlockEntry<NozzleBlock> NOZZLE = new BlockEntry<>((NozzleBlock) register(
		AllBlockItemIds.NOZZLE,
		NozzleBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.COLOR_LIGHT_GRAY)
	));
	public static final BlockEntry<DeskBellBlock> DESK_BELL = new BlockEntry<>((DeskBellBlock) register(
		AllBlockItemIds.DESK_BELL,
		DeskBellBlock::new,
		Properties.of().mapColor(MapColor.SAND)
	));
	public static final BlockEntry<MechanicalCrafterBlock> MECHANICAL_CRAFTER = new BlockEntry<>((MechanicalCrafterBlock) register(
		AllBlockItemIds.MECHANICAL_CRAFTER,
		MechanicalCrafterBlock::new,
		Properties.ofFullCopy(Blocks.GOLD_BLOCK).mapColor(MapColor.TERRACOTTA_YELLOW).noOcclusion()
	));
	public static final BlockEntry<CreativeCrateBlock> CREATIVE_CRATE = new BlockEntry<>((CreativeCrateBlock) register(
		AllBlockItemIds.CREATIVE_CRATE,
		CreativeCrateBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.COLOR_PURPLE)
	));
	public static final BlockEntry<TrackBlock> TRACK = new BlockEntry<>((TrackBlock) register(
		AllBlockItemIds.TRACK,
		TrackBlock::andesite,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.METAL).strength(0.8F).sound(BlockSoundSets.METAL)
			.noOcclusion().forceSolidOn().pushReaction(PushReaction.IMMOVEABLE)
	));
	public static final BlockEntry<FakeTrackBlock> FAKE_TRACK = new BlockEntry<>((FakeTrackBlock) register(
		AllBlockItemIds.FAKE_TRACK,
		FakeTrackBlock::new,
		Properties.of().mapColor(MapColor.METAL).randomTicks().noCollision().replaceable()
	));
	public static final BlockEntry<SignalBlock> TRACK_SIGNAL = new BlockEntry<>((SignalBlock) register(
		AllBlockItemIds.TRACK_SIGNAL,
		SignalBlock::new,
		Properties.ofFullCopy(Blocks.GOLD_BLOCK).mapColor(MapColor.PODZOL).noOcclusion()
			.sound(BlockSoundSets.NETHERITE_BLOCK)
	));
	public static final BlockEntry<StandardBogeyBlock> SMALL_BOGEY = new BlockEntry<>((StandardBogeyBlock) register(
		AllBlockItemIds.SMALL_BOGEY,
		StandardBogeyBlock::small,
		Properties.ofFullCopy(Blocks.GOLD_BLOCK).mapColor(MapColor.PODZOL).sound(BlockSoundSets.NETHERITE_BLOCK)
			.noOcclusion()
	));
	public static final BlockEntry<StandardBogeyBlock> LARGE_BOGEY = new BlockEntry<>((StandardBogeyBlock) register(
		AllBlockItemIds.LARGE_BOGEY,
		StandardBogeyBlock::large,
		Properties.ofFullCopy(Blocks.GOLD_BLOCK).mapColor(MapColor.PODZOL).sound(BlockSoundSets.NETHERITE_BLOCK)
			.noOcclusion()
	));
	public static final BlockEntry<ControlsBlock> TRAIN_CONTROLS = new BlockEntry<>((ControlsBlock) register(
		AllBlockItemIds.TRAIN_CONTROLS,
		ControlsBlock::new,
		Properties.ofFullCopy(Blocks.GOLD_BLOCK).mapColor(MapColor.TERRACOTTA_BROWN).sound(BlockSoundSets.NETHERITE_BLOCK)
	));
	public static final BlockEntry<StationBlock> TRACK_STATION = new BlockEntry<>((StationBlock) register(
		AllBlockItemIds.TRACK_STATION,
		StationBlock::new,
		Properties.ofFullCopy(Blocks.GOLD_BLOCK).mapColor(MapColor.PODZOL).sound(BlockSoundSets.NETHERITE_BLOCK)
	));
	public static final BlockEntry<TrackObserverBlock> TRACK_OBSERVER = new BlockEntry<>((TrackObserverBlock) register(
		AllBlockItemIds.TRACK_OBSERVER,
		TrackObserverBlock::new,
		Properties.ofFullCopy(Blocks.GOLD_BLOCK).mapColor(MapColor.PODZOL).noOcclusion()
			.sound(BlockSoundSets.NETHERITE_BLOCK)
	));
	public static final ColorCollection<SeatBlock> SEAT = (ColorCollection) ColorCollection.registerBlocks(
		AllBlockItemIds.SEAT,
		Blocks::register,
		SeatBlock::new,
		color -> Properties.ofFullCopy(Blocks.STRIPPED_SPRUCE_WOOD).mapColor(MapColor.DYE_TO_DEFAULT_COLOR.pick(color))
			.bounceRestitution(0.66f)
	);
	public static final BlockEntry<RollerBlock> MECHANICAL_ROLLER = new BlockEntry<>((RollerBlock) register(
		AllBlockItemIds.MECHANICAL_ROLLER,
		RollerBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.COLOR_GRAY).noOcclusion()
	));
	public static final BlockEntry<LecternControllerBlock> LECTERN_CONTROLLER = new BlockEntry<>((LecternControllerBlock) register(
		AllBlockItemIds.LECTERN_CONTROLLER,
		LecternControllerBlock::new,
		Properties.ofFullCopy(Blocks.LECTERN)
	));
	public static final BlockEntry<PackagerBlock> PACKAGER = new BlockEntry<>((PackagerBlock) register(
		AllBlockItemIds.PACKAGER,
		PackagerBlock::new,
		Properties.ofFullCopy(Blocks.GOLD_BLOCK).noOcclusion().isRedstoneConductor(Blocks::never)
			.mapColor(MapColor.TERRACOTTA_BLUE).sound(BlockSoundSets.NETHERITE_BLOCK)
	));
	public static final BlockEntry<CardboardBlock> CARDBOARD_BLOCK = new BlockEntry<>((CardboardBlock) register(
		AllBlockItemIds.CARDBOARD_BLOCK,
		CardboardBlock::new,
		Properties.ofFullCopy(Blocks.MUSHROOM_STEM).mapColor(MapColor.COLOR_BROWN).sound(BlockSoundSets.CHISELED_BOOKSHELF)
			.ignitedByLava()
	));
	public static final BlockEntry<PackagerLinkBlock> STOCK_LINK = new BlockEntry<>((PackagerLinkBlock) register(
		AllBlockItemIds.STOCK_LINK,
		PackagerLinkBlock::new,
		Properties.ofFullCopy(Blocks.GOLD_BLOCK).mapColor(MapColor.TERRACOTTA_BLUE).sound(BlockSoundSets.NETHERITE_BLOCK)
	));
	public static final BlockEntry<RedstoneRequesterBlock> REDSTONE_REQUESTER = new BlockEntry<>((RedstoneRequesterBlock) register(
		AllBlockItemIds.REDSTONE_REQUESTER,
		RedstoneRequesterBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).sound(BlockSoundSets.NETHERITE_BLOCK).noOcclusion()
	));
	public static final BlockEntry<RepackagerBlock> REPACKAGER = new BlockEntry<>((RepackagerBlock) register(
		AllBlockItemIds.REPACKAGER,
		RepackagerBlock::new,
		Properties.ofFullCopy(Blocks.GOLD_BLOCK).noOcclusion().isRedstoneConductor(Blocks::never)
			.mapColor(MapColor.TERRACOTTA_BLUE).sound(BlockSoundSets.NETHERITE_BLOCK)
	));
	public static final BlockEntry<StockTickerBlock> STOCK_TICKER = new BlockEntry<>((StockTickerBlock) register(
		AllBlockItemIds.STOCK_TICKER,
		StockTickerBlock::new,
		Properties.ofFullCopy(Blocks.GOLD_BLOCK).sound(BlockSoundSets.GLASS)
	));
	public static final ColorCollection<TableClothBlock> TABLE_CLOTH = (ColorCollection) ColorCollection.registerBlocks(
		AllBlockItemIds.TABLE_CLOTH,
		Blocks::register,
		TableClothBlock::new,
		color -> Properties.ofFullCopy(Blocks.CARPET.black()).mapColor(MapColor.DYE_TO_DEFAULT_COLOR.pick(color))
	);
	public static final BlockEntry<TableClothBlock> ANDESITE_TABLE_CLOTH = new BlockEntry<>((TableClothBlock) register(
		AllBlockItemIds.ANDESITE_TABLE_CLOTH,
		TableClothBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.STONE).requiresCorrectToolForDrops()
	));
	public static final BlockEntry<TableClothBlock> BRASS_TABLE_CLOTH = new BlockEntry<>((TableClothBlock) register(
		AllBlockItemIds.BRASS_TABLE_CLOTH,
		TableClothBlock::new,
		Properties.ofFullCopy(Blocks.GOLD_BLOCK).mapColor(MapColor.TERRACOTTA_YELLOW).requiresCorrectToolForDrops()
	));
	public static final BlockEntry<TableClothBlock> COPPER_TABLE_CLOTH = new BlockEntry<>((TableClothBlock) register(
		AllBlockItemIds.COPPER_TABLE_CLOTH,
		TableClothBlock::new,
		Properties.ofFullCopy(Blocks.COPPER_BLOCK.weathering().unaffected()).requiresCorrectToolForDrops()
	));
	public static final ColorCollection<PostboxBlock> POSTBOX = (ColorCollection) ColorCollection.registerBlocks(
		AllBlockItemIds.POSTBOX,
		Blocks::register,
		PostboxBlock::new,
		color -> Properties.ofFullCopy(Blocks.STRIPPED_SPRUCE_WOOD).mapColor(MapColor.DYE_TO_DEFAULT_COLOR.pick(color))
	);
	public static final BlockEntry<FrogportBlock> PACKAGE_FROGPORT = new BlockEntry<>((FrogportBlock) register(
		AllBlockItemIds.PACKAGE_FROGPORT,
		FrogportBlock::new,
		Properties.ofFullCopy(Blocks.GOLD_BLOCK).noOcclusion().mapColor(MapColor.TERRACOTTA_BLUE)
			.sound(BlockSoundSets.NETHERITE_BLOCK)
	));
	public static final BlockEntry<FactoryPanelBlock> FACTORY_GAUGE = new BlockEntry<>((FactoryPanelBlock) register(
		AllBlockItemIds.FACTORY_GAUGE,
		FactoryPanelBlock::new,
		Properties.ofFullCopy(Blocks.COPPER_BLOCK.weathering().unaffected()).noOcclusion().forceSolidOn()
	));
	public static final BlockEntry<FlywheelBlock> FLYWHEEL = new BlockEntry<>((FlywheelBlock) register(
		AllBlockItemIds.FLYWHEEL,
		FlywheelBlock::new,
		Properties.ofFullCopy(Blocks.GOLD_BLOCK).noOcclusion().mapColor(MapColor.TERRACOTTA_YELLOW)
	));
	public static final BlockEntry<ItemHatchBlock> ITEM_HATCH = new BlockEntry<>((ItemHatchBlock) register(
		AllBlockItemIds.ITEM_HATCH,
		ItemHatchBlock::new,
		Properties.ofFullCopy(Blocks.GOLD_BLOCK).mapColor(MapColor.TERRACOTTA_BLUE).sound(BlockSoundSets.NETHERITE_BLOCK)
	));
	public static final BlockEntry<PlacardBlock> PLACARD = new BlockEntry<>((PlacardBlock) register(
		AllBlockItemIds.PLACARD,
		PlacardBlock::new,
		Properties.ofFullCopy(Blocks.COPPER_BLOCK.weathering().unaffected()).forceSolidOn()
	));
	public static final ColorCollection<ToolboxBlock> TOOLBOX = (ColorCollection) ColorCollection.registerBlocks(
		AllBlockItemIds.TOOLBOX,
		Blocks::register,
		ToolboxBlock::new,
		color -> Properties.ofFullCopy(Blocks.STRIPPED_SPRUCE_WOOD).forceSolidOn().mapColor(MapColor.DYE_TO_DEFAULT_COLOR.pick(color))
	);

	public static final DyedBlockList<ValveHandleBlock> DYED_VALVE_HANDLES = new DyedBlockList<>(VALVE_HANDLE);
	public static final DyedBlockList<SailBlock> DYED_SAILS = new DyedBlockList<>(SAIL);
	public static final DyedBlockList<NixieTubeBlock> NIXIE_TUBES = new DyedBlockList<>(NIXIE_TUBE);
	public static final BlockEntry<NixieTubeBlock> ORANGE_NIXIE_TUBE = NIXIE_TUBES.get(DyeColor.ORANGE);
	public static final DyedBlockList<SeatBlock> SEATS = new DyedBlockList<>(SEAT);
	public static final DyedBlockList<TableClothBlock> TABLE_CLOTHS = new DyedBlockList<>(TABLE_CLOTH);
	public static final DyedBlockList<PostboxBlock> PACKAGE_POSTBOXES = new DyedBlockList<>(POSTBOX);
	public static final DyedBlockList<ToolboxBlock> TOOLBOXES = new DyedBlockList<>(TOOLBOX);
	public static final BlockEntry<SchematicTableBlock> SCHEMATIC_TABLE = new BlockEntry<>((SchematicTableBlock) register(
		AllBlockItemIds.SCHEMATIC_TABLE,
		SchematicTableBlock::new,
		Properties.ofFullCopy(Blocks.LECTERN).mapColor(MapColor.PODZOL).forceSolidOn()
			.pushReaction(PushReaction.IMMOVEABLE)
	));
	public static final BlockEntry<SchematicannonBlock> SCHEMATICANNON = new BlockEntry<>((SchematicannonBlock) register(
		AllBlockItemIds.SCHEMATICANNON,
		SchematicannonBlock::new,
		Properties.ofFullCopy(Blocks.DISPENSER).mapColor(MapColor.COLOR_GRAY)
	));
	public static final BlockEntry<WindowBlock> ORNATE_IRON_WINDOW = new BlockEntry<>((WindowBlock) register(
		AllBlockItemIds.ORNATE_IRON_WINDOW,
		WindowBlock::new,
		Properties.ofFullCopy(Blocks.GLASS).isValidSpawn(Blocks::never).isRedstoneConductor(Blocks::never)
			.isSuffocating(Blocks::never).mapColor(MapColor.TERRACOTTA_LIGHT_GRAY)
	));
	public static final BlockEntry<MetalLadderBlock> ANDESITE_LADDER = new BlockEntry<>((MetalLadderBlock) register(
		AllBlockItemIds.ANDESITE_LADDER,
		MetalLadderBlock::new,
		Properties.ofFullCopy(Blocks.LADDER).mapColor(MapColor.STONE).sound(BlockSoundSets.COPPER)
	));
	public static final BlockEntry<MetalLadderBlock> BRASS_LADDER = new BlockEntry<>((MetalLadderBlock) register(
		AllBlockItemIds.BRASS_LADDER,
		MetalLadderBlock::new,
		Properties.ofFullCopy(Blocks.LADDER).mapColor(MapColor.TERRACOTTA_YELLOW).sound(BlockSoundSets.COPPER)
	));
	public static final BlockEntry<MetalLadderBlock> COPPER_LADDER = new BlockEntry<>((MetalLadderBlock) register(
		AllBlockItemIds.COPPER_LADDER,
		MetalLadderBlock::new,
		Properties.ofFullCopy(Blocks.LADDER).mapColor(MapColor.COLOR_ORANGE).sound(BlockSoundSets.COPPER)
	));
	public static final BlockEntry<MetalScaffoldingBlock> ANDESITE_SCAFFOLD = new BlockEntry<>((MetalScaffoldingBlock) register(
		AllBlockItemIds.ANDESITE_SCAFFOLD,
		MetalScaffoldingBlock::new,
		Properties.ofFullCopy(Blocks.SCAFFOLDING).sound(BlockSoundSets.COPPER).mapColor(MapColor.STONE)
	));
	public static final BlockEntry<MetalScaffoldingBlock> BRASS_SCAFFOLD = new BlockEntry<>((MetalScaffoldingBlock) register(
		AllBlockItemIds.BRASS_SCAFFOLD,
		MetalScaffoldingBlock::new,
		Properties.ofFullCopy(Blocks.SCAFFOLDING).sound(BlockSoundSets.COPPER).mapColor(MapColor.TERRACOTTA_YELLOW)
	));
	public static final BlockEntry<MetalScaffoldingBlock> COPPER_SCAFFOLD = new BlockEntry<>((MetalScaffoldingBlock) register(
		AllBlockItemIds.COPPER_SCAFFOLD,
		MetalScaffoldingBlock::new,
		Properties.ofFullCopy(Blocks.SCAFFOLDING).sound(BlockSoundSets.COPPER).mapColor(MapColor.COLOR_ORANGE)
	));
	public static final BlockEntry<IronBarsBlock> ANDESITE_BARS = new BlockEntry<>((IronBarsBlock) register(
		AllBlockItemIds.ANDESITE_BARS,
		IronBarsBlock::new,
		Properties.ofFullCopy(Blocks.IRON_BARS).sound(BlockSoundSets.COPPER).mapColor(MapColor.STONE)
	));
	public static final BlockEntry<IronBarsBlock> BRASS_BARS = new BlockEntry<>((IronBarsBlock) register(
		AllBlockItemIds.BRASS_BARS,
		IronBarsBlock::new,
		Properties.ofFullCopy(Blocks.IRON_BARS).sound(BlockSoundSets.COPPER).mapColor(MapColor.TERRACOTTA_YELLOW)
	));
	public static final BlockEntry<IronBarsBlock> COPPER_BARS = new BlockEntry<>((IronBarsBlock) register(
		AllBlockItemIds.COPPER_BARS,
		IronBarsBlock::new,
		Properties.ofFullCopy(Blocks.IRON_BARS).sound(BlockSoundSets.COPPER).mapColor(MapColor.COLOR_ORANGE)
	));
	public static final BlockEntry<TrainTrapdoorBlock> TRAIN_TRAPDOOR = new BlockEntry<>((TrainTrapdoorBlock) register(
		AllBlockItemIds.TRAIN_TRAPDOOR,
		TrainTrapdoorBlock::metal,
		Properties.ofFullCopy(Blocks.GOLD_BLOCK).mapColor(MapColor.TERRACOTTA_CYAN)
	));
	public static final BlockEntry<TrainTrapdoorBlock> FRAMED_GLASS_TRAPDOOR = new BlockEntry<>((TrainTrapdoorBlock) register(
		AllBlockItemIds.FRAMED_GLASS_TRAPDOOR,
		TrainTrapdoorBlock::metal,
		Properties.ofFullCopy(Blocks.GOLD_BLOCK).mapColor(MapColor.NONE).noOcclusion()
	));
	public static final BlockEntry<Block> ANDESITE_ALLOY_BLOCK = new BlockEntry<>(register(
		AllBlockItemIds.ANDESITE_ALLOY_BLOCK,
		Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.STONE).requiresCorrectToolForDrops()
	));
	public static final BlockEntry<CardboardBlock> BOUND_CARDBOARD_BLOCK = new BlockEntry<>((CardboardBlock) register(
		AllBlockItemIds.BOUND_CARDBOARD_BLOCK,
		CardboardBlock::new,
		Properties.ofFullCopy(Blocks.MUSHROOM_STEM).mapColor(MapColor.COLOR_BROWN).sound(BlockSoundSets.CHISELED_BOOKSHELF)
			.ignitedByLava()
	));
	public static final BlockEntry<ExperienceBlock> EXPERIENCE_BLOCK = new BlockEntry<>((ExperienceBlock) register(
		AllBlockItemIds.EXPERIENCE_BLOCK,
		ExperienceBlock::new,
		Properties.ofFullCopy(Blocks.GOLD_BLOCK).mapColor(MapColor.PLANT).sound(ExperienceBlock.SOUND)
			.requiresCorrectToolForDrops().lightLevel(_ -> 15)
	));
	public static final BlockEntry<RotatedPillarBlock> ROSE_QUARTZ_BLOCK = new BlockEntry<>((RotatedPillarBlock) register(
		AllBlockItemIds.ROSE_QUARTZ_BLOCK,
		RotatedPillarBlock::new,
		Properties.ofFullCopy(Blocks.AMETHYST_BLOCK).mapColor(MapColor.TERRACOTTA_PINK).requiresCorrectToolForDrops()
			.sound(BlockSoundSets.DEEPSLATE)
	));
	public static final BlockEntry<Block> ROSE_QUARTZ_TILES = new BlockEntry<>(register(
		AllBlockItemIds.ROSE_QUARTZ_TILES,
		Properties.ofFullCopy(Blocks.DEEPSLATE).mapColor(MapColor.TERRACOTTA_PINK).requiresCorrectToolForDrops()
	));
	public static final BlockEntry<Block> SMALL_ROSE_QUARTZ_TILES = new BlockEntry<>(register(
		AllBlockItemIds.SMALL_ROSE_QUARTZ_TILES,
		Properties.ofFullCopy(Blocks.DEEPSLATE).mapColor(MapColor.TERRACOTTA_PINK).requiresCorrectToolForDrops()
	));
	public static final WeatheringCopperCollection<Block> COPPER_SHINGLES = WeatheringCopperCollection.registerBlocks(
		AllBlockItemIds.COPPER_SHINGLES,
		Blocks::register,
		AllBlocks::createBlockIgnoreState,
		WeatheringCopperFullBlock::new,
		copied(Blocks.COPPER_BLOCK.weathering())
	);
	public static final WeatheringCopperCollection<Block> COPPER_SHINGLE_SLAB = WeatheringCopperCollection.registerBlocks(
		AllBlockItemIds.COPPER_SHINGLE_SLAB,
		Blocks::register,
		createIgnoreState(SlabBlock::new),
		WeatheringCopperSlabBlock::new,
		copied(Blocks.COPPER_BLOCK.weathering())
	);
	public static final WeatheringCopperCollection<Block> COPPER_SHINGLE_STAIRS = WeatheringCopperCollection.registerBlocks(
		AllBlockItemIds.COPPER_SHINGLE_STAIRS,
		Blocks::register,
		create(COPPER_SHINGLES.waxed(), StairBlock::new),
		create(COPPER_SHINGLES.weathering(), WeatheringCopperStairBlock::new),
		copied(Blocks.COPPER_BLOCK.weathering())
	);
	public static final WeatheringCopperCollection<Block> COPPER_TILES = WeatheringCopperCollection.registerBlocks(
		AllBlockItemIds.COPPER_TILES,
		Blocks::register,
		AllBlocks::createBlockIgnoreState,
		WeatheringCopperFullBlock::new,
		copied(Blocks.COPPER_BLOCK.weathering())
	);
	public static final WeatheringCopperCollection<Block> COPPER_TILE_SLAB = WeatheringCopperCollection.registerBlocks(
		AllBlockItemIds.COPPER_TILE_SLAB,
		Blocks::register,
		createIgnoreState(SlabBlock::new),
		WeatheringCopperSlabBlock::new,
		copied(Blocks.COPPER_BLOCK.weathering())
	);
	public static final WeatheringCopperCollection<Block> COPPER_TILE_STAIRS = WeatheringCopperCollection.registerBlocks(
		AllBlockItemIds.COPPER_TILE_STAIRS,
		Blocks::register,
		create(COPPER_TILES.waxed(), StairBlock::new),
		create(COPPER_TILES.weathering(), WeatheringCopperStairBlock::new),
		copied(Blocks.COPPER_BLOCK.weathering())
	);
	public static final BlockEntry<TransparentBlock> TILED_GLASS = new BlockEntry<>((TransparentBlock) register(
		AllBlockItemIds.TILED_GLASS,
		TransparentBlock::new,
		Properties.ofFullCopy(Blocks.GLASS)
	));
	public static final BlockEntry<ConnectedGlassBlock> FRAMED_GLASS = new BlockEntry<>((ConnectedGlassBlock) register(
		AllBlockItemIds.FRAMED_GLASS,
		ConnectedGlassBlock::new,
		Properties.ofFullCopy(Blocks.GLASS).isValidSpawn(Blocks::never).isRedstoneConductor(Blocks::never)
			.isSuffocating(Blocks::never)
	));
	public static final BlockEntry<ConnectedGlassBlock> HORIZONTAL_FRAMED_GLASS = new BlockEntry<>((ConnectedGlassBlock) register(
		AllBlockItemIds.HORIZONTAL_FRAMED_GLASS,
		ConnectedGlassBlock::new,
		Properties.ofFullCopy(Blocks.GLASS).isValidSpawn(Blocks::never).isRedstoneConductor(Blocks::never)
			.isSuffocating(Blocks::never)
	));
	public static final BlockEntry<ConnectedGlassBlock> VERTICAL_FRAMED_GLASS = new BlockEntry<>((ConnectedGlassBlock) register(
		AllBlockItemIds.VERTICAL_FRAMED_GLASS,
		ConnectedGlassBlock::new,
		Properties.ofFullCopy(Blocks.GLASS).isValidSpawn(Blocks::never).isRedstoneConductor(Blocks::never)
			.isSuffocating(Blocks::never)
	));
	public static final BlockEntry<GlassPaneBlock> TILED_GLASS_PANE = new BlockEntry<>((GlassPaneBlock) register(
		AllBlockItemIds.TILED_GLASS_PANE,
		GlassPaneBlock::new,
		Properties.ofFullCopy(Blocks.GLASS_PANE)
	));
	public static final BlockEntry<ConnectedGlassPaneBlock> FRAMED_GLASS_PANE = new BlockEntry<>((ConnectedGlassPaneBlock) register(
		AllBlockItemIds.FRAMED_GLASS_PANE,
		ConnectedGlassPaneBlock::new,
		Properties.ofFullCopy(Blocks.GLASS_PANE)
	));
	public static final BlockEntry<ConnectedGlassPaneBlock> HORIZONTAL_FRAMED_GLASS_PANE = new BlockEntry<>((ConnectedGlassPaneBlock) register(
		AllBlockItemIds.HORIZONTAL_FRAMED_GLASS_PANE,
		ConnectedGlassPaneBlock::new,
		Properties.ofFullCopy(Blocks.GLASS_PANE)
	));
	public static final BlockEntry<ConnectedGlassPaneBlock> VERTICAL_FRAMED_GLASS_PANE = new BlockEntry<>((ConnectedGlassPaneBlock) register(
		AllBlockItemIds.VERTICAL_FRAMED_GLASS_PANE,
		ConnectedGlassPaneBlock::new,
		Properties.ofFullCopy(Blocks.GLASS_PANE)
	));
	public static final BlockEntry<WindowBlock> OAK_WINDOW = new BlockEntry<>((WindowBlock) register(
		AllBlockItemIds.OAK_WINDOW,
		WindowBlock::new,
		Properties.ofFullCopy(Blocks.GLASS).mapColor(MapColor.WOOD).isValidSpawn(Blocks::never)
			.isRedstoneConductor(Blocks::never).isSuffocating(Blocks::never)
	));
	public static final BlockEntry<WindowBlock> SPRUCE_WINDOW = new BlockEntry<>((WindowBlock) register(
		AllBlockItemIds.SPRUCE_WINDOW,
		WindowBlock::new,
		Properties.ofFullCopy(Blocks.GLASS).mapColor(MapColor.PODZOL).isValidSpawn(Blocks::never)
			.isRedstoneConductor(Blocks::never).isSuffocating(Blocks::never)
	));
	public static final BlockEntry<WindowBlock> BIRCH_WINDOW = new BlockEntry<>((WindowBlock) register(
		AllBlockItemIds.BIRCH_WINDOW,
		WindowBlock::translucent,
		Properties.ofFullCopy(Blocks.GLASS).mapColor(MapColor.SAND).isValidSpawn(Blocks::never)
			.isRedstoneConductor(Blocks::never).isSuffocating(Blocks::never)
	));
	public static final BlockEntry<WindowBlock> JUNGLE_WINDOW = new BlockEntry<>((WindowBlock) register(
		AllBlockItemIds.JUNGLE_WINDOW,
		WindowBlock::new,
		Properties.ofFullCopy(Blocks.GLASS).mapColor(MapColor.DIRT).isValidSpawn(Blocks::never)
			.isRedstoneConductor(Blocks::never).isSuffocating(Blocks::never)
	));
	public static final BlockEntry<WindowBlock> ACACIA_WINDOW = new BlockEntry<>((WindowBlock) register(
		AllBlockItemIds.ACACIA_WINDOW,
		WindowBlock::new,
		Properties.ofFullCopy(Blocks.GLASS).mapColor(MapColor.COLOR_ORANGE).isValidSpawn(Blocks::never)
			.isRedstoneConductor(Blocks::never).isSuffocating(Blocks::never)
	));
	public static final BlockEntry<WindowBlock> DARK_OAK_WINDOW = new BlockEntry<>((WindowBlock) register(
		AllBlockItemIds.DARK_OAK_WINDOW,
		WindowBlock::new,
		Properties.ofFullCopy(Blocks.GLASS).mapColor(MapColor.COLOR_BROWN).isValidSpawn(Blocks::never)
			.isRedstoneConductor(Blocks::never).isSuffocating(Blocks::never)
	));
	public static final BlockEntry<WindowBlock> MANGROVE_WINDOW = new BlockEntry<>((WindowBlock) register(
		AllBlockItemIds.MANGROVE_WINDOW,
		WindowBlock::new,
		Properties.ofFullCopy(Blocks.GLASS).mapColor(MapColor.COLOR_RED).isValidSpawn(Blocks::never)
			.isRedstoneConductor(Blocks::never).isSuffocating(Blocks::never)
	));
	public static final BlockEntry<WindowBlock> CRIMSON_WINDOW = new BlockEntry<>((WindowBlock) register(
		AllBlockItemIds.CRIMSON_WINDOW,
		WindowBlock::new,
		Properties.ofFullCopy(Blocks.GLASS).mapColor(MapColor.CRIMSON_STEM).isValidSpawn(Blocks::never)
			.isRedstoneConductor(Blocks::never).isSuffocating(Blocks::never)
	));
	public static final BlockEntry<WindowBlock> WARPED_WINDOW = new BlockEntry<>((WindowBlock) register(
		AllBlockItemIds.WARPED_WINDOW,
		WindowBlock::new,
		Properties.ofFullCopy(Blocks.GLASS).mapColor(MapColor.WARPED_STEM).isValidSpawn(Blocks::never)
			.isRedstoneConductor(Blocks::never).isSuffocating(Blocks::never)
	));
	public static final BlockEntry<WindowBlock> CHERRY_WINDOW = new BlockEntry<>((WindowBlock) register(
		AllBlockItemIds.CHERRY_WINDOW,
		WindowBlock::new,
		Properties.ofFullCopy(Blocks.GLASS).mapColor(MapColor.TERRACOTTA_WHITE).isValidSpawn(Blocks::never)
			.isRedstoneConductor(Blocks::never).isSuffocating(Blocks::never)
	));
	public static final BlockEntry<WindowBlock> BAMBOO_WINDOW = new BlockEntry<>((WindowBlock) register(
		AllBlockItemIds.BAMBOO_WINDOW,
		WindowBlock::new,
		Properties.ofFullCopy(Blocks.GLASS).mapColor(MapColor.COLOR_YELLOW).isValidSpawn(Blocks::never)
			.isRedstoneConductor(Blocks::never).isSuffocating(Blocks::never)
	));
	public static final BlockEntry<ConnectedGlassPaneBlock> OAK_WINDOW_PANE = new BlockEntry<>((ConnectedGlassPaneBlock) register(
		AllBlockItemIds.OAK_WINDOW_PANE,
		ConnectedGlassPaneBlock::new,
		Properties.ofFullCopy(Blocks.GLASS_PANE).mapColor(MapColor.WOOD)
	));
	public static final BlockEntry<ConnectedGlassPaneBlock> SPRUCE_WINDOW_PANE = new BlockEntry<>((ConnectedGlassPaneBlock) register(
		AllBlockItemIds.SPRUCE_WINDOW_PANE,
		ConnectedGlassPaneBlock::new,
		Properties.ofFullCopy(Blocks.GLASS_PANE).mapColor(MapColor.PODZOL)
	));
	public static final BlockEntry<ConnectedGlassPaneBlock> BIRCH_WINDOW_PANE = new BlockEntry<>((ConnectedGlassPaneBlock) register(
		AllBlockItemIds.BIRCH_WINDOW_PANE,
		ConnectedGlassPaneBlock::new,
		Properties.ofFullCopy(Blocks.GLASS_PANE).mapColor(MapColor.SAND)
	));
	public static final BlockEntry<ConnectedGlassPaneBlock> JUNGLE_WINDOW_PANE = new BlockEntry<>((ConnectedGlassPaneBlock) register(
		AllBlockItemIds.JUNGLE_WINDOW_PANE,
		ConnectedGlassPaneBlock::new,
		Properties.ofFullCopy(Blocks.GLASS_PANE).mapColor(MapColor.DIRT)
	));
	public static final BlockEntry<ConnectedGlassPaneBlock> ACACIA_WINDOW_PANE = new BlockEntry<>((ConnectedGlassPaneBlock) register(
		AllBlockItemIds.ACACIA_WINDOW_PANE,
		ConnectedGlassPaneBlock::new,
		Properties.ofFullCopy(Blocks.GLASS_PANE).mapColor(MapColor.COLOR_ORANGE)
	));
	public static final BlockEntry<ConnectedGlassPaneBlock> DARK_OAK_WINDOW_PANE = new BlockEntry<>((ConnectedGlassPaneBlock) register(
		AllBlockItemIds.DARK_OAK_WINDOW_PANE,
		ConnectedGlassPaneBlock::new,
		Properties.ofFullCopy(Blocks.GLASS_PANE).mapColor(MapColor.COLOR_BROWN)
	));
	public static final BlockEntry<ConnectedGlassPaneBlock> MANGROVE_WINDOW_PANE = new BlockEntry<>((ConnectedGlassPaneBlock) register(
		AllBlockItemIds.MANGROVE_WINDOW_PANE,
		ConnectedGlassPaneBlock::new,
		Properties.ofFullCopy(Blocks.GLASS_PANE).mapColor(MapColor.COLOR_RED)
	));
	public static final BlockEntry<ConnectedGlassPaneBlock> CRIMSON_WINDOW_PANE = new BlockEntry<>((ConnectedGlassPaneBlock) register(
		AllBlockItemIds.CRIMSON_WINDOW_PANE,
		ConnectedGlassPaneBlock::new,
		Properties.ofFullCopy(Blocks.GLASS_PANE).mapColor(MapColor.CRIMSON_STEM)
	));
	public static final BlockEntry<ConnectedGlassPaneBlock> WARPED_WINDOW_PANE = new BlockEntry<>((ConnectedGlassPaneBlock) register(
		AllBlockItemIds.WARPED_WINDOW_PANE,
		ConnectedGlassPaneBlock::new,
		Properties.ofFullCopy(Blocks.GLASS_PANE).mapColor(MapColor.WARPED_STEM)
	));
	public static final BlockEntry<ConnectedGlassPaneBlock> CHERRY_WINDOW_PANE = new BlockEntry<>((ConnectedGlassPaneBlock) register(
		AllBlockItemIds.CHERRY_WINDOW_PANE,
		ConnectedGlassPaneBlock::new,
		Properties.ofFullCopy(Blocks.GLASS_PANE).mapColor(MapColor.TERRACOTTA_WHITE)
	));
	public static final BlockEntry<ConnectedGlassPaneBlock> BAMBOO_WINDOW_PANE = new BlockEntry<>((ConnectedGlassPaneBlock) register(
		AllBlockItemIds.BAMBOO_WINDOW_PANE,
		ConnectedGlassPaneBlock::new,
		Properties.ofFullCopy(Blocks.GLASS_PANE).mapColor(MapColor.COLOR_YELLOW)
	));
	public static final BlockEntry<ConnectedGlassPaneBlock> ORNATE_IRON_WINDOW_PANE = new BlockEntry<>((ConnectedGlassPaneBlock) register(
		AllBlockItemIds.ORNATE_IRON_WINDOW_PANE,
		ConnectedGlassPaneBlock::new,
		Properties.ofFullCopy(Blocks.GLASS_PANE).mapColor(MapColor.TERRACOTTA_LIGHT_GRAY)
	));
	public static final BlockEntry<Block> CUT_GRANITE = new BlockEntry<>(register(
		AllBlockItemIds.CUT_GRANITE,
		Properties.ofFullCopy(Blocks.GRANITE)
	));
	public static final BlockEntry<StairBlock> CUT_GRANITE_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.CUT_GRANITE_STAIRS,
		settings -> new StairBlock(CUT_GRANITE.get().defaultBlockState(), settings),
		Properties.ofFullCopy(Blocks.GRANITE)
	));
	public static final BlockEntry<SlabBlock> CUT_GRANITE_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.CUT_GRANITE_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(Blocks.GRANITE)
	));
	public static final BlockEntry<WallBlock> CUT_GRANITE_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.CUT_GRANITE_WALL,
		WallBlock::new,
		Properties.ofFullCopy(Blocks.GRANITE).forceSolidOn()
	));
	public static final BlockEntry<Block> POLISHED_CUT_GRANITE = new BlockEntry<>(register(
		AllBlockItemIds.POLISHED_CUT_GRANITE,
		Properties.ofFullCopy(Blocks.GRANITE)
	));
	public static final BlockEntry<StairBlock> POLISHED_CUT_GRANITE_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.POLISHED_CUT_GRANITE_STAIRS,
		settings -> new StairBlock(POLISHED_CUT_GRANITE.get().defaultBlockState(), settings),
		Properties.ofFullCopy(Blocks.GRANITE)
	));
	public static final BlockEntry<SlabBlock> POLISHED_CUT_GRANITE_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.POLISHED_CUT_GRANITE_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(Blocks.GRANITE)
	));
	public static final BlockEntry<WallBlock> POLISHED_CUT_GRANITE_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.POLISHED_CUT_GRANITE_WALL,
		WallBlock::new,
		Properties.ofFullCopy(Blocks.GRANITE).forceSolidOn()
	));
	public static final BlockEntry<Block> CUT_GRANITE_BRICKS = new BlockEntry<>(register(
		AllBlockItemIds.CUT_GRANITE_BRICKS,
		Properties.ofFullCopy(Blocks.GRANITE)
	));
	public static final BlockEntry<StairBlock> CUT_GRANITE_BRICK_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.CUT_GRANITE_BRICK_STAIRS,
		settings -> new StairBlock(CUT_GRANITE_BRICKS.get().defaultBlockState(), settings),
		Properties.ofFullCopy(Blocks.GRANITE)
	));
	public static final BlockEntry<SlabBlock> CUT_GRANITE_BRICK_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.CUT_GRANITE_BRICK_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(Blocks.GRANITE)
	));
	public static final BlockEntry<WallBlock> CUT_GRANITE_BRICK_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.CUT_GRANITE_BRICK_WALL,
		WallBlock::new,
		Properties.ofFullCopy(Blocks.GRANITE).forceSolidOn()
	));
	public static final BlockEntry<Block> SMALL_GRANITE_BRICKS = new BlockEntry<>(register(
		AllBlockItemIds.SMALL_GRANITE_BRICKS,
		Properties.ofFullCopy(Blocks.GRANITE)
	));
	public static final BlockEntry<StairBlock> SMALL_GRANITE_BRICK_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.SMALL_GRANITE_BRICK_STAIRS,
		settings -> new StairBlock(SMALL_GRANITE_BRICKS.get().defaultBlockState(), settings),
		Properties.ofFullCopy(Blocks.GRANITE)
	));
	public static final BlockEntry<SlabBlock> SMALL_GRANITE_BRICK_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.SMALL_GRANITE_BRICK_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(Blocks.GRANITE)
	));
	public static final BlockEntry<WallBlock> SMALL_GRANITE_BRICK_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.SMALL_GRANITE_BRICK_WALL,
		WallBlock::new,
		Properties.ofFullCopy(Blocks.GRANITE).forceSolidOn()
	));
	public static final BlockEntry<Block> LAYERED_GRANITE = new BlockEntry<>(register(
		AllBlockItemIds.LAYERED_GRANITE,
		Properties.ofFullCopy(Blocks.GRANITE)
	));
	public static final BlockEntry<ConnectedPillarBlock> GRANITE_PILLAR = new BlockEntry<>((ConnectedPillarBlock) register(
		AllBlockItemIds.GRANITE_PILLAR,
		ConnectedPillarBlock::new,
		Properties.ofFullCopy(Blocks.GRANITE)
	));
	public static final BlockEntry<Block> CUT_DIORITE = new BlockEntry<>(register(
		AllBlockItemIds.CUT_DIORITE,
		Properties.ofFullCopy(Blocks.DIORITE)
	));
	public static final BlockEntry<StairBlock> CUT_DIORITE_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.CUT_DIORITE_STAIRS,
		settings -> new StairBlock(CUT_DIORITE.get().defaultBlockState(), settings),
		Properties.ofFullCopy(Blocks.DIORITE)
	));
	public static final BlockEntry<SlabBlock> CUT_DIORITE_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.CUT_DIORITE_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(Blocks.DIORITE)
	));
	public static final BlockEntry<WallBlock> CUT_DIORITE_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.CUT_DIORITE_WALL,
		WallBlock::new,
		Properties.ofFullCopy(Blocks.DIORITE).forceSolidOn()
	));
	public static final BlockEntry<Block> POLISHED_CUT_DIORITE = new BlockEntry<>(register(
		AllBlockItemIds.POLISHED_CUT_DIORITE,
		Properties.ofFullCopy(Blocks.DIORITE)
	));
	public static final BlockEntry<StairBlock> POLISHED_CUT_DIORITE_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.POLISHED_CUT_DIORITE_STAIRS,
		settings -> new StairBlock(POLISHED_CUT_DIORITE.get().defaultBlockState(), settings),
		Properties.ofFullCopy(Blocks.DIORITE)
	));
	public static final BlockEntry<SlabBlock> POLISHED_CUT_DIORITE_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.POLISHED_CUT_DIORITE_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(Blocks.DIORITE)
	));
	public static final BlockEntry<WallBlock> POLISHED_CUT_DIORITE_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.POLISHED_CUT_DIORITE_WALL,
		WallBlock::new,
		Properties.ofFullCopy(Blocks.DIORITE).forceSolidOn()
	));
	public static final BlockEntry<Block> CUT_DIORITE_BRICKS = new BlockEntry<>(register(
		AllBlockItemIds.CUT_DIORITE_BRICKS,
		Properties.ofFullCopy(Blocks.DIORITE)
	));
	public static final BlockEntry<StairBlock> CUT_DIORITE_BRICK_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.CUT_DIORITE_BRICK_STAIRS,
		settings -> new StairBlock(CUT_DIORITE_BRICKS.get().defaultBlockState(), settings),
		Properties.ofFullCopy(Blocks.DIORITE)
	));
	public static final BlockEntry<SlabBlock> CUT_DIORITE_BRICK_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.CUT_DIORITE_BRICK_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(Blocks.DIORITE)
	));
	public static final BlockEntry<WallBlock> CUT_DIORITE_BRICK_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.CUT_DIORITE_BRICK_WALL,
		WallBlock::new,
		Properties.ofFullCopy(Blocks.DIORITE).forceSolidOn()
	));
	public static final BlockEntry<Block> SMALL_DIORITE_BRICKS = new BlockEntry<>(register(
		AllBlockItemIds.SMALL_DIORITE_BRICKS,
		Properties.ofFullCopy(Blocks.DIORITE)
	));
	public static final BlockEntry<StairBlock> SMALL_DIORITE_BRICK_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.SMALL_DIORITE_BRICK_STAIRS,
		settings -> new StairBlock(SMALL_DIORITE_BRICKS.get().defaultBlockState(), settings),
		Properties.ofFullCopy(Blocks.DIORITE)
	));
	public static final BlockEntry<SlabBlock> SMALL_DIORITE_BRICK_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.SMALL_DIORITE_BRICK_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(Blocks.DIORITE)
	));
	public static final BlockEntry<WallBlock> SMALL_DIORITE_BRICK_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.SMALL_DIORITE_BRICK_WALL,
		WallBlock::new,
		Properties.ofFullCopy(Blocks.DIORITE).forceSolidOn()
	));
	public static final BlockEntry<Block> LAYERED_DIORITE = new BlockEntry<>(register(
		AllBlockItemIds.LAYERED_DIORITE,
		Properties.ofFullCopy(Blocks.DIORITE)
	));
	public static final BlockEntry<ConnectedPillarBlock> DIORITE_PILLAR = new BlockEntry<>((ConnectedPillarBlock) register(
		AllBlockItemIds.DIORITE_PILLAR,
		ConnectedPillarBlock::new,
		Properties.ofFullCopy(Blocks.DIORITE)
	));
	public static final BlockEntry<Block> CUT_ANDESITE = new BlockEntry<>(register(
		AllBlockItemIds.CUT_ANDESITE,
		Properties.ofFullCopy(Blocks.ANDESITE)
	));
	public static final BlockEntry<StairBlock> CUT_ANDESITE_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.CUT_ANDESITE_STAIRS,
		settings -> new StairBlock(CUT_ANDESITE.get().defaultBlockState(), settings),
		Properties.ofFullCopy(Blocks.ANDESITE)
	));
	public static final BlockEntry<SlabBlock> CUT_ANDESITE_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.CUT_ANDESITE_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE)
	));
	public static final BlockEntry<WallBlock> CUT_ANDESITE_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.CUT_ANDESITE_WALL,
		WallBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).forceSolidOn()
	));
	public static final BlockEntry<Block> POLISHED_CUT_ANDESITE = new BlockEntry<>(register(
		AllBlockItemIds.POLISHED_CUT_ANDESITE,
		Properties.ofFullCopy(Blocks.ANDESITE)
	));
	public static final BlockEntry<StairBlock> POLISHED_CUT_ANDESITE_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.POLISHED_CUT_ANDESITE_STAIRS,
		settings -> new StairBlock(POLISHED_CUT_ANDESITE.get().defaultBlockState(), settings),
		Properties.ofFullCopy(Blocks.ANDESITE)
	));
	public static final BlockEntry<SlabBlock> POLISHED_CUT_ANDESITE_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.POLISHED_CUT_ANDESITE_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE)
	));
	public static final BlockEntry<WallBlock> POLISHED_CUT_ANDESITE_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.POLISHED_CUT_ANDESITE_WALL,
		WallBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).forceSolidOn()
	));
	public static final BlockEntry<Block> CUT_ANDESITE_BRICKS = new BlockEntry<>(register(
		AllBlockItemIds.CUT_ANDESITE_BRICKS,
		Properties.ofFullCopy(Blocks.ANDESITE)
	));
	public static final BlockEntry<StairBlock> CUT_ANDESITE_BRICK_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.CUT_ANDESITE_BRICK_STAIRS,
		settings -> new StairBlock(CUT_ANDESITE_BRICKS.get().defaultBlockState(), settings),
		Properties.ofFullCopy(Blocks.ANDESITE)
	));
	public static final BlockEntry<SlabBlock> CUT_ANDESITE_BRICK_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.CUT_ANDESITE_BRICK_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE)
	));
	public static final BlockEntry<WallBlock> CUT_ANDESITE_BRICK_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.CUT_ANDESITE_BRICK_WALL,
		WallBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).forceSolidOn()
	));
	public static final BlockEntry<Block> SMALL_ANDESITE_BRICKS = new BlockEntry<>(register(
		AllBlockItemIds.SMALL_ANDESITE_BRICKS,
		Properties.ofFullCopy(Blocks.ANDESITE)
	));
	public static final BlockEntry<StairBlock> SMALL_ANDESITE_BRICK_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.SMALL_ANDESITE_BRICK_STAIRS,
		settings -> new StairBlock(SMALL_ANDESITE_BRICKS.get().defaultBlockState(), settings),
		Properties.ofFullCopy(Blocks.ANDESITE)
	));
	public static final BlockEntry<SlabBlock> SMALL_ANDESITE_BRICK_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.SMALL_ANDESITE_BRICK_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE)
	));
	public static final BlockEntry<WallBlock> SMALL_ANDESITE_BRICK_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.SMALL_ANDESITE_BRICK_WALL,
		WallBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE).forceSolidOn()
	));
	public static final BlockEntry<Block> LAYERED_ANDESITE = new BlockEntry<>(register(
		AllBlockItemIds.LAYERED_ANDESITE,
		Properties.ofFullCopy(Blocks.ANDESITE)
	));
	public static final BlockEntry<ConnectedPillarBlock> ANDESITE_PILLAR = new BlockEntry<>((ConnectedPillarBlock) register(
		AllBlockItemIds.ANDESITE_PILLAR,
		ConnectedPillarBlock::new,
		Properties.ofFullCopy(Blocks.ANDESITE)
	));
	public static final BlockEntry<Block> CUT_CALCITE = new BlockEntry<>(register(
		AllBlockItemIds.CUT_CALCITE,
		Properties.ofFullCopy(Blocks.CALCITE)
	));
	public static final BlockEntry<StairBlock> CUT_CALCITE_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.CUT_CALCITE_STAIRS,
		settings -> new StairBlock(CUT_CALCITE.get().defaultBlockState(), settings),
		Properties.ofFullCopy(Blocks.CALCITE)
	));
	public static final BlockEntry<SlabBlock> CUT_CALCITE_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.CUT_CALCITE_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(Blocks.CALCITE)
	));
	public static final BlockEntry<WallBlock> CUT_CALCITE_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.CUT_CALCITE_WALL,
		WallBlock::new,
		Properties.ofFullCopy(Blocks.CALCITE).forceSolidOn()
	));
	public static final BlockEntry<Block> POLISHED_CUT_CALCITE = new BlockEntry<>(register(
		AllBlockItemIds.POLISHED_CUT_CALCITE,
		Properties.ofFullCopy(Blocks.CALCITE)
	));
	public static final BlockEntry<StairBlock> POLISHED_CUT_CALCITE_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.POLISHED_CUT_CALCITE_STAIRS,
		settings -> new StairBlock(POLISHED_CUT_CALCITE.get().defaultBlockState(), settings),
		Properties.ofFullCopy(Blocks.CALCITE)
	));
	public static final BlockEntry<SlabBlock> POLISHED_CUT_CALCITE_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.POLISHED_CUT_CALCITE_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(Blocks.CALCITE)
	));
	public static final BlockEntry<WallBlock> POLISHED_CUT_CALCITE_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.POLISHED_CUT_CALCITE_WALL,
		WallBlock::new,
		Properties.ofFullCopy(Blocks.CALCITE).forceSolidOn()
	));
	public static final BlockEntry<Block> CUT_CALCITE_BRICKS = new BlockEntry<>(register(
		AllBlockItemIds.CUT_CALCITE_BRICKS,
		Properties.ofFullCopy(Blocks.CALCITE)
	));
	public static final BlockEntry<StairBlock> CUT_CALCITE_BRICK_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.CUT_CALCITE_BRICK_STAIRS,
		settings -> new StairBlock(CUT_CALCITE_BRICKS.get().defaultBlockState(), settings),
		Properties.ofFullCopy(Blocks.CALCITE)
	));
	public static final BlockEntry<SlabBlock> CUT_CALCITE_BRICK_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.CUT_CALCITE_BRICK_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(Blocks.CALCITE)
	));
	public static final BlockEntry<WallBlock> CUT_CALCITE_BRICK_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.CUT_CALCITE_BRICK_WALL,
		WallBlock::new,
		Properties.ofFullCopy(Blocks.CALCITE).forceSolidOn()
	));
	public static final BlockEntry<Block> SMALL_CALCITE_BRICKS = new BlockEntry<>(register(
		AllBlockItemIds.SMALL_CALCITE_BRICKS,
		Properties.ofFullCopy(Blocks.CALCITE)
	));
	public static final BlockEntry<StairBlock> SMALL_CALCITE_BRICK_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.SMALL_CALCITE_BRICK_STAIRS,
		settings -> new StairBlock(SMALL_CALCITE_BRICKS.get().defaultBlockState(), settings),
		Properties.ofFullCopy(Blocks.CALCITE)
	));
	public static final BlockEntry<SlabBlock> SMALL_CALCITE_BRICK_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.SMALL_CALCITE_BRICK_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(Blocks.CALCITE)
	));
	public static final BlockEntry<WallBlock> SMALL_CALCITE_BRICK_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.SMALL_CALCITE_BRICK_WALL,
		WallBlock::new,
		Properties.ofFullCopy(Blocks.CALCITE).forceSolidOn()
	));
	public static final BlockEntry<Block> LAYERED_CALCITE = new BlockEntry<>(register(
		AllBlockItemIds.LAYERED_CALCITE,
		Properties.ofFullCopy(Blocks.CALCITE)
	));
	public static final BlockEntry<ConnectedPillarBlock> CALCITE_PILLAR = new BlockEntry<>((ConnectedPillarBlock) register(
		AllBlockItemIds.CALCITE_PILLAR,
		ConnectedPillarBlock::new,
		Properties.ofFullCopy(Blocks.CALCITE)
	));
	public static final BlockEntry<Block> CUT_DRIPSTONE = new BlockEntry<>(register(
		AllBlockItemIds.CUT_DRIPSTONE,
		Properties.ofFullCopy(Blocks.DRIPSTONE_BLOCK)
	));
	public static final BlockEntry<StairBlock> CUT_DRIPSTONE_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.CUT_DRIPSTONE_STAIRS,
		settings -> new StairBlock(CUT_DRIPSTONE.get().defaultBlockState(), settings),
		Properties.ofFullCopy(Blocks.DRIPSTONE_BLOCK)
	));
	public static final BlockEntry<SlabBlock> CUT_DRIPSTONE_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.CUT_DRIPSTONE_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(Blocks.DRIPSTONE_BLOCK)
	));
	public static final BlockEntry<WallBlock> CUT_DRIPSTONE_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.CUT_DRIPSTONE_WALL,
		WallBlock::new,
		Properties.ofFullCopy(Blocks.DRIPSTONE_BLOCK).forceSolidOn()
	));
	public static final BlockEntry<Block> POLISHED_CUT_DRIPSTONE = new BlockEntry<>(register(
		AllBlockItemIds.POLISHED_CUT_DRIPSTONE,
		Properties.ofFullCopy(Blocks.DRIPSTONE_BLOCK)
	));
	public static final BlockEntry<StairBlock> POLISHED_CUT_DRIPSTONE_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.POLISHED_CUT_DRIPSTONE_STAIRS,
		settings -> new StairBlock(POLISHED_CUT_DRIPSTONE.get().defaultBlockState(), settings),
		Properties.ofFullCopy(Blocks.DRIPSTONE_BLOCK)
	));
	public static final BlockEntry<SlabBlock> POLISHED_CUT_DRIPSTONE_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.POLISHED_CUT_DRIPSTONE_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(Blocks.DRIPSTONE_BLOCK)
	));
	public static final BlockEntry<WallBlock> POLISHED_CUT_DRIPSTONE_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.POLISHED_CUT_DRIPSTONE_WALL,
		WallBlock::new,
		Properties.ofFullCopy(Blocks.DRIPSTONE_BLOCK).forceSolidOn()
	));
	public static final BlockEntry<Block> CUT_DRIPSTONE_BRICKS = new BlockEntry<>(register(
		AllBlockItemIds.CUT_DRIPSTONE_BRICKS,
		Properties.ofFullCopy(Blocks.DRIPSTONE_BLOCK)
	));
	public static final BlockEntry<StairBlock> CUT_DRIPSTONE_BRICK_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.CUT_DRIPSTONE_BRICK_STAIRS,
		settings -> new StairBlock(CUT_DRIPSTONE_BRICKS.get().defaultBlockState(), settings),
		Properties.ofFullCopy(Blocks.DRIPSTONE_BLOCK)
	));
	public static final BlockEntry<SlabBlock> CUT_DRIPSTONE_BRICK_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.CUT_DRIPSTONE_BRICK_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(Blocks.DRIPSTONE_BLOCK)
	));
	public static final BlockEntry<WallBlock> CUT_DRIPSTONE_BRICK_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.CUT_DRIPSTONE_BRICK_WALL,
		WallBlock::new,
		Properties.ofFullCopy(Blocks.DRIPSTONE_BLOCK).forceSolidOn()
	));
	public static final BlockEntry<Block> SMALL_DRIPSTONE_BRICKS = new BlockEntry<>(register(
		AllBlockItemIds.SMALL_DRIPSTONE_BRICKS,
		Properties.ofFullCopy(Blocks.DRIPSTONE_BLOCK)
	));
	public static final BlockEntry<StairBlock> SMALL_DRIPSTONE_BRICK_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.SMALL_DRIPSTONE_BRICK_STAIRS,
		settings -> new StairBlock(SMALL_DRIPSTONE_BRICKS.get().defaultBlockState(), settings),
		Properties.ofFullCopy(Blocks.DRIPSTONE_BLOCK)
	));
	public static final BlockEntry<SlabBlock> SMALL_DRIPSTONE_BRICK_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.SMALL_DRIPSTONE_BRICK_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(Blocks.DRIPSTONE_BLOCK)
	));
	public static final BlockEntry<WallBlock> SMALL_DRIPSTONE_BRICK_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.SMALL_DRIPSTONE_BRICK_WALL,
		WallBlock::new,
		Properties.ofFullCopy(Blocks.DRIPSTONE_BLOCK).forceSolidOn()
	));
	public static final BlockEntry<Block> LAYERED_DRIPSTONE = new BlockEntry<>(register(
		AllBlockItemIds.LAYERED_DRIPSTONE,
		Properties.ofFullCopy(Blocks.DRIPSTONE_BLOCK)
	));
	public static final BlockEntry<ConnectedPillarBlock> DRIPSTONE_PILLAR = new BlockEntry<>((ConnectedPillarBlock) register(
		AllBlockItemIds.DRIPSTONE_PILLAR,
		ConnectedPillarBlock::new,
		Properties.ofFullCopy(Blocks.DRIPSTONE_BLOCK)
	));
	public static final BlockEntry<Block> CUT_DEEPSLATE = new BlockEntry<>(register(
		AllBlockItemIds.CUT_DEEPSLATE,
		Properties.ofFullCopy(Blocks.DEEPSLATE)
	));
	public static final BlockEntry<StairBlock> CUT_DEEPSLATE_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.CUT_DEEPSLATE_STAIRS,
		settings -> new StairBlock(CUT_DEEPSLATE.get().defaultBlockState(), settings),
		Properties.ofFullCopy(Blocks.DEEPSLATE)
	));
	public static final BlockEntry<SlabBlock> CUT_DEEPSLATE_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.CUT_DEEPSLATE_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(Blocks.DEEPSLATE)
	));
	public static final BlockEntry<WallBlock> CUT_DEEPSLATE_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.CUT_DEEPSLATE_WALL,
		WallBlock::new,
		Properties.ofFullCopy(Blocks.DEEPSLATE).forceSolidOn()
	));
	public static final BlockEntry<Block> POLISHED_CUT_DEEPSLATE = new BlockEntry<>(register(
		AllBlockItemIds.POLISHED_CUT_DEEPSLATE,
		Properties.ofFullCopy(Blocks.DEEPSLATE)
	));
	public static final BlockEntry<StairBlock> POLISHED_CUT_DEEPSLATE_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.POLISHED_CUT_DEEPSLATE_STAIRS,
		settings -> new StairBlock(POLISHED_CUT_DEEPSLATE.get().defaultBlockState(), settings),
		Properties.ofFullCopy(Blocks.DEEPSLATE)
	));
	public static final BlockEntry<SlabBlock> POLISHED_CUT_DEEPSLATE_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.POLISHED_CUT_DEEPSLATE_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(Blocks.DEEPSLATE)
	));
	public static final BlockEntry<WallBlock> POLISHED_CUT_DEEPSLATE_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.POLISHED_CUT_DEEPSLATE_WALL,
		WallBlock::new,
		Properties.ofFullCopy(Blocks.DEEPSLATE).forceSolidOn()
	));
	public static final BlockEntry<Block> CUT_DEEPSLATE_BRICKS = new BlockEntry<>(register(
		AllBlockItemIds.CUT_DEEPSLATE_BRICKS,
		Properties.ofFullCopy(Blocks.DEEPSLATE)
	));
	public static final BlockEntry<StairBlock> CUT_DEEPSLATE_BRICK_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.CUT_DEEPSLATE_BRICK_STAIRS,
		settings -> new StairBlock(CUT_DEEPSLATE_BRICKS.get().defaultBlockState(), settings),
		Properties.ofFullCopy(Blocks.DEEPSLATE)
	));
	public static final BlockEntry<SlabBlock> CUT_DEEPSLATE_BRICK_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.CUT_DEEPSLATE_BRICK_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(Blocks.DEEPSLATE)
	));
	public static final BlockEntry<WallBlock> CUT_DEEPSLATE_BRICK_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.CUT_DEEPSLATE_BRICK_WALL,
		WallBlock::new,
		Properties.ofFullCopy(Blocks.DEEPSLATE).forceSolidOn()
	));
	public static final BlockEntry<Block> SMALL_DEEPSLATE_BRICKS = new BlockEntry<>(register(
		AllBlockItemIds.SMALL_DEEPSLATE_BRICKS,
		Properties.ofFullCopy(Blocks.DEEPSLATE)
	));
	public static final BlockEntry<StairBlock> SMALL_DEEPSLATE_BRICK_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.SMALL_DEEPSLATE_BRICK_STAIRS,
		settings -> new StairBlock(SMALL_DEEPSLATE_BRICKS.get().defaultBlockState(), settings),
		Properties.ofFullCopy(Blocks.DEEPSLATE)
	));
	public static final BlockEntry<SlabBlock> SMALL_DEEPSLATE_BRICK_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.SMALL_DEEPSLATE_BRICK_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(Blocks.DEEPSLATE)
	));
	public static final BlockEntry<WallBlock> SMALL_DEEPSLATE_BRICK_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.SMALL_DEEPSLATE_BRICK_WALL,
		WallBlock::new,
		Properties.ofFullCopy(Blocks.DEEPSLATE).forceSolidOn()
	));
	public static final BlockEntry<Block> LAYERED_DEEPSLATE = new BlockEntry<>(register(
		AllBlockItemIds.LAYERED_DEEPSLATE,
		Properties.ofFullCopy(Blocks.DEEPSLATE)
	));
	public static final BlockEntry<ConnectedPillarBlock> DEEPSLATE_PILLAR = new BlockEntry<>((ConnectedPillarBlock) register(
		AllBlockItemIds.DEEPSLATE_PILLAR,
		ConnectedPillarBlock::new,
		Properties.ofFullCopy(Blocks.DEEPSLATE)
	));
	public static final BlockEntry<Block> CUT_TUFF = new BlockEntry<>(register(AllBlockItemIds.CUT_TUFF, Properties.ofFullCopy(Blocks.TUFF)));
	public static final BlockEntry<StairBlock> CUT_TUFF_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.CUT_TUFF_STAIRS,
		settings -> new StairBlock(CUT_TUFF.get().defaultBlockState(), settings),
		Properties.ofFullCopy(Blocks.TUFF)
	));
	public static final BlockEntry<SlabBlock> CUT_TUFF_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.CUT_TUFF_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(Blocks.TUFF)
	));
	public static final BlockEntry<WallBlock> CUT_TUFF_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.CUT_TUFF_WALL,
		WallBlock::new,
		Properties.ofFullCopy(Blocks.TUFF).forceSolidOn()
	));
	public static final BlockEntry<Block> POLISHED_CUT_TUFF = new BlockEntry<>(register(
		AllBlockItemIds.POLISHED_CUT_TUFF,
		Properties.ofFullCopy(Blocks.TUFF)
	));
	public static final BlockEntry<StairBlock> POLISHED_CUT_TUFF_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.POLISHED_CUT_TUFF_STAIRS,
		settings -> new StairBlock(POLISHED_CUT_TUFF.get().defaultBlockState(), settings),
		Properties.ofFullCopy(Blocks.TUFF)
	));
	public static final BlockEntry<SlabBlock> POLISHED_CUT_TUFF_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.POLISHED_CUT_TUFF_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(Blocks.TUFF)
	));
	public static final BlockEntry<WallBlock> POLISHED_CUT_TUFF_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.POLISHED_CUT_TUFF_WALL,
		WallBlock::new,
		Properties.ofFullCopy(Blocks.TUFF).forceSolidOn()
	));
	public static final BlockEntry<Block> CUT_TUFF_BRICKS = new BlockEntry<>(register(
		AllBlockItemIds.CUT_TUFF_BRICKS,
		Properties.ofFullCopy(Blocks.TUFF)
	));
	public static final BlockEntry<StairBlock> CUT_TUFF_BRICK_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.CUT_TUFF_BRICK_STAIRS,
		settings -> new StairBlock(CUT_TUFF_BRICKS.get().defaultBlockState(), settings),
		Properties.ofFullCopy(Blocks.TUFF)
	));
	public static final BlockEntry<SlabBlock> CUT_TUFF_BRICK_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.CUT_TUFF_BRICK_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(Blocks.TUFF)
	));
	public static final BlockEntry<WallBlock> CUT_TUFF_BRICK_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.CUT_TUFF_BRICK_WALL,
		WallBlock::new,
		Properties.ofFullCopy(Blocks.TUFF).forceSolidOn()
	));
	public static final BlockEntry<Block> SMALL_TUFF_BRICKS = new BlockEntry<>(register(
		AllBlockItemIds.SMALL_TUFF_BRICKS,
		Properties.ofFullCopy(Blocks.TUFF)
	));
	public static final BlockEntry<StairBlock> SMALL_TUFF_BRICK_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.SMALL_TUFF_BRICK_STAIRS,
		settings -> new StairBlock(SMALL_TUFF_BRICKS.get().defaultBlockState(), settings),
		Properties.ofFullCopy(Blocks.TUFF)
	));
	public static final BlockEntry<SlabBlock> SMALL_TUFF_BRICK_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.SMALL_TUFF_BRICK_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(Blocks.TUFF)
	));
	public static final BlockEntry<WallBlock> SMALL_TUFF_BRICK_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.SMALL_TUFF_BRICK_WALL,
		WallBlock::new,
		Properties.ofFullCopy(Blocks.TUFF).forceSolidOn()
	));
	public static final BlockEntry<Block> LAYERED_TUFF = new BlockEntry<>(register(AllBlockItemIds.LAYERED_TUFF, Properties.ofFullCopy(Blocks.TUFF)));
	public static final BlockEntry<ConnectedPillarBlock> TUFF_PILLAR = new BlockEntry<>((ConnectedPillarBlock) register(
		AllBlockItemIds.TUFF_PILLAR,
		ConnectedPillarBlock::new,
		Properties.ofFullCopy(Blocks.TUFF)
	));
	public static final BlockEntry<Block> ASURINE = new BlockEntry<>(register(
		AllBlockItemIds.ASURINE,
		Properties.ofFullCopy(Blocks.DEEPSLATE).mapColor(MapColor.COLOR_BLUE).destroyTime(1.25f)
	));
	public static final BlockEntry<Block> CUT_ASURINE = new BlockEntry<>(register(AllBlockItemIds.CUT_ASURINE, Properties.ofFullCopy(ASURINE.get())));
	public static final BlockEntry<StairBlock> CUT_ASURINE_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.CUT_ASURINE_STAIRS,
		settings -> new StairBlock(CUT_ASURINE.get().defaultBlockState(), settings),
		Properties.ofFullCopy(ASURINE.get())
	));
	public static final BlockEntry<SlabBlock> CUT_ASURINE_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.CUT_ASURINE_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(ASURINE.get())
	));
	public static final BlockEntry<WallBlock> CUT_ASURINE_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.CUT_ASURINE_WALL,
		WallBlock::new,
		Properties.ofFullCopy(ASURINE.get()).forceSolidOn()
	));
	public static final BlockEntry<Block> POLISHED_CUT_ASURINE = new BlockEntry<>(register(
		AllBlockItemIds.POLISHED_CUT_ASURINE,
		Properties.ofFullCopy(ASURINE.get())
	));
	public static final BlockEntry<StairBlock> POLISHED_CUT_ASURINE_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.POLISHED_CUT_ASURINE_STAIRS,
		settings -> new StairBlock(POLISHED_CUT_ASURINE.get().defaultBlockState(), settings),
		Properties.ofFullCopy(ASURINE.get())
	));
	public static final BlockEntry<SlabBlock> POLISHED_CUT_ASURINE_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.POLISHED_CUT_ASURINE_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(ASURINE.get())
	));
	public static final BlockEntry<WallBlock> POLISHED_CUT_ASURINE_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.POLISHED_CUT_ASURINE_WALL,
		WallBlock::new,
		Properties.ofFullCopy(ASURINE.get()).forceSolidOn()
	));
	public static final BlockEntry<Block> CUT_ASURINE_BRICKS = new BlockEntry<>(register(
		AllBlockItemIds.CUT_ASURINE_BRICKS,
		Properties.ofFullCopy(ASURINE.get())
	));
	public static final BlockEntry<StairBlock> CUT_ASURINE_BRICK_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.CUT_ASURINE_BRICK_STAIRS,
		settings -> new StairBlock(CUT_ASURINE_BRICKS.get().defaultBlockState(), settings),
		Properties.ofFullCopy(ASURINE.get())
	));
	public static final BlockEntry<SlabBlock> CUT_ASURINE_BRICK_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.CUT_ASURINE_BRICK_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(ASURINE.get())
	));
	public static final BlockEntry<WallBlock> CUT_ASURINE_BRICK_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.CUT_ASURINE_BRICK_WALL,
		WallBlock::new,
		Properties.ofFullCopy(ASURINE.get()).forceSolidOn()
	));
	public static final BlockEntry<Block> SMALL_ASURINE_BRICKS = new BlockEntry<>(register(
		AllBlockItemIds.SMALL_ASURINE_BRICKS,
		Properties.ofFullCopy(ASURINE.get())
	));
	public static final BlockEntry<StairBlock> SMALL_ASURINE_BRICK_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.SMALL_ASURINE_BRICK_STAIRS,
		settings -> new StairBlock(SMALL_ASURINE_BRICKS.get().defaultBlockState(), settings),
		Properties.ofFullCopy(ASURINE.get())
	));
	public static final BlockEntry<SlabBlock> SMALL_ASURINE_BRICK_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.SMALL_ASURINE_BRICK_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(ASURINE.get())
	));
	public static final BlockEntry<WallBlock> SMALL_ASURINE_BRICK_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.SMALL_ASURINE_BRICK_WALL,
		WallBlock::new,
		Properties.ofFullCopy(ASURINE.get()).forceSolidOn()
	));
	public static final BlockEntry<Block> LAYERED_ASURINE = new BlockEntry<>(register(
		AllBlockItemIds.LAYERED_ASURINE,
		Properties.ofFullCopy(ASURINE.get())
	));
	public static final BlockEntry<ConnectedPillarBlock> ASURINE_PILLAR = new BlockEntry<>((ConnectedPillarBlock) register(
		AllBlockItemIds.ASURINE_PILLAR,
		ConnectedPillarBlock::new,
		Properties.ofFullCopy(ASURINE.get())
	));
	public static final BlockEntry<Block> CRIMSITE = new BlockEntry<>(register(
		AllBlockItemIds.CRIMSITE,
		Properties.ofFullCopy(Blocks.DEEPSLATE).mapColor(MapColor.COLOR_RED).destroyTime(1.25f)
	));
	public static final BlockEntry<Block> CUT_CRIMSITE = new BlockEntry<>(register(AllBlockItemIds.CUT_CRIMSITE, Properties.ofFullCopy(CRIMSITE.get())));
	public static final BlockEntry<StairBlock> CUT_CRIMSITE_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.CUT_CRIMSITE_STAIRS,
		settings -> new StairBlock(CUT_CRIMSITE.get().defaultBlockState(), settings),
		Properties.ofFullCopy(CRIMSITE.get())
	));
	public static final BlockEntry<SlabBlock> CUT_CRIMSITE_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.CUT_CRIMSITE_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(CRIMSITE.get())
	));
	public static final BlockEntry<WallBlock> CUT_CRIMSITE_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.CUT_CRIMSITE_WALL,
		WallBlock::new,
		Properties.ofFullCopy(CRIMSITE.get()).forceSolidOn()
	));
	public static final BlockEntry<Block> POLISHED_CUT_CRIMSITE = new BlockEntry<>(register(
		AllBlockItemIds.POLISHED_CUT_CRIMSITE,
		Properties.ofFullCopy(CRIMSITE.get())
	));
	public static final BlockEntry<StairBlock> POLISHED_CUT_CRIMSITE_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.POLISHED_CUT_CRIMSITE_STAIRS,
		settings -> new StairBlock(POLISHED_CUT_CRIMSITE.get().defaultBlockState(), settings),
		Properties.ofFullCopy(CRIMSITE.get())
	));
	public static final BlockEntry<SlabBlock> POLISHED_CUT_CRIMSITE_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.POLISHED_CUT_CRIMSITE_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(CRIMSITE.get())
	));
	public static final BlockEntry<WallBlock> POLISHED_CUT_CRIMSITE_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.POLISHED_CUT_CRIMSITE_WALL,
		WallBlock::new,
		Properties.ofFullCopy(CRIMSITE.get()).forceSolidOn()
	));
	public static final BlockEntry<Block> CUT_CRIMSITE_BRICKS = new BlockEntry<>(register(
		AllBlockItemIds.CUT_CRIMSITE_BRICKS,
		Properties.ofFullCopy(CRIMSITE.get())
	));
	public static final BlockEntry<StairBlock> CUT_CRIMSITE_BRICK_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.CUT_CRIMSITE_BRICK_STAIRS,
		settings -> new StairBlock(CUT_CRIMSITE_BRICKS.get().defaultBlockState(), settings),
		Properties.ofFullCopy(CRIMSITE.get())
	));
	public static final BlockEntry<SlabBlock> CUT_CRIMSITE_BRICK_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.CUT_CRIMSITE_BRICK_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(CRIMSITE.get())
	));
	public static final BlockEntry<WallBlock> CUT_CRIMSITE_BRICK_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.CUT_CRIMSITE_BRICK_WALL,
		WallBlock::new,
		Properties.ofFullCopy(CRIMSITE.get()).forceSolidOn()
	));
	public static final BlockEntry<Block> SMALL_CRIMSITE_BRICKS = new BlockEntry<>(register(
		AllBlockItemIds.SMALL_CRIMSITE_BRICKS,
		Properties.ofFullCopy(CRIMSITE.get())
	));
	public static final BlockEntry<StairBlock> SMALL_CRIMSITE_BRICK_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.SMALL_CRIMSITE_BRICK_STAIRS,
		settings -> new StairBlock(SMALL_CRIMSITE_BRICKS.get().defaultBlockState(), settings),
		Properties.ofFullCopy(CRIMSITE.get())
	));
	public static final BlockEntry<SlabBlock> SMALL_CRIMSITE_BRICK_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.SMALL_CRIMSITE_BRICK_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(CRIMSITE.get())
	));
	public static final BlockEntry<WallBlock> SMALL_CRIMSITE_BRICK_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.SMALL_CRIMSITE_BRICK_WALL,
		WallBlock::new,
		Properties.ofFullCopy(CRIMSITE.get()).forceSolidOn()
	));
	public static final BlockEntry<Block> LAYERED_CRIMSITE = new BlockEntry<>(register(
		AllBlockItemIds.LAYERED_CRIMSITE,
		Properties.ofFullCopy(CRIMSITE.get())
	));
	public static final BlockEntry<ConnectedPillarBlock> CRIMSITE_PILLAR = new BlockEntry<>((ConnectedPillarBlock) register(
		AllBlockItemIds.CRIMSITE_PILLAR,
		ConnectedPillarBlock::new,
		Properties.ofFullCopy(CRIMSITE.get())
	));
	public static final BlockEntry<Block> LIMESTONE = new BlockEntry<>(register(
		AllBlockItemIds.LIMESTONE,
		Properties.ofFullCopy(Blocks.SANDSTONE).mapColor(MapColor.SAND).destroyTime(1.25f)
	));
	public static final BlockEntry<Block> CUT_LIMESTONE = new BlockEntry<>(register(AllBlockItemIds.CUT_LIMESTONE, Properties.ofFullCopy(LIMESTONE.get())));
	public static final BlockEntry<StairBlock> CUT_LIMESTONE_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.CUT_LIMESTONE_STAIRS,
		settings -> new StairBlock(CUT_LIMESTONE.get().defaultBlockState(), settings),
		Properties.ofFullCopy(LIMESTONE.get())
	));
	public static final BlockEntry<SlabBlock> CUT_LIMESTONE_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.CUT_LIMESTONE_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(LIMESTONE.get())
	));
	public static final BlockEntry<WallBlock> CUT_LIMESTONE_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.CUT_LIMESTONE_WALL,
		WallBlock::new,
		Properties.ofFullCopy(LIMESTONE.get()).forceSolidOn()
	));
	public static final BlockEntry<Block> POLISHED_CUT_LIMESTONE = new BlockEntry<>(register(
		AllBlockItemIds.POLISHED_CUT_LIMESTONE,
		Properties.ofFullCopy(LIMESTONE.get())
	));
	public static final BlockEntry<StairBlock> POLISHED_CUT_LIMESTONE_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.POLISHED_CUT_LIMESTONE_STAIRS,
		settings -> new StairBlock(POLISHED_CUT_LIMESTONE.get().defaultBlockState(), settings),
		Properties.ofFullCopy(LIMESTONE.get())
	));
	public static final BlockEntry<SlabBlock> POLISHED_CUT_LIMESTONE_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.POLISHED_CUT_LIMESTONE_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(LIMESTONE.get())
	));
	public static final BlockEntry<WallBlock> POLISHED_CUT_LIMESTONE_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.POLISHED_CUT_LIMESTONE_WALL,
		WallBlock::new,
		Properties.ofFullCopy(LIMESTONE.get()).forceSolidOn()
	));
	public static final BlockEntry<Block> CUT_LIMESTONE_BRICKS = new BlockEntry<>(register(
		AllBlockItemIds.CUT_LIMESTONE_BRICKS,
		Properties.ofFullCopy(LIMESTONE.get())
	));
	public static final BlockEntry<StairBlock> CUT_LIMESTONE_BRICK_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.CUT_LIMESTONE_BRICK_STAIRS,
		settings -> new StairBlock(CUT_LIMESTONE_BRICKS.get().defaultBlockState(), settings),
		Properties.ofFullCopy(LIMESTONE.get())
	));
	public static final BlockEntry<SlabBlock> CUT_LIMESTONE_BRICK_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.CUT_LIMESTONE_BRICK_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(LIMESTONE.get())
	));
	public static final BlockEntry<WallBlock> CUT_LIMESTONE_BRICK_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.CUT_LIMESTONE_BRICK_WALL,
		WallBlock::new,
		Properties.ofFullCopy(LIMESTONE.get()).forceSolidOn()
	));
	public static final BlockEntry<Block> SMALL_LIMESTONE_BRICKS = new BlockEntry<>(register(
		AllBlockItemIds.SMALL_LIMESTONE_BRICKS,
		Properties.ofFullCopy(LIMESTONE.get())
	));
	public static final BlockEntry<StairBlock> SMALL_LIMESTONE_BRICK_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.SMALL_LIMESTONE_BRICK_STAIRS,
		settings -> new StairBlock(SMALL_LIMESTONE_BRICKS.get().defaultBlockState(), settings),
		Properties.ofFullCopy(LIMESTONE.get())
	));
	public static final BlockEntry<SlabBlock> SMALL_LIMESTONE_BRICK_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.SMALL_LIMESTONE_BRICK_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(LIMESTONE.get())
	));
	public static final BlockEntry<WallBlock> SMALL_LIMESTONE_BRICK_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.SMALL_LIMESTONE_BRICK_WALL,
		WallBlock::new,
		Properties.ofFullCopy(LIMESTONE.get()).forceSolidOn()
	));
	public static final BlockEntry<Block> LAYERED_LIMESTONE = new BlockEntry<>(register(
		AllBlockItemIds.LAYERED_LIMESTONE,
		Properties.ofFullCopy(LIMESTONE.get())
	));
	public static final BlockEntry<ConnectedPillarBlock> LIMESTONE_PILLAR = new BlockEntry<>((ConnectedPillarBlock) register(
		AllBlockItemIds.LIMESTONE_PILLAR,
		ConnectedPillarBlock::new,
		Properties.ofFullCopy(LIMESTONE.get())
	));
	public static final BlockEntry<Block> OCHRUM = new BlockEntry<>(register(
		AllBlockItemIds.OCHRUM,
		Properties.ofFullCopy(Blocks.CALCITE).mapColor(MapColor.TERRACOTTA_YELLOW).destroyTime(1.25f)
	));
	public static final BlockEntry<Block> CUT_OCHRUM = new BlockEntry<>(register(AllBlockItemIds.CUT_OCHRUM, Properties.ofFullCopy(OCHRUM.get())));
	public static final BlockEntry<StairBlock> CUT_OCHRUM_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.CUT_OCHRUM_STAIRS,
		settings -> new StairBlock(CUT_OCHRUM.get().defaultBlockState(), settings),
		Properties.ofFullCopy(OCHRUM.get())
	));
	public static final BlockEntry<SlabBlock> CUT_OCHRUM_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.CUT_OCHRUM_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(OCHRUM.get())
	));
	public static final BlockEntry<WallBlock> CUT_OCHRUM_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.CUT_OCHRUM_WALL,
		WallBlock::new,
		Properties.ofFullCopy(OCHRUM.get()).forceSolidOn()
	));
	public static final BlockEntry<Block> POLISHED_CUT_OCHRUM = new BlockEntry<>(register(
		AllBlockItemIds.POLISHED_CUT_OCHRUM,
		Properties.ofFullCopy(OCHRUM.get())
	));
	public static final BlockEntry<StairBlock> POLISHED_CUT_OCHRUM_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.POLISHED_CUT_OCHRUM_STAIRS,
		settings -> new StairBlock(POLISHED_CUT_OCHRUM.get().defaultBlockState(), settings),
		Properties.ofFullCopy(OCHRUM.get())
	));
	public static final BlockEntry<SlabBlock> POLISHED_CUT_OCHRUM_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.POLISHED_CUT_OCHRUM_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(OCHRUM.get())
	));
	public static final BlockEntry<WallBlock> POLISHED_CUT_OCHRUM_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.POLISHED_CUT_OCHRUM_WALL,
		WallBlock::new,
		Properties.ofFullCopy(OCHRUM.get()).forceSolidOn()
	));
	public static final BlockEntry<Block> CUT_OCHRUM_BRICKS = new BlockEntry<>(register(
		AllBlockItemIds.CUT_OCHRUM_BRICKS,
		Properties.ofFullCopy(OCHRUM.get())
	));
	public static final BlockEntry<StairBlock> CUT_OCHRUM_BRICK_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.CUT_OCHRUM_BRICK_STAIRS,
		settings -> new StairBlock(CUT_OCHRUM_BRICKS.get().defaultBlockState(), settings),
		Properties.ofFullCopy(OCHRUM.get())
	));
	public static final BlockEntry<SlabBlock> CUT_OCHRUM_BRICK_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.CUT_OCHRUM_BRICK_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(OCHRUM.get())
	));
	public static final BlockEntry<WallBlock> CUT_OCHRUM_BRICK_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.CUT_OCHRUM_BRICK_WALL,
		WallBlock::new,
		Properties.ofFullCopy(OCHRUM.get()).forceSolidOn()
	));
	public static final BlockEntry<Block> SMALL_OCHRUM_BRICKS = new BlockEntry<>(register(
		AllBlockItemIds.SMALL_OCHRUM_BRICKS,
		Properties.ofFullCopy(OCHRUM.get())
	));
	public static final BlockEntry<StairBlock> SMALL_OCHRUM_BRICK_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.SMALL_OCHRUM_BRICK_STAIRS,
		settings -> new StairBlock(SMALL_OCHRUM_BRICKS.get().defaultBlockState(), settings),
		Properties.ofFullCopy(OCHRUM.get())
	));
	public static final BlockEntry<SlabBlock> SMALL_OCHRUM_BRICK_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.SMALL_OCHRUM_BRICK_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(OCHRUM.get())
	));
	public static final BlockEntry<WallBlock> SMALL_OCHRUM_BRICK_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.SMALL_OCHRUM_BRICK_WALL,
		WallBlock::new,
		Properties.ofFullCopy(OCHRUM.get()).forceSolidOn()
	));
	public static final BlockEntry<Block> LAYERED_OCHRUM = new BlockEntry<>(register(AllBlockItemIds.LAYERED_OCHRUM, Properties.ofFullCopy(OCHRUM.get())));
	public static final BlockEntry<ConnectedPillarBlock> OCHRUM_PILLAR = new BlockEntry<>((ConnectedPillarBlock) register(
		AllBlockItemIds.OCHRUM_PILLAR,
		ConnectedPillarBlock::new,
		Properties.ofFullCopy(OCHRUM.get())
	));
	public static final BlockEntry<Block> SCORIA = new BlockEntry<>(register(
		AllBlockItemIds.SCORIA,
		Properties.ofFullCopy(Blocks.BLACKSTONE).mapColor(MapColor.COLOR_BROWN)
	));
	public static final BlockEntry<Block> CUT_SCORIA = new BlockEntry<>(register(AllBlockItemIds.CUT_SCORIA, Properties.ofFullCopy(SCORIA.get())));
	public static final BlockEntry<StairBlock> CUT_SCORIA_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.CUT_SCORIA_STAIRS,
		settings -> new StairBlock(CUT_SCORIA.get().defaultBlockState(), settings),
		Properties.ofFullCopy(SCORIA.get())
	));
	public static final BlockEntry<SlabBlock> CUT_SCORIA_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.CUT_SCORIA_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(SCORIA.get())
	));
	public static final BlockEntry<WallBlock> CUT_SCORIA_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.CUT_SCORIA_WALL,
		WallBlock::new,
		Properties.ofFullCopy(SCORIA.get()).forceSolidOn()
	));
	public static final BlockEntry<Block> POLISHED_CUT_SCORIA = new BlockEntry<>(register(
		AllBlockItemIds.POLISHED_CUT_SCORIA,
		Properties.ofFullCopy(SCORIA.get())
	));
	public static final BlockEntry<StairBlock> POLISHED_CUT_SCORIA_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.POLISHED_CUT_SCORIA_STAIRS,
		settings -> new StairBlock(POLISHED_CUT_SCORIA.get().defaultBlockState(), settings),
		Properties.ofFullCopy(SCORIA.get())
	));
	public static final BlockEntry<SlabBlock> POLISHED_CUT_SCORIA_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.POLISHED_CUT_SCORIA_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(SCORIA.get())
	));
	public static final BlockEntry<WallBlock> POLISHED_CUT_SCORIA_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.POLISHED_CUT_SCORIA_WALL,
		WallBlock::new,
		Properties.ofFullCopy(SCORIA.get()).forceSolidOn()
	));
	public static final BlockEntry<Block> CUT_SCORIA_BRICKS = new BlockEntry<>(register(
		AllBlockItemIds.CUT_SCORIA_BRICKS,
		Properties.ofFullCopy(SCORIA.get())
	));
	public static final BlockEntry<StairBlock> CUT_SCORIA_BRICK_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.CUT_SCORIA_BRICK_STAIRS,
		settings -> new StairBlock(CUT_SCORIA_BRICKS.get().defaultBlockState(), settings),
		Properties.ofFullCopy(SCORIA.get())
	));
	public static final BlockEntry<SlabBlock> CUT_SCORIA_BRICK_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.CUT_SCORIA_BRICK_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(SCORIA.get())
	));
	public static final BlockEntry<WallBlock> CUT_SCORIA_BRICK_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.CUT_SCORIA_BRICK_WALL,
		WallBlock::new,
		Properties.ofFullCopy(SCORIA.get()).forceSolidOn()
	));
	public static final BlockEntry<Block> SMALL_SCORIA_BRICKS = new BlockEntry<>(register(
		AllBlockItemIds.SMALL_SCORIA_BRICKS,
		Properties.ofFullCopy(SCORIA.get())
	));
	public static final BlockEntry<StairBlock> SMALL_SCORIA_BRICK_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.SMALL_SCORIA_BRICK_STAIRS,
		settings -> new StairBlock(SMALL_SCORIA_BRICKS.get().defaultBlockState(), settings),
		Properties.ofFullCopy(SCORIA.get())
	));
	public static final BlockEntry<SlabBlock> SMALL_SCORIA_BRICK_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.SMALL_SCORIA_BRICK_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(SCORIA.get())
	));
	public static final BlockEntry<WallBlock> SMALL_SCORIA_BRICK_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.SMALL_SCORIA_BRICK_WALL,
		WallBlock::new,
		Properties.ofFullCopy(SCORIA.get()).forceSolidOn()
	));
	public static final BlockEntry<Block> LAYERED_SCORIA = new BlockEntry<>(register(AllBlockItemIds.LAYERED_SCORIA, Properties.ofFullCopy(SCORIA.get())));
	public static final BlockEntry<ConnectedPillarBlock> SCORIA_PILLAR = new BlockEntry<>((ConnectedPillarBlock) register(
		AllBlockItemIds.SCORIA_PILLAR,
		ConnectedPillarBlock::new,
		Properties.ofFullCopy(SCORIA.get())
	));
	public static final BlockEntry<Block> SCORCHIA = new BlockEntry<>(register(
		AllBlockItemIds.SCORCHIA,
		Properties.ofFullCopy(Blocks.BLACKSTONE).mapColor(MapColor.TERRACOTTA_GRAY)
	));
	public static final BlockEntry<Block> CUT_SCORCHIA = new BlockEntry<>(register(AllBlockItemIds.CUT_SCORCHIA, Properties.ofFullCopy(SCORCHIA.get())));
	public static final BlockEntry<StairBlock> CUT_SCORCHIA_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.CUT_SCORCHIA_STAIRS,
		settings -> new StairBlock(CUT_SCORCHIA.get().defaultBlockState(), settings),
		Properties.ofFullCopy(SCORCHIA.get())
	));
	public static final BlockEntry<SlabBlock> CUT_SCORCHIA_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.CUT_SCORCHIA_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(SCORCHIA.get())
	));
	public static final BlockEntry<WallBlock> CUT_SCORCHIA_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.CUT_SCORCHIA_WALL,
		WallBlock::new,
		Properties.ofFullCopy(SCORCHIA.get()).forceSolidOn()
	));
	public static final BlockEntry<Block> POLISHED_CUT_SCORCHIA = new BlockEntry<>(register(
		AllBlockItemIds.POLISHED_CUT_SCORCHIA,
		Properties.ofFullCopy(SCORCHIA.get())
	));
	public static final BlockEntry<StairBlock> POLISHED_CUT_SCORCHIA_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.POLISHED_CUT_SCORCHIA_STAIRS,
		settings -> new StairBlock(POLISHED_CUT_SCORCHIA.get().defaultBlockState(), settings),
		Properties.ofFullCopy(SCORCHIA.get())
	));
	public static final BlockEntry<SlabBlock> POLISHED_CUT_SCORCHIA_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.POLISHED_CUT_SCORCHIA_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(SCORCHIA.get())
	));
	public static final BlockEntry<WallBlock> POLISHED_CUT_SCORCHIA_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.POLISHED_CUT_SCORCHIA_WALL,
		WallBlock::new,
		Properties.ofFullCopy(SCORCHIA.get()).forceSolidOn()
	));
	public static final BlockEntry<Block> CUT_SCORCHIA_BRICKS = new BlockEntry<>(register(
		AllBlockItemIds.CUT_SCORCHIA_BRICKS,
		Properties.ofFullCopy(SCORCHIA.get())
	));
	public static final BlockEntry<StairBlock> CUT_SCORCHIA_BRICK_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.CUT_SCORCHIA_BRICK_STAIRS,
		settings -> new StairBlock(CUT_SCORCHIA_BRICKS.get().defaultBlockState(), settings),
		Properties.ofFullCopy(SCORCHIA.get())
	));
	public static final BlockEntry<SlabBlock> CUT_SCORCHIA_BRICK_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.CUT_SCORCHIA_BRICK_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(SCORCHIA.get())
	));
	public static final BlockEntry<WallBlock> CUT_SCORCHIA_BRICK_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.CUT_SCORCHIA_BRICK_WALL,
		WallBlock::new,
		Properties.ofFullCopy(SCORCHIA.get()).forceSolidOn()
	));
	public static final BlockEntry<Block> SMALL_SCORCHIA_BRICKS = new BlockEntry<>(register(
		AllBlockItemIds.SMALL_SCORCHIA_BRICKS,
		Properties.ofFullCopy(SCORCHIA.get())
	));
	public static final BlockEntry<StairBlock> SMALL_SCORCHIA_BRICK_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.SMALL_SCORCHIA_BRICK_STAIRS,
		settings -> new StairBlock(SMALL_SCORCHIA_BRICKS.get().defaultBlockState(), settings),
		Properties.ofFullCopy(SCORCHIA.get())
	));
	public static final BlockEntry<SlabBlock> SMALL_SCORCHIA_BRICK_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.SMALL_SCORCHIA_BRICK_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(SCORCHIA.get())
	));
	public static final BlockEntry<WallBlock> SMALL_SCORCHIA_BRICK_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.SMALL_SCORCHIA_BRICK_WALL,
		WallBlock::new,
		Properties.ofFullCopy(SCORCHIA.get()).forceSolidOn()
	));
	public static final BlockEntry<Block> LAYERED_SCORCHIA = new BlockEntry<>(register(
		AllBlockItemIds.LAYERED_SCORCHIA,
		Properties.ofFullCopy(SCORCHIA.get())
	));
	public static final BlockEntry<ConnectedPillarBlock> SCORCHIA_PILLAR = new BlockEntry<>((ConnectedPillarBlock) register(
		AllBlockItemIds.SCORCHIA_PILLAR,
		ConnectedPillarBlock::new,
		Properties.ofFullCopy(SCORCHIA.get())
	));
	public static final BlockEntry<Block> VERIDIUM = new BlockEntry<>(register(
		AllBlockItemIds.VERIDIUM,
		Properties.ofFullCopy(Blocks.TUFF).mapColor(MapColor.WARPED_NYLIUM).destroyTime(1.25f)
	));
	public static final BlockEntry<Block> CUT_VERIDIUM = new BlockEntry<>(register(AllBlockItemIds.CUT_VERIDIUM, Properties.ofFullCopy(VERIDIUM.get())));
	public static final BlockEntry<StairBlock> CUT_VERIDIUM_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.CUT_VERIDIUM_STAIRS,
		settings -> new StairBlock(CUT_VERIDIUM.get().defaultBlockState(), settings),
		Properties.ofFullCopy(VERIDIUM.get())
	));
	public static final BlockEntry<SlabBlock> CUT_VERIDIUM_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.CUT_VERIDIUM_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(VERIDIUM.get())
	));
	public static final BlockEntry<WallBlock> CUT_VERIDIUM_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.CUT_VERIDIUM_WALL,
		WallBlock::new,
		Properties.ofFullCopy(VERIDIUM.get()).forceSolidOn()
	));
	public static final BlockEntry<Block> POLISHED_CUT_VERIDIUM = new BlockEntry<>(register(
		AllBlockItemIds.POLISHED_CUT_VERIDIUM,
		Properties.ofFullCopy(VERIDIUM.get())
	));
	public static final BlockEntry<StairBlock> POLISHED_CUT_VERIDIUM_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.POLISHED_CUT_VERIDIUM_STAIRS,
		settings -> new StairBlock(POLISHED_CUT_VERIDIUM.get().defaultBlockState(), settings),
		Properties.ofFullCopy(VERIDIUM.get())
	));
	public static final BlockEntry<SlabBlock> POLISHED_CUT_VERIDIUM_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.POLISHED_CUT_VERIDIUM_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(VERIDIUM.get())
	));
	public static final BlockEntry<WallBlock> POLISHED_CUT_VERIDIUM_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.POLISHED_CUT_VERIDIUM_WALL,
		WallBlock::new,
		Properties.ofFullCopy(VERIDIUM.get()).forceSolidOn()
	));
	public static final BlockEntry<Block> CUT_VERIDIUM_BRICKS = new BlockEntry<>(register(
		AllBlockItemIds.CUT_VERIDIUM_BRICKS,
		Properties.ofFullCopy(VERIDIUM.get())
	));
	public static final BlockEntry<StairBlock> CUT_VERIDIUM_BRICK_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.CUT_VERIDIUM_BRICK_STAIRS,
		settings -> new StairBlock(CUT_VERIDIUM_BRICKS.get().defaultBlockState(), settings),
		Properties.ofFullCopy(VERIDIUM.get())
	));
	public static final BlockEntry<SlabBlock> CUT_VERIDIUM_BRICK_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.CUT_VERIDIUM_BRICK_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(VERIDIUM.get())
	));
	public static final BlockEntry<WallBlock> CUT_VERIDIUM_BRICK_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.CUT_VERIDIUM_BRICK_WALL,
		WallBlock::new,
		Properties.ofFullCopy(VERIDIUM.get()).forceSolidOn()
	));
	public static final BlockEntry<Block> SMALL_VERIDIUM_BRICKS = new BlockEntry<>(register(
		AllBlockItemIds.SMALL_VERIDIUM_BRICKS,
		Properties.ofFullCopy(VERIDIUM.get())
	));
	public static final BlockEntry<StairBlock> SMALL_VERIDIUM_BRICK_STAIRS = new BlockEntry<>((StairBlock) register(
		AllBlockItemIds.SMALL_VERIDIUM_BRICK_STAIRS,
		settings -> new StairBlock(SMALL_VERIDIUM_BRICKS.get().defaultBlockState(), settings),
		Properties.ofFullCopy(VERIDIUM.get())
	));
	public static final BlockEntry<SlabBlock> SMALL_VERIDIUM_BRICK_SLAB = new BlockEntry<>((SlabBlock) register(
		AllBlockItemIds.SMALL_VERIDIUM_BRICK_SLAB,
		SlabBlock::new,
		Properties.ofFullCopy(VERIDIUM.get())
	));
	public static final BlockEntry<WallBlock> SMALL_VERIDIUM_BRICK_WALL = new BlockEntry<>((WallBlock) register(
		AllBlockItemIds.SMALL_VERIDIUM_BRICK_WALL,
		WallBlock::new,
		Properties.ofFullCopy(VERIDIUM.get()).forceSolidOn()
	));
	public static final BlockEntry<Block> LAYERED_VERIDIUM = new BlockEntry<>(register(
		AllBlockItemIds.LAYERED_VERIDIUM,
		Properties.ofFullCopy(VERIDIUM.get())
	));
	public static final BlockEntry<ConnectedPillarBlock> VERIDIUM_PILLAR = new BlockEntry<>((ConnectedPillarBlock) register(
		AllBlockItemIds.VERIDIUM_PILLAR,
		ConnectedPillarBlock::new,
		Properties.ofFullCopy(VERIDIUM.get())
	));
	public static final BlockEntry<Block> COPYCAT_BASE = new BlockEntry<>(register(
		AllBlockItemIds.COPYCAT_BASE,
		Properties.ofFullCopy(Blocks.GOLD_BLOCK).mapColor(MapColor.GLOW_LICHEN)
	));
	public static final BlockEntry<WrenchableDirectionalBlock> COPYCAT_BARS = new BlockEntry<>((WrenchableDirectionalBlock) register(
		AllBlockItemIds.COPYCAT_BARS,
		WrenchableDirectionalBlock::new,
		Properties.of()
	));
	public static final BlockEntry<CopycatStepBlock> COPYCAT_STEP = new BlockEntry<>((CopycatStepBlock) register(
		AllBlockItemIds.COPYCAT_STEP,
		CopycatStepBlock::new,
		Properties.ofFullCopy(Blocks.GOLD_BLOCK).forceSolidOn().noOcclusion().mapColor(MapColor.NONE)
			.isValidSpawn(Blocks::never).emissiveRendering(CopycatStepBlock::hasEmissiveLighting)
	));
	public static final BlockEntry<CopycatPanelBlock> COPYCAT_PANEL = new BlockEntry<>((CopycatPanelBlock) register(
		AllBlockItemIds.COPYCAT_PANEL,
		CopycatPanelBlock::new,
		Properties.ofFullCopy(Blocks.GOLD_BLOCK).noOcclusion().mapColor(MapColor.NONE).isValidSpawn(Blocks::never)
			.emissiveRendering(CopycatPanelBlock::hasEmissiveLighting)
	));

	public static final BlockEntry<FluidBlock> HONEY = new BlockEntry<>(AllFluidEntries.HONEY.block = (FluidBlock) register(
		AllBlockIds.HONEY,
		AllFluids::honeyBlock,
		Properties.ofFullCopy(Blocks.WATER).mapColor(MapColor.TERRACOTTA_YELLOW)
	));
	public static final BlockEntry<FluidBlock> CHOCOLATE = new BlockEntry<>(AllFluidEntries.CHOCOLATE.block = (FluidBlock) register(
		AllBlockIds.CHOCOLATE,
		AllFluids::chocolateBlock,
		Properties.ofFullCopy(Blocks.WATER).mapColor(MapColor.TERRACOTTA_BROWN)
	));

	public static <T extends BlockBehaviour> Function<WeatheringCopper.WeatherState, Properties> copied(
		WeatheringCopperCollection.ByState<T> states
	) {
		return state -> Properties.ofFullCopy(states.pick(state));
	}

	public static <T extends Block, R> BiFunction<WeatherState, Properties, R> create(
		WeatheringCopperCollection.ByState<T> states,
		BiFunction<BlockState, Properties, R> factory
	) {
		return (state, properties) -> factory.apply(states.pick(state).defaultBlockState(), properties);
	}

	public static <T extends Block, R> BiFunction<WeatherState, Properties, R> create(
		WeatheringCopperCollection.ByState<T> states,
		TriFunction<WeatherState, BlockState, Properties, R> factory
	) {
		return (state, properties) -> factory.apply(state, states.pick(state).defaultBlockState(), properties);
	}

	private static BiFunction<WeatherState, Properties, Block> createIgnoreState(Function<Properties, Block> factory) {
		return (_, properties) -> factory.apply(properties);
	}

	public static Block createBlockIgnoreState(final WeatherState state, final Properties properties) {
		return new Block(properties);
	}

	public static void init() {
		CStress.setNoImpact(COGWHEEL.get());
		CStress.setNoImpact(LARGE_COGWHEEL.get());
		CStress.setNoImpact(SHAFT.get());
		CStress.setNoImpact(SEQUENCED_GEARSHIFT.get());
		CStress.setNoImpact(GANTRY_SHAFT.get());
		CStress.setNoImpact(ROTATION_SPEED_CONTROLLER.get());
		CStress.setNoImpact(GEARBOX.get());
		CStress.setNoImpact(BELT.get());
		CStress.setNoImpact(CLUTCH.get());
		CStress.setNoImpact(ENCASED_CHAIN_DRIVE.get());
		CStress.setNoImpact(ADJUSTABLE_CHAIN_GEARSHIFT.get());
		CStress.setNoImpact(ANDESITE_ENCASED_SHAFT.get());
		CStress.setNoImpact(BRASS_ENCASED_SHAFT.get());
		CStress.setNoImpact(ANDESITE_ENCASED_COGWHEEL.get());
		CStress.setNoImpact(BRASS_ENCASED_COGWHEEL.get());
		CStress.setNoImpact(ANDESITE_ENCASED_LARGE_COGWHEEL.get());
		CStress.setNoImpact(BRASS_ENCASED_LARGE_COGWHEEL.get());
		CStress.setNoImpact(SPEEDOMETER.get());
		CStress.setNoImpact(STRESSOMETER.get());
		CStress.setNoImpact(DISPLAY_BOARD.get());
		CStress.setNoImpact(FLYWHEEL.get());
		CStress.setImpact(CHAIN_CONVEYOR.get(), 1);
		CStress.setImpact(CUCKOO_CLOCK.get(), 1);
		CStress.setImpact(MYSTERIOUS_CUCKOO_CLOCK.get(), 1);
		CStress.setImpact(MECHANICAL_ARM.get(), 2.0);
		CStress.setImpact(WEIGHTED_EJECTOR.get(), 2.0);
		CStress.setImpact(ENCASED_FAN.get(), 2.0);
		CStress.setImpact(MECHANICAL_CRAFTER.get(), 2.0);
		CStress.setImpact(MECHANICAL_BEARING.get(), 4.0);
		CStress.setImpact(MECHANICAL_PISTON.get(), 4.0);
		CStress.setImpact(STICKY_MECHANICAL_PISTON.get(), 4.0);
		CStress.setImpact(GLASS_FLUID_PIPE.get(), 4.0);
		CStress.setImpact(MECHANICAL_PUMP.get(), 4.0);
		CStress.setImpact(ROPE_PULLEY.get(), 4.0);
		CStress.setImpact(MILLSTONE.get(), 4.0);
		CStress.setImpact(MECHANICAL_SAW.get(), 4.0);
		CStress.setImpact(MECHANICAL_MIXER.get(), 4.0);
		CStress.setImpact(HOSE_PULLEY.get(), 4.0);
		CStress.setImpact(COPPER_BACKTANK.get(), 4.0);
		CStress.setImpact(NETHERITE_BACKTANK.get(), 4.0);
		CStress.setImpact(DEPLOYER.get(), 4.0);
		CStress.setImpact(TURNTABLE.get(), 4.0);
		CStress.setImpact(MECHANICAL_DRILL.get(), 4.0);
		CStress.setImpact(CLOCKWORK_BEARING.get(), 4.0);
		CStress.setImpact(ELEVATOR_PULLEY.get(), 4.0);
		CStress.setImpact(MECHANICAL_PRESS.get(), 8.0);
		CStress.setImpact(CRUSHING_WHEEL.get(), 8.0);
		CStress.setCapacity(HAND_CRANK.get(), 8.0);
		CStress.setCapacity(COPPER_VALVE_HANDLE.get(), 8.0);
		VALVE_HANDLE.forEach(CStress.setCapacity(8.0));
		CStress.setCapacity(WATER_WHEEL.get(), 32);
		CStress.setCapacity(LARGE_WATER_WHEEL.get(), 128.0);
		CStress.setCapacity(WINDMILL_BEARING.get(), 512.0);
		CStress.setCapacity(STEAM_ENGINE.get(), 1024.0);
		CStress.setCapacity(CREATIVE_MOTOR.get(), 16384.0);
	}
}
