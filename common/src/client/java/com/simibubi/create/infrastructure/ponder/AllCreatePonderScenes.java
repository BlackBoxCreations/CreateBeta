package com.simibubi.create.infrastructure.ponder;

import java.util.Arrays;

import com.simibubi.create.AllItems;
import com.simibubi.create.content.trains.track.TrackMaterial;
import com.simibubi.create.infrastructure.ponder.scenes.ArmScenes;
import com.simibubi.create.infrastructure.ponder.scenes.BearingScenes;
import com.simibubi.create.infrastructure.ponder.scenes.BeltScenes;
import com.simibubi.create.infrastructure.ponder.scenes.CartAssemblerScenes;
import com.simibubi.create.infrastructure.ponder.scenes.ChainDriveScenes;
import com.simibubi.create.infrastructure.ponder.scenes.ChassisScenes;
import com.simibubi.create.infrastructure.ponder.scenes.ChuteScenes;
import com.simibubi.create.infrastructure.ponder.scenes.CrafterScenes;
import com.simibubi.create.infrastructure.ponder.scenes.DeployerScenes;
import com.simibubi.create.infrastructure.ponder.scenes.DetectorScenes;
import com.simibubi.create.infrastructure.ponder.scenes.DisplayScenes;
import com.simibubi.create.infrastructure.ponder.scenes.EjectorScenes;
import com.simibubi.create.infrastructure.ponder.scenes.ElevatorScenes;
import com.simibubi.create.infrastructure.ponder.scenes.FanScenes;
import com.simibubi.create.infrastructure.ponder.scenes.FunnelScenes;
import com.simibubi.create.infrastructure.ponder.scenes.GantryScenes;
import com.simibubi.create.infrastructure.ponder.scenes.ItemVaultScenes;
import com.simibubi.create.infrastructure.ponder.scenes.KineticsScenes;
import com.simibubi.create.infrastructure.ponder.scenes.MechanicalDrillScenes;
import com.simibubi.create.infrastructure.ponder.scenes.MechanicalSawScenes;
import com.simibubi.create.infrastructure.ponder.scenes.MovementActorScenes;
import com.simibubi.create.infrastructure.ponder.scenes.PistonScenes;
import com.simibubi.create.infrastructure.ponder.scenes.ProcessingScenes;
import com.simibubi.create.infrastructure.ponder.scenes.PulleyScenes;
import com.simibubi.create.infrastructure.ponder.scenes.RedstoneScenes;
import com.simibubi.create.infrastructure.ponder.scenes.RedstoneScenes2;
import com.simibubi.create.infrastructure.ponder.scenes.RollerScenes;
import com.simibubi.create.infrastructure.ponder.scenes.SteamScenes;
import com.simibubi.create.infrastructure.ponder.scenes.TunnelScenes;
import com.simibubi.create.infrastructure.ponder.scenes.fluid.DrainScenes;
import com.simibubi.create.infrastructure.ponder.scenes.fluid.FluidMovementActorScenes;
import com.simibubi.create.infrastructure.ponder.scenes.fluid.FluidTankScenes;
import com.simibubi.create.infrastructure.ponder.scenes.fluid.HosePulleyScenes;
import com.simibubi.create.infrastructure.ponder.scenes.fluid.PipeScenes;
import com.simibubi.create.infrastructure.ponder.scenes.fluid.PumpScenes;
import com.simibubi.create.infrastructure.ponder.scenes.fluid.SpoutScenes;
import com.simibubi.create.infrastructure.ponder.scenes.highLogistics.FactoryGaugeScenes;
import com.simibubi.create.infrastructure.ponder.scenes.highLogistics.FrogAndConveyorScenes;
import com.simibubi.create.infrastructure.ponder.scenes.highLogistics.PackagerScenes;
import com.simibubi.create.infrastructure.ponder.scenes.highLogistics.PostboxScenes;
import com.simibubi.create.infrastructure.ponder.scenes.highLogistics.RepackagerScenes;
import com.simibubi.create.infrastructure.ponder.scenes.highLogistics.RequesterAndShopScenes;
import com.simibubi.create.infrastructure.ponder.scenes.highLogistics.StockLinkScenes;
import com.simibubi.create.infrastructure.ponder.scenes.highLogistics.StockTickerScenes;
import com.simibubi.create.infrastructure.ponder.scenes.highLogistics.TableClothScenes;
import com.simibubi.create.infrastructure.ponder.scenes.trains.TrackObserverScenes;
import com.simibubi.create.infrastructure.ponder.scenes.trains.TrackScenes;
import com.simibubi.create.infrastructure.ponder.scenes.trains.TrainScenes;
import com.simibubi.create.infrastructure.ponder.scenes.trains.TrainSignalScenes;
import com.simibubi.create.infrastructure.ponder.scenes.trains.TrainStationScenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class AllCreatePonderScenes {

	public static void register(PonderSceneRegistrationHelper<Identifier> helper) {
		PonderSceneRegistrationHelper<Item> HELPER = helper.withKeyFunction(BuiltInRegistries.ITEM::getKey);

		HELPER.forComponents(AllItems.SHAFT.get())
			.addStoryBoard("shaft/relay", KineticsScenes::shaftAsRelay, AllCreatePonderTags.KINETIC_RELAYS);
		HELPER.forComponents(AllItems.SHAFT.get(), AllItems.ANDESITE_ENCASED_SHAFT.get(), AllItems.BRASS_ENCASED_SHAFT.get())
			.addStoryBoard("shaft/encasing", KineticsScenes::shaftsCanBeEncased);

		HELPER.forComponents(AllItems.COGWHEEL.get())
			.addStoryBoard("cog/small", KineticsScenes::cogAsRelay, AllCreatePonderTags.KINETIC_RELAYS)
			.addStoryBoard("cog/speedup", KineticsScenes::cogsSpeedUp)
			.addStoryBoard("cog/encasing", KineticsScenes::cogwheelsCanBeEncased);

		HELPER.forComponents(AllItems.LARGE_COGWHEEL.get()).addStoryBoard("cog/speedup", KineticsScenes::cogsSpeedUp)
			.addStoryBoard("cog/large", KineticsScenes::largeCogAsRelay, AllCreatePonderTags.KINETIC_RELAYS)
			.addStoryBoard("cog/encasing", KineticsScenes::cogwheelsCanBeEncased);

		HELPER.forComponents(AllItems.BELT_CONNECTOR.get())
			.addStoryBoard("belt/connect", BeltScenes::beltConnector, AllCreatePonderTags.KINETIC_RELAYS)
			.addStoryBoard("belt/directions", BeltScenes::directions)
			.addStoryBoard("belt/transport", BeltScenes::transport, AllCreatePonderTags.LOGISTICS)
			.addStoryBoard("belt/encasing", BeltScenes::beltsCanBeEncased);

		HELPER.forComponents(AllItems.ANDESITE_CASING.get(), AllItems.BRASS_CASING.get())
			.addStoryBoard("shaft/encasing", KineticsScenes::shaftsCanBeEncased)
			.addStoryBoard("belt/encasing", BeltScenes::beltsCanBeEncased);

		HELPER.forComponents(AllItems.GEARBOX.get(), AllItems.VERTICAL_GEARBOX.get())
			.addStoryBoard("gearbox", KineticsScenes::gearbox, AllCreatePonderTags.KINETIC_RELAYS);

		HELPER.addStoryBoard(AllItems.CLUTCH.get(), "clutch", KineticsScenes::clutch, AllCreatePonderTags.KINETIC_RELAYS);
		HELPER.addStoryBoard(
			AllItems.GEARSHIFT.get(),
			"gearshift",
			KineticsScenes::gearshift,
			AllCreatePonderTags.KINETIC_RELAYS
		);

		HELPER.forComponents(AllItems.SEQUENCED_GEARSHIFT.get())
			.addStoryBoard("sequenced_gearshift", KineticsScenes::sequencedGearshift);

		HELPER.forComponents(AllItems.ENCASED_FAN.get())
			.addStoryBoard("fan/direction", FanScenes::direction, AllCreatePonderTags.KINETIC_APPLIANCES)
			.addStoryBoard("fan/processing", FanScenes::processing);

		HELPER.forComponents(AllItems.CREATIVE_MOTOR.get())
			.addStoryBoard("creative_motor", KineticsScenes::creativeMotor, AllCreatePonderTags.KINETIC_SOURCES)
			.addStoryBoard("creative_motor_mojang", KineticsScenes::creativeMotorMojang);
		HELPER.addStoryBoard(
			AllItems.WATER_WHEEL.get(),
			"water_wheel",
			KineticsScenes::waterWheel,
			AllCreatePonderTags.KINETIC_SOURCES
		);
		HELPER.addStoryBoard(
			AllItems.LARGE_WATER_WHEEL.get(),
			"large_water_wheel",
			KineticsScenes::largeWaterWheel,
			AllCreatePonderTags.KINETIC_SOURCES
		);

		HELPER.addStoryBoard(
			AllItems.HAND_CRANK.get(),
			"hand_crank",
			KineticsScenes::handCrank,
			AllCreatePonderTags.KINETIC_SOURCES
		);

		HELPER.addStoryBoard(
			AllItems.COPPER_VALVE_HANDLE.get(),
			"valve_handle",
			KineticsScenes::valveHandle,
			AllCreatePonderTags.KINETIC_SOURCES
		);
		HELPER.forComponents(AllItems.VALVE_HANDLE).addStoryBoard("valve_handle", KineticsScenes::valveHandle);

		HELPER.addStoryBoard(
			AllItems.ENCASED_CHAIN_DRIVE.get(),
			"chain_drive/relay",
			ChainDriveScenes::chainDriveAsRelay,
			AllCreatePonderTags.KINETIC_RELAYS
		);
		HELPER.forComponents(AllItems.ENCASED_CHAIN_DRIVE.get(), AllItems.ADJUSTABLE_CHAIN_GEARSHIFT.get())
			.addStoryBoard("chain_drive/gearshift", ChainDriveScenes::adjustableChainGearshift);

		HELPER.forComponents(AllItems.ROTATION_SPEED_CONTROLLER.get())
			.addStoryBoard("speed_controller", KineticsScenes::speedController);

		HELPER.addStoryBoard(AllItems.SPEEDOMETER.get(), "gauges", KineticsScenes::speedometer);
		HELPER.addStoryBoard(AllItems.STRESSOMETER.get(), "gauges", KineticsScenes::stressometer);

		HELPER.addStoryBoard(AllItems.MILLSTONE.get(), "millstone", ProcessingScenes::millstone);
		HELPER.addStoryBoard(AllItems.CRUSHING_WHEEL.get(), "crushing_wheel", ProcessingScenes::crushingWheels);
		HELPER.addStoryBoard(AllItems.MECHANICAL_MIXER.get(), "mechanical_mixer/mixing", ProcessingScenes::mixing);
		HELPER.forComponents(AllItems.MECHANICAL_PRESS.get())
			.addStoryBoard("mechanical_press/pressing", ProcessingScenes::pressing)
			.addStoryBoard("mechanical_press/compacting", ProcessingScenes::compacting);
		HELPER.forComponents(AllItems.BASIN.get()).addStoryBoard("basin", ProcessingScenes::basin)
			.addStoryBoard("mechanical_mixer/mixing", ProcessingScenes::mixing)
			.addStoryBoard("mechanical_press/compacting", ProcessingScenes::compacting);
		HELPER.addStoryBoard(AllItems.EMPTY_BLAZE_BURNER.get(), "empty_blaze_burner", ProcessingScenes::emptyBlazeBurner);
		HELPER.addStoryBoard(AllItems.BLAZE_BURNER.get(), "blaze_burner", ProcessingScenes::blazeBurner);
		HELPER.addStoryBoard(AllItems.DEPOT.get(), "depot", BeltScenes::depot);
		HELPER.forComponents(AllItems.WEIGHTED_EJECTOR.get()).addStoryBoard("weighted_ejector/eject", EjectorScenes::ejector)
			.addStoryBoard("weighted_ejector/split", EjectorScenes::splitY)
			.addStoryBoard("weighted_ejector/redstone", EjectorScenes::redstone);

		HELPER.forComponents(AllItems.MECHANICAL_CRAFTER.get())
			.addStoryBoard("mechanical_crafter/setup", CrafterScenes::setup)
			.addStoryBoard("mechanical_crafter/connect", CrafterScenes::connect);
		HELPER.forComponents(AllItems.MECHANICAL_CRAFTER.get(), AllItems.CRAFTER_SLOT_COVER.get())
			.addStoryBoard("mechanical_crafter/covers", CrafterScenes::covers);

		HELPER.forComponents(AllItems.ITEM_VAULT.get())
			.addStoryBoard("item_vault/storage", ItemVaultScenes::storage, AllCreatePonderTags.LOGISTICS)
			.addStoryBoard("item_vault/sizes", ItemVaultScenes::sizes);

		HELPER.forComponents(AllItems.CHUTE.get())
			.addStoryBoard("chute/downward", ChuteScenes::downward, AllCreatePonderTags.LOGISTICS)
			.addStoryBoard("chute/upward", ChuteScenes::upward);
		HELPER.forComponents(AllItems.CHUTE.get(), AllItems.SMART_CHUTE.get()).addStoryBoard("chute/smart", ChuteScenes::smart);

		HELPER.addStoryBoard(AllItems.BRASS_FUNNEL.get(), "funnels/brass", FunnelScenes::brass);
		HELPER.forComponents(AllItems.ANDESITE_FUNNEL.get(), AllItems.BRASS_FUNNEL.get())
			.addStoryBoard("funnels/intro", FunnelScenes::intro, AllCreatePonderTags.LOGISTICS)
			.addStoryBoard("funnels/direction", FunnelScenes::directionality)
			.addStoryBoard("funnels/compat", FunnelScenes::compat)
			.addStoryBoard("funnels/redstone", FunnelScenes::redstone)
			.addStoryBoard("funnels/transposer", FunnelScenes::transposer);
		HELPER.addStoryBoard(AllItems.ANDESITE_FUNNEL.get(), "funnels/brass", FunnelScenes::brass);

		HELPER.addStoryBoard(AllItems.ANDESITE_TUNNEL.get(), "tunnels/andesite", TunnelScenes::andesite);
		HELPER.forComponents(AllItems.BRASS_TUNNEL.get()).addStoryBoard("tunnels/brass", TunnelScenes::brass)
			.addStoryBoard("tunnels/brass_modes", TunnelScenes::brassModes);

		HELPER.forComponents(AllItems.LINEAR_CHASSIS.get(), AllItems.SECONDARY_LINEAR_CHASSIS.get())
			.addStoryBoard("chassis/linear_group", ChassisScenes::linearGroup, AllCreatePonderTags.CONTRAPTION_ASSEMBLY)
			.addStoryBoard("chassis/linear_attachment", ChassisScenes::linearAttachement);
		HELPER.forComponents(AllItems.RADIAL_CHASSIS.get())
			.addStoryBoard("chassis/radial", ChassisScenes::radial, AllCreatePonderTags.CONTRAPTION_ASSEMBLY);
		HELPER.forComponents(AllItems.SUPER_GLUE.get())
			.addStoryBoard("super_glue", ChassisScenes::superGlue, AllCreatePonderTags.CONTRAPTION_ASSEMBLY);
		HELPER.forComponents(AllItems.STICKER.get())
			.addStoryBoard("sticker", RedstoneScenes::sticker, AllCreatePonderTags.CONTRAPTION_ASSEMBLY);

		HELPER.forComponents(AllItems.MECHANICAL_ARM.get())
			.addStoryBoard("mechanical_arm/setup", ArmScenes::setup, AllCreatePonderTags.ARM_TARGETS)
			.addStoryBoard("mechanical_arm/filter", ArmScenes::filtering)
			.addStoryBoard("mechanical_arm/modes", ArmScenes::modes)
			.addStoryBoard("mechanical_arm/redstone", ArmScenes::redstone);

		HELPER.forComponents(AllItems.MECHANICAL_PISTON.get(), AllItems.STICKY_MECHANICAL_PISTON.get()).addStoryBoard(
			"mechanical_piston/anchor",
			PistonScenes::movement,
			AllCreatePonderTags.KINETIC_APPLIANCES,
			AllCreatePonderTags.MOVEMENT_ANCHOR
		);
		HELPER.forComponents(
			AllItems.MECHANICAL_PISTON.get(),
			AllItems.STICKY_MECHANICAL_PISTON.get(),
			AllItems.PISTON_EXTENSION_POLE.get()
		).addStoryBoard("mechanical_piston/piston_pole", PistonScenes::poles);
		HELPER.forComponents(AllItems.MECHANICAL_PISTON.get(), AllItems.STICKY_MECHANICAL_PISTON.get())
			.addStoryBoard("mechanical_piston/modes", PistonScenes::movementModes);

		HELPER.forComponents(AllItems.ROPE_PULLEY.get()).addStoryBoard(
				"rope_pulley/anchor",
				PulleyScenes::movement,
				AllCreatePonderTags.KINETIC_APPLIANCES,
				AllCreatePonderTags.MOVEMENT_ANCHOR
			).addStoryBoard("rope_pulley/modes", PulleyScenes::movementModes)
			.addStoryBoard("rope_pulley/multi_rope", PulleyScenes::multiRope)
			.addStoryBoard("rope_pulley/attachment", PulleyScenes::attachment);
		HELPER.forComponents(AllItems.ELEVATOR_PULLEY.get())
			.addStoryBoard("elevator_pulley/elevator", ElevatorScenes::elevator)
			.addStoryBoard("elevator_pulley/multi_rope", ElevatorScenes::multiRope);

		HELPER.forComponents(AllItems.WINDMILL_BEARING.get()).addStoryBoard(
			"windmill_bearing/source",
			BearingScenes::windmillsAsSource,
			AllCreatePonderTags.KINETIC_SOURCES
		).addStoryBoard(
			"windmill_bearing/structure",
			BearingScenes::windmillsAnyStructure,
			AllCreatePonderTags.MOVEMENT_ANCHOR
		);
		HELPER.forComponents(AllItems.SAIL.get()).addStoryBoard("sail", BearingScenes::sail);
		HELPER.forComponents(AllItems.SAIL_FRAME.get()).addStoryBoard("sail", BearingScenes::sailFrame);

		HELPER.forComponents(AllItems.MECHANICAL_BEARING.get()).addStoryBoard(
			"mechanical_bearing/anchor",
			BearingScenes::mechanicalBearing,
			AllCreatePonderTags.KINETIC_APPLIANCES,
			AllCreatePonderTags.MOVEMENT_ANCHOR
		).addStoryBoard("mechanical_bearing/modes", BearingScenes::bearingModes).addStoryBoard(
			"mechanical_bearing/stabilized",
			BearingScenes::stabilizedBearings,
			AllCreatePonderTags.CONTRAPTION_ACTOR
		);

		HELPER.addStoryBoard(
			AllItems.CLOCKWORK_BEARING.get(),
			"clockwork_bearing",
			BearingScenes::clockwork,
			AllCreatePonderTags.KINETIC_APPLIANCES,
			AllCreatePonderTags.MOVEMENT_ANCHOR
		);

		HELPER.addStoryBoard(
			AllItems.GANTRY_SHAFT.get(),
			"gantry/intro",
			GantryScenes::introForShaft,
			AllCreatePonderTags.KINETIC_APPLIANCES,
			AllCreatePonderTags.MOVEMENT_ANCHOR
		);
		HELPER.addStoryBoard(
			AllItems.GANTRY_CARRIAGE.get(),
			"gantry/intro",
			GantryScenes::introForPinion,
			AllCreatePonderTags.KINETIC_APPLIANCES,
			AllCreatePonderTags.MOVEMENT_ANCHOR
		);
		HELPER.forComponents(AllItems.GANTRY_SHAFT.get(), AllItems.GANTRY_CARRIAGE.get())
			.addStoryBoard("gantry/redstone", GantryScenes::redstone)
			.addStoryBoard("gantry/direction", GantryScenes::direction)
			.addStoryBoard("gantry/subgantry", GantryScenes::subgantry);

		HELPER.forComponents(AllItems.CART_ASSEMBLER.get())
			.addStoryBoard("cart_assembler/anchor", CartAssemblerScenes::anchor, AllCreatePonderTags.MOVEMENT_ANCHOR)
			.addStoryBoard("cart_assembler/modes", CartAssemblerScenes::modes)
			.addStoryBoard("cart_assembler/dual", CartAssemblerScenes::dual)
			.addStoryBoard("cart_assembler/rails", CartAssemblerScenes::rails);

		HELPER.forComponents(AllItems.PORTABLE_STORAGE_INTERFACE.get()).addStoryBoard(
			"portable_interface/transfer",
			MovementActorScenes::psiTransfer,
			AllCreatePonderTags.CONTRAPTION_ACTOR
		).addStoryBoard("portable_interface/redstone", MovementActorScenes::psiRedstone);
		HELPER.forComponents(AllItems.REDSTONE_CONTACT.get()).addStoryBoard("redstone_contact", RedstoneScenes::contact);
		HELPER.forComponents(AllItems.MECHANICAL_SAW.get()).addStoryBoard(
			"mechanical_saw/processing",
			MechanicalSawScenes::processing,
			AllCreatePonderTags.KINETIC_APPLIANCES
		).addStoryBoard("mechanical_saw/breaker", MechanicalSawScenes::treeCutting).addStoryBoard(
			"mechanical_saw/contraption",
			MechanicalSawScenes::contraption,
			AllCreatePonderTags.CONTRAPTION_ACTOR
		);
		HELPER.forComponents(AllItems.MECHANICAL_DRILL.get()).addStoryBoard(
			"mechanical_drill/breaker",
			MechanicalDrillScenes::breaker,
			AllCreatePonderTags.KINETIC_APPLIANCES
		).addStoryBoard(
			"mechanical_drill/contraption",
			MechanicalDrillScenes::contraption,
			AllCreatePonderTags.CONTRAPTION_ACTOR
		);
		HELPER.forComponents(AllItems.DEPLOYER.get())
			.addStoryBoard("deployer/filter", DeployerScenes::filter, AllCreatePonderTags.KINETIC_APPLIANCES)
			.addStoryBoard("deployer/modes", DeployerScenes::modes)
			.addStoryBoard("deployer/processing", DeployerScenes::processing)
			.addStoryBoard("deployer/redstone", DeployerScenes::redstone)
			.addStoryBoard("deployer/contraption", DeployerScenes::contraption, AllCreatePonderTags.CONTRAPTION_ACTOR);
		HELPER.forComponents(AllItems.MECHANICAL_HARVESTER.get()).addStoryBoard("harvester", MovementActorScenes::harvester);
		HELPER.forComponents(AllItems.MECHANICAL_PLOUGH.get()).addStoryBoard("plough", MovementActorScenes::plough);
		HELPER.forComponents(AllItems.CONTRAPTION_CONTROLS.get())
			.addStoryBoard("contraption_controls", MovementActorScenes::contraptionControls);
		HELPER.forComponents(AllItems.MECHANICAL_ROLLER.get())
			.addStoryBoard("mechanical_roller/clear_and_pave", RollerScenes::clearAndPave)
			.addStoryBoard("mechanical_roller/fill", RollerScenes::fill);

		HELPER.forComponents(AllItems.FLUID_PIPE.get())
			.addStoryBoard("fluid_pipe/flow", PipeScenes::flow, AllCreatePonderTags.FLUIDS)
			.addStoryBoard("fluid_pipe/interaction", PipeScenes::interaction)
			.addStoryBoard("fluid_pipe/encasing", PipeScenes::encasing);
		HELPER.forComponents(AllItems.COPPER_CASING.get()).addStoryBoard("fluid_pipe/encasing", PipeScenes::encasing);
		HELPER.forComponents(AllItems.MECHANICAL_PUMP.get()).addStoryBoard(
			"mechanical_pump/flow",
			PumpScenes::flow,
			AllCreatePonderTags.FLUIDS,
			AllCreatePonderTags.KINETIC_APPLIANCES
		).addStoryBoard("mechanical_pump/speed", PumpScenes::speed);
		HELPER.forComponents(AllItems.FLUID_VALVE.get()).addStoryBoard(
			"fluid_valve",
			PipeScenes::valve,
			AllCreatePonderTags.FLUIDS,
			AllCreatePonderTags.KINETIC_APPLIANCES
		);
		HELPER.forComponents(AllItems.SMART_FLUID_PIPE.get())
			.addStoryBoard("smart_pipe", PipeScenes::smart, AllCreatePonderTags.FLUIDS);
		HELPER.forComponents(AllItems.FLUID_TANK.get())
			.addStoryBoard("fluid_tank/storage", FluidTankScenes::storage, AllCreatePonderTags.FLUIDS)
			.addStoryBoard("fluid_tank/sizes", FluidTankScenes::sizes);
		HELPER.forComponents(AllItems.CREATIVE_FLUID_TANK.get()).addStoryBoard(
			"fluid_tank/storage_creative",
			FluidTankScenes::creative,
			AllCreatePonderTags.FLUIDS,
			AllCreatePonderTags.CREATIVE
		).addStoryBoard("fluid_tank/sizes_creative", FluidTankScenes::sizes);
		HELPER.forComponents(AllItems.HOSE_PULLEY.get()).addStoryBoard(
				"hose_pulley/intro",
				HosePulleyScenes::intro,
				AllCreatePonderTags.FLUIDS,
				AllCreatePonderTags.KINETIC_APPLIANCES
			).addStoryBoard("hose_pulley/level", HosePulleyScenes::level)
			.addStoryBoard("hose_pulley/infinite", HosePulleyScenes::infinite);
		HELPER.forComponents(AllItems.SPOUT.get()).addStoryBoard("spout", SpoutScenes::filling, AllCreatePonderTags.FLUIDS);
		HELPER.forComponents(AllItems.ITEM_DRAIN.get())
			.addStoryBoard("item_drain", DrainScenes::emptying, AllCreatePonderTags.FLUIDS);
		HELPER.forComponents(AllItems.PORTABLE_FLUID_INTERFACE.get()).addStoryBoard(
			"portable_interface/transfer_fluid",
			FluidMovementActorScenes::transfer,
			AllCreatePonderTags.FLUIDS,
			AllCreatePonderTags.CONTRAPTION_ACTOR
		).addStoryBoard("portable_interface/redstone_fluid", MovementActorScenes::psiRedstone);

		HELPER.forComponents(AllItems.PULSE_EXTENDER.get()).addStoryBoard("pulse_extender", RedstoneScenes::pulseExtender);
		HELPER.forComponents(AllItems.PULSE_REPEATER.get()).addStoryBoard("pulse_repeater", RedstoneScenes::pulseRepeater);
		HELPER.forComponents(AllItems.POWERED_LATCH.get()).addStoryBoard("powered_latch", RedstoneScenes::poweredLatch);
		HELPER.forComponents(AllItems.POWERED_TOGGLE_LATCH.get())
			.addStoryBoard("powered_toggle_latch", RedstoneScenes::poweredToggleLatch);
		HELPER.forComponents(AllItems.ANALOG_LEVER.get()).addStoryBoard("analog_lever", RedstoneScenes::analogLever);
		HELPER.forComponents(AllItems.NIXIE_TUBE.get()).addStoryBoard("nixie_tube", RedstoneScenes::nixieTube);
		HELPER.forComponents(AllItems.REDSTONE_LINK.get()).addStoryBoard("redstone_link", RedstoneScenes::redstoneLink);
		HELPER.forComponents(AllItems.ROSE_QUARTZ_LAMP.get())
			.addStoryBoard("rose_quartz_lamp", RedstoneScenes2::roseQuartzLamp);
		HELPER.forComponents(AllItems.PULSE_TIMER.get()).addStoryBoard("pulse_timer", RedstoneScenes2::pulseTimer);

		HELPER.forComponents(AllItems.SMART_OBSERVER.get()).addStoryBoard("smart_observer", DetectorScenes::smartObserver);
		HELPER.forComponents(AllItems.THRESHOLD_SWITCH.get())
			.addStoryBoard("threshold_switch", DetectorScenes::thresholdSwitch);

		HELPER.forComponents(AllItems.CHAIN_CONVEYOR.get())
			.addStoryBoard("high_logistics/chain_conveyor", FrogAndConveyorScenes::conveyor);
		HELPER.forComponents(AllItems.PACKAGE_FROGPORT.get())
			.addStoryBoard("high_logistics/package_frogport", FrogAndConveyorScenes::frogPort);
		HELPER.forComponents(AllItems.POSTBOX).addStoryBoard("high_logistics/package_postbox", PostboxScenes::postbox);
		HELPER.forComponents(AllItems.PACKAGER.get()).addStoryBoard("high_logistics/packager", PackagerScenes::packager)
			.addStoryBoard("high_logistics/packager_address", PackagerScenes::packagerAddress);
		HELPER.forComponents(AllItems.STOCK_LINK.get())
			.addStoryBoard("high_logistics/stock_link", StockLinkScenes::stockLink);
		HELPER.forComponents(AllItems.STOCK_TICKER.get())
			.addStoryBoard("high_logistics/stock_ticker", StockTickerScenes::stockTicker)
			.addStoryBoard("high_logistics/stock_ticker_address", StockTickerScenes::stockTickerAddress);
		HELPER.forComponents(AllItems.REDSTONE_REQUESTER.get())
			.addStoryBoard("high_logistics/redstone_requester", RequesterAndShopScenes::requester);
		HELPER.forComponents(AllItems.REPACKAGER.get())
			.addStoryBoard("high_logistics/repackager", RepackagerScenes::repackager);
		HELPER.forComponents(
			AllItems.TABLE_CLOTH,
			AllItems.ANDESITE_TABLE_CLOTH.get(),
			AllItems.BRASS_TABLE_CLOTH.get(),
			AllItems.COPPER_TABLE_CLOTH.get()
		).addStoryBoard("high_logistics/table_cloth", TableClothScenes::tableCloth);
		HELPER.forComponents(AllItems.FACTORY_GAUGE.get())
			.addStoryBoard("high_logistics/factory_gauge_restocker", FactoryGaugeScenes::restocker)
			.addStoryBoard("high_logistics/factory_gauge_recipe", FactoryGaugeScenes::recipe)
			.addStoryBoard("high_logistics/factory_gauge_crafting", FactoryGaugeScenes::crafting)
			.addStoryBoard("high_logistics/factory_gauge_links", FactoryGaugeScenes::links);

		HELPER.forComponents(Arrays.stream(TrackMaterial.allBlocks()).map(Block::asItem).toArray(Item[]::new))
			.addStoryBoard("train_track/placement", TrackScenes::placement)
			.addStoryBoard("train_track/portal", TrackScenes::portal)
			.addStoryBoard("train_track/chunks", TrackScenes::chunks);

		HELPER.forComponents(AllItems.TRACK_STATION.get())
			.addStoryBoard("train_station/assembly", TrainStationScenes::assembly)
			.addStoryBoard("train_station/schedule", TrainStationScenes::autoSchedule);

		HELPER.forComponents(AllItems.TRACK_SIGNAL.get())
			.addStoryBoard("train_signal/placement", TrainSignalScenes::placement)
			.addStoryBoard("train_signal/signaling", TrainSignalScenes::signaling)
			.addStoryBoard("train_signal/redstone", TrainSignalScenes::redstone);

		HELPER.forComponents(AllItems.SCHEDULE.get()).addStoryBoard("train_schedule", TrainScenes::schedule);

		HELPER.forComponents(AllItems.TRAIN_CONTROLS.get()).addStoryBoard("train_controls", TrainScenes::controls);

		HELPER.forComponents(AllItems.TRACK_OBSERVER.get()).addStoryBoard("train_observer", TrackObserverScenes::observe);

		HELPER.forComponents(AllItems.DISPLAY_LINK.get()).addStoryBoard("display_link", DisplayScenes::link)
			.addStoryBoard("display_link_redstone", DisplayScenes::redstone);
		HELPER.forComponents(AllItems.DISPLAY_BOARD.get()).addStoryBoard("display_board", DisplayScenes::board);

		HELPER.forComponents(AllItems.STEAM_WHISTLE.get()).addStoryBoard("steam_whistle", SteamScenes::whistle);
		HELPER.forComponents(AllItems.STEAM_ENGINE.get()).addStoryBoard("steam_engine", SteamScenes::engine);

	}
}