package com.simibubi.create;

import java.util.function.Predicate;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.content.contraptions.actors.contraptionControls.ContraptionControlsRenderer;
import com.simibubi.create.content.contraptions.actors.contraptionControls.ContraptionControlsVisual;
import com.simibubi.create.content.contraptions.actors.harvester.HarvesterRenderer;
import com.simibubi.create.content.contraptions.actors.harvester.HarvesterVisual;
import com.simibubi.create.content.contraptions.actors.psi.PSIVisual;
import com.simibubi.create.content.contraptions.actors.psi.PortableStorageInterfaceRenderer;
import com.simibubi.create.content.contraptions.actors.roller.RollerRenderer;
import com.simibubi.create.content.contraptions.actors.roller.RollerVisual;
import com.simibubi.create.content.contraptions.bearing.BearingRenderer;
import com.simibubi.create.content.contraptions.bearing.BearingVisual;
import com.simibubi.create.content.contraptions.chassis.StickerRenderer;
import com.simibubi.create.content.contraptions.chassis.StickerVisual;
import com.simibubi.create.content.contraptions.elevator.ElevatorPulleyRenderer;
import com.simibubi.create.content.contraptions.elevator.ElevatorPulleyVisual;
import com.simibubi.create.content.contraptions.gantry.GantryCarriageRenderer;
import com.simibubi.create.content.contraptions.gantry.GantryCarriageVisual;
import com.simibubi.create.content.contraptions.pulley.HosePulleyVisual;
import com.simibubi.create.content.contraptions.pulley.PulleyRenderer;
import com.simibubi.create.content.contraptions.pulley.RopePulleyVisual;
import com.simibubi.create.content.decoration.placard.PlacardRenderer;
import com.simibubi.create.content.decoration.slidingDoor.SlidingDoorRenderer;
import com.simibubi.create.content.decoration.slidingDoor.SlidingDoorVisual;
import com.simibubi.create.content.decoration.steamWhistle.WhistleRenderer;
import com.simibubi.create.content.decoration.steamWhistle.WhistleVisual;
import com.simibubi.create.content.equipment.armor.BacktankRenderer;
import com.simibubi.create.content.equipment.armor.BacktankVisual;
import com.simibubi.create.content.equipment.bell.BellRenderer;
import com.simibubi.create.content.equipment.bell.BellVisual;
import com.simibubi.create.content.equipment.toolbox.ToolBoxVisual;
import com.simibubi.create.content.equipment.toolbox.ToolboxRenderer;
import com.simibubi.create.content.fluids.PumpVisual;
import com.simibubi.create.content.fluids.drain.ItemDrainRenderer;
import com.simibubi.create.content.fluids.hosePulley.HosePulleyRenderer;
import com.simibubi.create.content.fluids.pipes.GlassPipeVisual;
import com.simibubi.create.content.fluids.pipes.TransparentStraightPipeRenderer;
import com.simibubi.create.content.fluids.pipes.valve.FluidValveRenderer;
import com.simibubi.create.content.fluids.pipes.valve.FluidValveVisual;
import com.simibubi.create.content.fluids.pump.PumpRenderer;
import com.simibubi.create.content.fluids.spout.SpoutRenderer;
import com.simibubi.create.content.fluids.spout.SpoutVisual;
import com.simibubi.create.content.fluids.tank.FluidTankRenderer;
import com.simibubi.create.content.kinetics.base.EncasedShaftRenderer;
import com.simibubi.create.content.kinetics.base.OrientedRotatingVisual;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import com.simibubi.create.content.kinetics.belt.BeltRenderer;
import com.simibubi.create.content.kinetics.belt.BeltVisual;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorRenderer;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorVisual;
import com.simibubi.create.content.kinetics.clock.CuckooClockRenderer;
import com.simibubi.create.content.kinetics.clock.CuckooClockVisual;
import com.simibubi.create.content.kinetics.crafter.MechanicalCrafterRenderer;
import com.simibubi.create.content.kinetics.crafter.MechanicalCrafterVisual;
import com.simibubi.create.content.kinetics.crank.HandCrankRenderer;
import com.simibubi.create.content.kinetics.crank.HandCrankVisual;
import com.simibubi.create.content.kinetics.crank.ValveHandleRenderer;
import com.simibubi.create.content.kinetics.crank.ValveHandleVisual;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelVisual;
import com.simibubi.create.content.kinetics.deployer.DeployerRenderer;
import com.simibubi.create.content.kinetics.deployer.DeployerVisual;
import com.simibubi.create.content.kinetics.drill.DrillRenderer;
import com.simibubi.create.content.kinetics.drill.DrillVisual;
import com.simibubi.create.content.kinetics.fan.EncasedFanRenderer;
import com.simibubi.create.content.kinetics.fan.FanVisual;
import com.simibubi.create.content.kinetics.flywheel.FlywheelRenderer;
import com.simibubi.create.content.kinetics.flywheel.FlywheelVisual;
import com.simibubi.create.content.kinetics.gantry.GantryShaftRenderer;
import com.simibubi.create.content.kinetics.gauge.GaugeRenderer;
import com.simibubi.create.content.kinetics.gauge.GaugeVisual.Speed;
import com.simibubi.create.content.kinetics.gauge.GaugeVisual.Stress;
import com.simibubi.create.content.kinetics.gearbox.GearboxRenderer;
import com.simibubi.create.content.kinetics.gearbox.GearboxVisual;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmRenderer;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmVisual;
import com.simibubi.create.content.kinetics.millstone.MillstoneRenderer;
import com.simibubi.create.content.kinetics.millstone.MillstoneVisual;
import com.simibubi.create.content.kinetics.mixer.MechanicalMixerRenderer;
import com.simibubi.create.content.kinetics.mixer.MixerVisual;
import com.simibubi.create.content.kinetics.motor.CreativeMotorRenderer;
import com.simibubi.create.content.kinetics.press.MechanicalPressRenderer;
import com.simibubi.create.content.kinetics.press.PressVisual;
import com.simibubi.create.content.kinetics.saw.SawRenderer;
import com.simibubi.create.content.kinetics.saw.SawVisual;
import com.simibubi.create.content.kinetics.simpleRelays.BracketedKineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.simpleRelays.BracketedKineticBlockEntityVisual;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedLargeCogRenderer;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedLargeCogVisual;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedSmallCogRenderer;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedSmallCogVisual;
import com.simibubi.create.content.kinetics.steamEngine.PoweredShaftRenderer;
import com.simibubi.create.content.kinetics.steamEngine.SteamEngineRenderer;
import com.simibubi.create.content.kinetics.steamEngine.SteamEngineVisual;
import com.simibubi.create.content.kinetics.transmission.SplitShaftRenderer;
import com.simibubi.create.content.kinetics.transmission.SplitShaftVisual;
import com.simibubi.create.content.kinetics.turntable.TurntableVisual;
import com.simibubi.create.content.kinetics.waterwheel.WaterWheelRenderer;
import com.simibubi.create.content.kinetics.waterwheel.WaterWheelVisual;
import com.simibubi.create.content.logistics.chute.ChuteRenderer;
import com.simibubi.create.content.logistics.chute.SmartChuteRenderer;
import com.simibubi.create.content.logistics.depot.DepotRenderer;
import com.simibubi.create.content.logistics.depot.EjectorRenderer;
import com.simibubi.create.content.logistics.depot.EjectorVisual;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelRenderer;
import com.simibubi.create.content.logistics.funnel.FunnelRenderer;
import com.simibubi.create.content.logistics.funnel.FunnelVisual;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportRenderer;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportVisual;
import com.simibubi.create.content.logistics.packagePort.postbox.PostboxRenderer;
import com.simibubi.create.content.logistics.packager.PackagerRenderer;
import com.simibubi.create.content.logistics.packager.PackagerVisual;
import com.simibubi.create.content.logistics.tableCloth.TableClothRenderer;
import com.simibubi.create.content.logistics.tunnel.BeltTunnelRenderer;
import com.simibubi.create.content.logistics.tunnel.BeltTunnelVisual;
import com.simibubi.create.content.processing.basin.BasinRenderer;
import com.simibubi.create.content.processing.burner.BlazeBurnerRenderer;
import com.simibubi.create.content.processing.burner.BlazeBurnerVisual;
import com.simibubi.create.content.redstone.analogLever.AnalogLeverRenderer;
import com.simibubi.create.content.redstone.analogLever.AnalogLeverVisual;
import com.simibubi.create.content.redstone.deskBell.DeskBellRenderer;
import com.simibubi.create.content.redstone.deskBell.DeskBellVisual;
import com.simibubi.create.content.redstone.diodes.BrassDiodeRenderer;
import com.simibubi.create.content.redstone.diodes.BrassDiodeVisual;
import com.simibubi.create.content.redstone.displayLink.LinkBulbRenderer;
import com.simibubi.create.content.redstone.link.controller.LecternControllerRenderer;
import com.simibubi.create.content.redstone.nixieTube.NixieTubeRenderer;
import com.simibubi.create.content.schematics.cannon.SchematicannonRenderer;
import com.simibubi.create.content.schematics.cannon.SchematicannonVisual;
import com.simibubi.create.content.trains.bogey.BogeyBlockEntityRenderer;
import com.simibubi.create.content.trains.bogey.BogeyBlockEntityVisual;
import com.simibubi.create.content.trains.display.FlapDisplayRenderer;
import com.simibubi.create.content.trains.display.FlapDisplayVisual;
import com.simibubi.create.content.trains.observer.TrackObserverRenderer;
import com.simibubi.create.content.trains.observer.TrackObserverVisual;
import com.simibubi.create.content.trains.signal.SignalRenderer;
import com.simibubi.create.content.trains.signal.SignalVisual;
import com.simibubi.create.content.trains.station.StationRenderer;
import com.simibubi.create.content.trains.track.TrackRenderer;
import com.simibubi.create.content.trains.track.TrackVisual;
import com.simibubi.create.foundation.blockEntity.renderer.FilterBlockEntityRenderer;
import com.simibubi.create.foundation.blockEntity.renderer.LinkBlockEntityRenderer;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer.Factory;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class AllBlockEntityRenders {
	public static <T extends BlockEntity, P extends T, S extends BlockEntityRenderState> void visual(
		BlockEntityType<P> type,
		BlockEntityRendererProvider<T, S> rendererFactory,
		Factory<P> visualizerFactory
	) {
		visual(type, rendererFactory, visualizerFactory, blockEntity -> true);
	}

	public static <T extends BlockEntity, P extends T, S extends BlockEntityRenderState> void normal(
		BlockEntityType<P> type,
		BlockEntityRendererProvider<T, S> rendererFactory,
		Factory<P> visualizerFactory
	) {
		visual(type, rendererFactory, visualizerFactory, blockEntity -> false);
	}

	public static <T extends BlockEntity, P extends T, S extends BlockEntityRenderState> void visual(
		BlockEntityType<P> type,
		BlockEntityRendererProvider<T, S> rendererFactory,
		Factory<P> visualizerFactory,
		Predicate<P> skipVanillaRender
	) {
		render(type, rendererFactory);
		SimpleBlockEntityVisualizer.builder(type).factory(visualizerFactory).skipVanillaRender(skipVanillaRender)
			.apply();
	}

	public static <T extends BlockEntity, P extends T, S extends BlockEntityRenderState> void render(
		BlockEntityType<P> type,
		BlockEntityRendererProvider<T, S> rendererFactory
	) {
		Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type), rendererFactory);
	}

	public static void register() {
		visual(
			AllBlockEntityTypes.BRACKETED_KINETIC.get(),
			BracketedKineticBlockEntityRenderer::new,
			BracketedKineticBlockEntityVisual::create
		);
		visual(
			AllBlockEntityTypes.MOTOR.get(),
			CreativeMotorRenderer::new,
			OrientedRotatingVisual.of(AllPartialModels.SHAFT_HALF)
		);
		visual(AllBlockEntityTypes.ROTATION_SPEED_CONTROLLER.get(), ShaftRenderer::new, SingleAxisRotatingVisual::shaft);
		visual(AllBlockEntityTypes.WATER_WHEEL.get(), WaterWheelRenderer::standard, WaterWheelVisual::standard);
		visual(AllBlockEntityTypes.LARGE_WATER_WHEEL.get(), WaterWheelRenderer::large, WaterWheelVisual::large);
		render(AllBlockEntityTypes.DEPOT.get(), DepotRenderer::new);
		visual(AllBlockEntityTypes.BELT.get(), BeltRenderer::new, BeltVisual::new, BeltVisual::shouldSkipVanillaRender);
		visual(AllBlockEntityTypes.GEARBOX.get(), GearboxRenderer::new, GearboxVisual::new);
		visual(AllBlockEntityTypes.CLUTCH.get(), SplitShaftRenderer::new, SplitShaftVisual::new);
		visual(AllBlockEntityTypes.GEARSHIFT.get(), SplitShaftRenderer::new, SplitShaftVisual::new);
		visual(AllBlockEntityTypes.SEQUENCED_GEARSHIFT.get(), SplitShaftRenderer::new, SplitShaftVisual::new);
		visual(AllBlockEntityTypes.ENCASED_SHAFT.get(), EncasedShaftRenderer::new, SingleAxisRotatingVisual::encasedShaft);
		visual(
			AllBlockEntityTypes.ADJUSTABLE_CHAIN_GEARSHIFT.get(),
			EncasedShaftRenderer::defaultShaft,
			SingleAxisRotatingVisual::encasedShaft
		);
		normal(AllBlockEntityTypes.CHAIN_CONVEYOR.get(), ChainConveyorRenderer::new, ChainConveyorVisual::new);
		visual(AllBlockEntityTypes.ENCASED_COGWHEEL.get(), EncasedSmallCogRenderer::new, EncasedSmallCogVisual::new);
		visual(AllBlockEntityTypes.ENCASED_LARGE_COGWHEEL.get(), EncasedLargeCogRenderer::new, EncasedLargeCogVisual::new);
		visual(AllBlockEntityTypes.HAND_CRANK.get(), HandCrankRenderer::new, HandCrankVisual::new);
		visual(AllBlockEntityTypes.VALVE_HANDLE.get(), ValveHandleRenderer::new, ValveHandleVisual::new);
		visual(AllBlockEntityTypes.WINDMILL_BEARING.get(), BearingRenderer::new, BearingVisual::new);
		visual(AllBlockEntityTypes.MECHANICAL_PUMP.get(), PumpRenderer::new, PumpVisual::new);
		render(AllBlockEntityTypes.FLUID_TANK.get(), FluidTankRenderer::new);
		render(AllBlockEntityTypes.CREATIVE_FLUID_TANK.get(), FluidTankRenderer::new);
		visual(AllBlockEntityTypes.GLASS_FLUID_PIPE.get(), TransparentStraightPipeRenderer::new, GlassPipeVisual::new);
		visual(AllBlockEntityTypes.STEAM_ENGINE.get(), SteamEngineRenderer::new, SteamEngineVisual::new);
		visual(
			AllBlockEntityTypes.POWERED_SHAFT.get(),
			PoweredShaftRenderer::new,
			SingleAxisRotatingVisual.of(AllPartialModels.POWERED_SHAFT)
		);
		visual(AllBlockEntityTypes.HEATER.get(), BlazeBurnerRenderer::new, BlazeBurnerVisual::new);
		visual(AllBlockEntityTypes.MECHANICAL_PRESS.get(), MechanicalPressRenderer::new, PressVisual::new);
		normal(AllBlockEntityTypes.WEIGHTED_EJECTOR.get(), EjectorRenderer::new, EjectorVisual::new);
		visual(AllBlockEntityTypes.ROPE_PULLEY.get(), PulleyRenderer::new, RopePulleyVisual::new);
		visual(AllBlockEntityTypes.MILLSTONE.get(), MillstoneRenderer::new, MillstoneVisual::new);
		visual(AllBlockEntityTypes.ENCASED_FAN.get(), EncasedFanRenderer::new, FanVisual::new);
		visual(
			AllBlockEntityTypes.PECULIAR_BELL.get(),
			BellRenderer.of(AllPartialModels.PECULIAR_BELL),
			BellVisual.of(AllPartialModels.PECULIAR_BELL)
		);
		visual(
			AllBlockEntityTypes.HAUNTED_BELL.get(),
			BellRenderer.of(AllPartialModels.HAUNTED_BELL),
			BellVisual.of(AllPartialModels.HAUNTED_BELL)
		);
		normal(AllBlockEntityTypes.SAW.get(), SawRenderer::new, SawVisual::new);
		render(AllBlockEntityTypes.BASIN.get(), BasinRenderer::new);
		normal(AllBlockEntityTypes.FUNNEL.get(), FunnelRenderer::new, FunnelVisual::new);
		normal(AllBlockEntityTypes.ANDESITE_TUNNEL.get(), BeltTunnelRenderer::new, BeltTunnelVisual::new);
		normal(AllBlockEntityTypes.BRASS_TUNNEL.get(), BeltTunnelRenderer::new, BeltTunnelVisual::new);
		render(AllBlockEntityTypes.CHUTE.get(), ChuteRenderer::new);
		render(AllBlockEntityTypes.SMART_CHUTE.get(), SmartChuteRenderer::new);
		visual(AllBlockEntityTypes.MECHANICAL_PISTON.get(), ShaftRenderer::new, SingleAxisRotatingVisual::shaft);
		visual(AllBlockEntityTypes.HARVESTER.get(), HarvesterRenderer::new, HarvesterVisual::new);
		visual(AllBlockEntityTypes.MECHANICAL_BEARING.get(), BearingRenderer::new, BearingVisual::new);
		visual(AllBlockEntityTypes.PORTABLE_FLUID_INTERFACE.get(), PortableStorageInterfaceRenderer::new, PSIVisual::new);
		visual(AllBlockEntityTypes.PORTABLE_STORAGE_INTERFACE.get(), PortableStorageInterfaceRenderer::new, PSIVisual::new);
		visual(AllBlockEntityTypes.SPEEDOMETER.get(), GaugeRenderer::speed, Speed::new);
		visual(AllBlockEntityTypes.STRESSOMETER.get(), GaugeRenderer::stress, Stress::new);
		visual(AllBlockEntityTypes.CUCKOO_CLOCK.get(), CuckooClockRenderer::new, CuckooClockVisual::new);
		visual(AllBlockEntityTypes.MECHANICAL_MIXER.get(), MechanicalMixerRenderer::new, MixerVisual::new);
		visual(AllBlockEntityTypes.HOSE_PULLEY.get(), HosePulleyRenderer::new, HosePulleyVisual::new);
		normal(AllBlockEntityTypes.SPOUT.get(), SpoutRenderer::new, SpoutVisual::new);
		render(AllBlockEntityTypes.ITEM_DRAIN.get(), ItemDrainRenderer::new);
		visual(AllBlockEntityTypes.STEAM_WHISTLE.get(), WhistleRenderer::new, WhistleVisual::new);
		visual(AllBlockEntityTypes.BACKTANK.get(), BacktankRenderer::new, BacktankVisual::new);
		normal(AllBlockEntityTypes.DEPLOYER.get(), DeployerRenderer::new, DeployerVisual::new);
		visual(
			AllBlockEntityTypes.TURNTABLE.get(),
			SingleAxisRotatingRenderer.of(AllPartialModels.TURNTABLE),
			TurntableVisual::new
		);
		visual(AllBlockEntityTypes.DRILL.get(), DrillRenderer::new, DrillVisual::new);
		visual(AllBlockEntityTypes.GANTRY_SHAFT.get(), GantryShaftRenderer::new, OrientedRotatingVisual::gantryShaft);
		visual(AllBlockEntityTypes.GANTRY_PINION.get(), GantryCarriageRenderer::new, GantryCarriageVisual::new);
		visual(AllBlockEntityTypes.CLOCKWORK_BEARING.get(), BearingRenderer::new, BearingVisual::new);
		visual(
			AllBlockEntityTypes.CRUSHING_WHEEL.get(),
			SingleAxisRotatingRenderer.of(AllPartialModels.CRUSHING_WHEEL),
			CrushingWheelVisual::new
		);
		normal(AllBlockEntityTypes.FLAP_DISPLAY.get(), FlapDisplayRenderer::new, FlapDisplayVisual::new);
		render(AllBlockEntityTypes.DISPLAY_LINK.get(), LinkBulbRenderer::new);
		render(AllBlockEntityTypes.NIXIE_TUBE.get(), NixieTubeRenderer::new);
		visual(AllBlockEntityTypes.FLUID_VALVE.get(), FluidValveRenderer::new, FluidValveVisual::new);
		render(AllBlockEntityTypes.SMART_FLUID_PIPE.get(), FilterBlockEntityRenderer::new);
		visual(AllBlockEntityTypes.ANALOG_LEVER.get(), AnalogLeverRenderer::new, AnalogLeverVisual::new);
		render(AllBlockEntityTypes.REDSTONE_LINK.get(), LinkBlockEntityRenderer::new);
		visual(AllBlockEntityTypes.PULSE_REPEATER.get(), BrassDiodeRenderer::new, BrassDiodeVisual::new);
		visual(AllBlockEntityTypes.PULSE_EXTENDER.get(), BrassDiodeRenderer::new, BrassDiodeVisual::new);
		visual(AllBlockEntityTypes.PULSE_TIMER.get(), BrassDiodeRenderer::new, BrassDiodeVisual::new);
		render(AllBlockEntityTypes.SMART_OBSERVER.get(), FilterBlockEntityRenderer::new);
		render(AllBlockEntityTypes.THRESHOLD_SWITCH.get(), FilterBlockEntityRenderer::new);
		visual(AllBlockEntityTypes.STICKER.get(), StickerRenderer::new, StickerVisual::new);
		normal(
			AllBlockEntityTypes.CONTRAPTION_CONTROLS.get(),
			ContraptionControlsRenderer::new,
			ContraptionControlsVisual::new
		);
		visual(AllBlockEntityTypes.ELEVATOR_PULLEY.get(), ElevatorPulleyRenderer::new, ElevatorPulleyVisual::new);
		visual(AllBlockEntityTypes.SLIDING_DOOR.get(), SlidingDoorRenderer::new, SlidingDoorVisual::create);
		visual(AllBlockEntityTypes.DESK_BELL.get(), DeskBellRenderer::new, DeskBellVisual::new);
		normal(AllBlockEntityTypes.MECHANICAL_CRAFTER.get(), MechanicalCrafterRenderer::new, MechanicalCrafterVisual::new);
		render(AllBlockEntityTypes.CREATIVE_CRATE.get(), FilterBlockEntityRenderer::new);
		normal(AllBlockEntityTypes.MECHANICAL_ARM.get(), ArmRenderer::new, ArmVisual::new);
		visual(AllBlockEntityTypes.TRACK.get(), TrackRenderer::new, TrackVisual::new);
		visual(AllBlockEntityTypes.BOGEY.get(), BogeyBlockEntityRenderer::new, BogeyBlockEntityVisual::new);
		visual(AllBlockEntityTypes.TRACK_SIGNAL.get(), SignalRenderer::new, SignalVisual::new);
		render(AllBlockEntityTypes.TRACK_STATION.get(), StationRenderer::new);
		normal(AllBlockEntityTypes.TRACK_OBSERVER.get(), TrackObserverRenderer::new, TrackObserverVisual::new);
		normal(AllBlockEntityTypes.MECHANICAL_ROLLER.get(), RollerRenderer::new, RollerVisual::new);
		render(AllBlockEntityTypes.LECTERN_CONTROLLER.get(), LecternControllerRenderer::new);
		normal(AllBlockEntityTypes.PACKAGER.get(), PackagerRenderer::new, PackagerVisual::new);
		render(AllBlockEntityTypes.PACKAGER_LINK.get(), LinkBulbRenderer::new);
		normal(AllBlockEntityTypes.REPACKAGER.get(), PackagerRenderer::new, PackagerVisual::new);
		render(AllBlockEntityTypes.TABLE_CLOTH.get(), TableClothRenderer::new);
		render(AllBlockEntityTypes.PACKAGE_POSTBOX.get(), PostboxRenderer::new);
		normal(AllBlockEntityTypes.PACKAGE_FROGPORT.get(), FrogportRenderer::new, FrogportVisual::new);
		render(AllBlockEntityTypes.FACTORY_PANEL.get(), FactoryPanelRenderer::new);
		visual(AllBlockEntityTypes.FLYWHEEL.get(), FlywheelRenderer::new, FlywheelVisual::new);
		render(AllBlockEntityTypes.ITEM_HATCH.get(), FilterBlockEntityRenderer::new);
		render(AllBlockEntityTypes.PLACARD.get(), PlacardRenderer::new);
		visual(AllBlockEntityTypes.TOOLBOX.get(), ToolboxRenderer::new, ToolBoxVisual::new);
		normal(AllBlockEntityTypes.SCHEMATICANNON.get(), SchematicannonRenderer::new, SchematicannonVisual::new);
	}
}
