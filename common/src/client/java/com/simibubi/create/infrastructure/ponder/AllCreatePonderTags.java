package com.simibubi.create.infrastructure.ponder;

import com.simibubi.create.AllItems;
import com.simibubi.create.CreateClient;

import net.createmod.catnip.registry.RegisteredObjectsHelper;
import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;

public class AllCreatePonderTags {

	public static final Identifier KINETIC_RELAYS = loc("kinetic_relays");
	public static final Identifier KINETIC_SOURCES = loc("kinetic_sources");
	public static final Identifier KINETIC_APPLIANCES = loc("kinetic_appliances");
	public static final Identifier FLUIDS = loc("fluids");
	public static final Identifier LOGISTICS = loc("logistics");
	public static final Identifier HIGH_LOGISTICS = loc("high_logistics");
	public static final Identifier REDSTONE = loc("redstone");
	public static final Identifier DECORATION = loc("decoration");
	public static final Identifier CREATIVE = loc("creative");
	public static final Identifier MOVEMENT_ANCHOR = loc("movement_anchor");
	public static final Identifier CONTRAPTION_ACTOR = loc("contraption_actor");
	public static final Identifier CONTRAPTION_ASSEMBLY = loc("contraption_assembly");
	public static final Identifier SAILS = loc("windmill_sails");
	public static final Identifier ARM_TARGETS = loc("arm_targets");
	public static final Identifier TRAIN_RELATED = loc("train_related");
	public static final Identifier DISPLAY_SOURCES = loc("display_sources");
	public static final Identifier DISPLAY_TARGETS = loc("display_targets");
	public static final Identifier THRESHOLD_SWITCH_TARGETS = loc("threshold_switch_targets");

	private static Identifier loc(String id) {
		return CreateClient.asResource(id);
	}

	public static void register(PonderTagRegistrationHelper<Identifier> helper) {

		PonderTagRegistrationHelper<Item> HELPER = helper.withKeyFunction(BuiltInRegistries.ITEM::getKey);

		PonderTagRegistrationHelper<ItemLike> itemHelper = helper.withKeyFunction(RegisteredObjectsHelper::getKeyOrThrow);

		helper.registerTag(KINETIC_RELAYS).addToIndex().item(AllItems.COGWHEEL.get(), true, false).title("Kinetic Blocks")
			.description("Components which help relaying Rotational Force elsewhere").register();

		helper.registerTag(KINETIC_SOURCES).addToIndex().item(AllItems.WATER_WHEEL.get(), true, false)
			.title("Kinetic Sources").description("Components which generate Rotational Force").register();

		helper.registerTag(KINETIC_APPLIANCES).addToIndex().item(AllItems.MECHANICAL_PRESS.get(), true, false)
			.title("Kinetic Appliances").description("Components which make use of Rotational Force").register();

		helper.registerTag(FLUIDS).addToIndex().item(AllItems.FLUID_PIPE.get(), true, false).title("Fluid Manipulators")
			.description("Components which help relaying and making use of Fluids").register();

		helper.registerTag(LOGISTICS).addToIndex().item(Blocks.CHEST, true, false).title("Item Transportation")
			.description("Components which help moving items around").register();

		helper.registerTag(HIGH_LOGISTICS).addToIndex().item(AllItems.STOCK_TICKER.get(), true, false).title("High Logistics")
			.description(
				"Components which help manage distributed item storage and automated requests around your factory")
			.register();

		helper.registerTag(REDSTONE).addToIndex().item(Items.REDSTONE, true, false).title("Logic Components")
			.description("Components which help with redstone engineering").register();

		helper.registerTag(DECORATION).addToIndex().item(Items.ROSE_BUSH, true, false).title("Aesthetics")
			.description("Components used mostly for decorative purposes").register();

		helper.registerTag(CREATIVE).addToIndex().item(AllItems.CREATIVE_CRATE.get(), true, false).title("Creative Mode")
			.description("Components not usually available for Survival Mode").register();

		helper.registerTag(MOVEMENT_ANCHOR).addToIndex().item(AllItems.MECHANICAL_PISTON.get(), true, false)
			.title("Movement Anchors").description(
				"Components which allow the creation of moving contraptions, animating an attached structure in a variety of ways")
			.register();

		helper.registerTag(CONTRAPTION_ACTOR).addToIndex().item(AllItems.MECHANICAL_HARVESTER.get(), true, false)
			.title("Contraption Actors")
			.description("Components which expose special behaviour when attached to a moving contraption").register();

		helper.registerTag(CONTRAPTION_ASSEMBLY).addToIndex().item(AllItems.SUPER_GLUE.get(), true, false)
			.title("Block Attachment Utility")
			.description("Tools and Components used to assemble structures moved as an animated Contraption")
			.register();

		helper.registerTag(SAILS).item(AllItems.WINDMILL_BEARING.get()).title("Sails for Windmill Bearings").description(
				"Blocks that count towards the strength of a Windmill Contraption when assembled. Each of these have equal efficiency in doing so.")
			.register();

		helper.registerTag(ARM_TARGETS).item(AllItems.MECHANICAL_ARM.get()).title("Targets for Mechanical Arms")
			.description("Components which can be selected as inputs or outputs to the Mechanical Arm").register();

		helper.registerTag(TRAIN_RELATED).addToIndex().item(AllItems.TRACK.get(), true, false).title("Railway Equipment")
			.description("Components used in the construction or management of Train Contraptions").register();

		helper.registerTag(DISPLAY_SOURCES).item(AllItems.DISPLAY_LINK.get()).title("Sources for Display Links")
			.description("Components or Blocks which offer some data that can be read with a Display Link").register();

		helper.registerTag(DISPLAY_TARGETS).item(AllItems.DISPLAY_LINK.get()).title("Targets for Display Links")
			.description("Components or Blocks which can process and display the data received from a Display Link")
			.register();

		helper.registerTag(THRESHOLD_SWITCH_TARGETS).item(AllItems.THRESHOLD_SWITCH.get())
			.title("Targets for Threshold Switches")
			.description("Threshold Switches can read from these blocks, as well as most item and fluid containers.")
			.register();

		HELPER.addToTag(KINETIC_RELAYS).add(AllItems.SHAFT.get()).add(AllItems.COGWHEEL.get()).add(AllItems.LARGE_COGWHEEL.get())
			.add(AllItems.BELT_CONNECTOR.get()).add(AllItems.GEARBOX.get()).add(AllItems.VERTICAL_GEARBOX.get()).add(AllItems.CLUTCH.get())
			.add(AllItems.GEARSHIFT.get()).add(AllItems.ENCASED_CHAIN_DRIVE.get()).add(AllItems.ADJUSTABLE_CHAIN_GEARSHIFT.get())
			.add(AllItems.CHAIN_CONVEYOR.get()).add(AllItems.SEQUENCED_GEARSHIFT.get()).add(AllItems.ROTATION_SPEED_CONTROLLER.get());

		HELPER.addToTag(KINETIC_SOURCES).add(AllItems.HAND_CRANK.get()).add(AllItems.COPPER_VALVE_HANDLE.get())
			.add(AllItems.WATER_WHEEL.get()).add(AllItems.LARGE_WATER_WHEEL.get()).add(AllItems.WINDMILL_BEARING.get())
			.add(AllItems.STEAM_ENGINE.get()).add(AllItems.CREATIVE_MOTOR.get());

		HELPER.addToTag(TRAIN_RELATED).add(AllItems.TRACK.get()).add(AllItems.TRACK_STATION.get()).add(AllItems.TRACK_SIGNAL.get())
			.add(AllItems.TRACK_OBSERVER.get()).add(AllItems.TRAIN_CONTROLS.get()).add(AllItems.SCHEDULE.get()).add(AllItems.TRAIN_DOOR.get())
			.add(AllItems.TRAIN_TRAPDOOR.get()).add(AllItems.RAILWAY_CASING.get());

		HELPER.addToTag(KINETIC_APPLIANCES).add(AllItems.MILLSTONE.get()).add(AllItems.TURNTABLE.get()).add(AllItems.ENCASED_FAN.get())
			.add(AllItems.CUCKOO_CLOCK.get()).add(AllItems.MECHANICAL_PRESS.get()).add(AllItems.MECHANICAL_MIXER.get())
			.add(AllItems.MECHANICAL_CRAFTER.get()).add(AllItems.MECHANICAL_DRILL.get()).add(AllItems.MECHANICAL_SAW.get())
			.add(AllItems.DEPLOYER.get()).add(AllItems.MECHANICAL_PUMP.get()).add(AllItems.MECHANICAL_ARM.get())
			.add(AllItems.MECHANICAL_PISTON.get()).add(AllItems.ROPE_PULLEY.get()).add(AllItems.ELEVATOR_PULLEY.get())
			.add(AllItems.MECHANICAL_BEARING.get()).add(AllItems.GANTRY_SHAFT.get()).add(AllItems.GANTRY_CARRIAGE.get())
			.add(AllItems.CLOCKWORK_BEARING.get()).add(AllItems.DISPLAY_BOARD.get()).add(AllItems.CRUSHING_WHEEL.get());

		HELPER.addToTag(FLUIDS).add(AllItems.FLUID_PIPE.get()).add(AllItems.MECHANICAL_PUMP.get()).add(AllItems.FLUID_VALVE.get())
			.add(AllItems.SMART_FLUID_PIPE.get()).add(AllItems.HOSE_PULLEY.get()).add(AllItems.ITEM_DRAIN.get()).add(AllItems.SPOUT.get())
			.add(AllItems.PORTABLE_FLUID_INTERFACE.get()).add(AllItems.FLUID_TANK.get()).add(AllItems.CREATIVE_FLUID_TANK.get());

		HELPER.addToTag(ARM_TARGETS).add(AllItems.MECHANICAL_ARM.get()).add(AllItems.BELT_CONNECTOR.get()).add(AllItems.CHUTE.get())
			.add(AllItems.DEPOT.get()).add(AllItems.WEIGHTED_EJECTOR.get()).add(AllItems.BASIN.get()).add(AllItems.ANDESITE_FUNNEL.get())
			.add(AllItems.BRASS_FUNNEL.get()).add(AllItems.MECHANICAL_CRAFTER.get()).add(AllItems.MILLSTONE.get()).add(AllItems.DEPLOYER.get())
			.add(AllItems.MECHANICAL_SAW.get()).add(AllItems.BLAZE_BURNER.get()).add(AllItems.CRUSHING_WHEEL.get())
			.add(AllItems.TRACK_STATION.get());

		itemHelper.addToTag(ARM_TARGETS).add(Blocks.COMPOSTER).add(Blocks.JUKEBOX).add(Blocks.CAMPFIRE)
			.add(Blocks.SOUL_CAMPFIRE).add(Blocks.RESPAWN_ANCHOR);

		HELPER.addToTag(LOGISTICS).add(AllItems.BELT_CONNECTOR.get()).add(AllItems.FILTER.get()).add(AllItems.ATTRIBUTE_FILTER.get())
			.add(AllItems.CHUTE.get()).add(AllItems.SMART_CHUTE.get()).add(AllItems.ITEM_VAULT.get()).add(AllItems.DEPOT.get())
			.add(AllItems.WEIGHTED_EJECTOR.get()).add(AllItems.MECHANICAL_ARM.get()).add(AllItems.ANDESITE_FUNNEL.get())
			.add(AllItems.BRASS_FUNNEL.get()).add(AllItems.ANDESITE_TUNNEL.get()).add(AllItems.BRASS_TUNNEL.get())
			.add(AllItems.SMART_OBSERVER.get()).add(AllItems.THRESHOLD_SWITCH.get()).add(AllItems.CREATIVE_CRATE.get())
			.add(AllItems.PORTABLE_STORAGE_INTERFACE.get());

		HELPER.addToTag(DECORATION).add(AllItems.NIXIE_TUBE.get()).add(AllItems.DISPLAY_BOARD.get()).add(AllItems.CUCKOO_CLOCK.get())
			.add(AllItems.WOODEN_BRACKET.get()).add(AllItems.METAL_BRACKET.get()).add(AllItems.METAL_GIRDER.get())
			.add(AllItems.ANDESITE_CASING.get()).add(AllItems.BRASS_CASING.get()).add(AllItems.COPPER_CASING.get())
			.add(AllItems.RAILWAY_CASING.get());

		HELPER.addToTag(CREATIVE).add(AllItems.CREATIVE_CRATE.get()).add(AllItems.CREATIVE_FLUID_TANK.get())
			.add(AllItems.CREATIVE_MOTOR.get());

		HELPER.addToTag(SAILS).add(AllItems.SAIL.get()).add(AllItems.SAIL_FRAME.get());

		itemHelper.addToTag(SAILS).add(Blocks.WOOL.pick(DyeColor.WHITE));

		HELPER.addToTag(REDSTONE).add(AllItems.SMART_OBSERVER.get()).add(AllItems.THRESHOLD_SWITCH.get()).add(AllItems.NIXIE_TUBE.get())
			.add(AllItems.REDSTONE_CONTACT.get()).add(AllItems.ANALOG_LEVER.get()).add(AllItems.REDSTONE_LINK.get())
			.add(AllItems.PULSE_EXTENDER.get()).add(AllItems.PULSE_REPEATER.get()).add(AllItems.PULSE_TIMER.get())
			.add(AllItems.POWERED_LATCH.get()).add(AllItems.POWERED_TOGGLE_LATCH.get()).add(AllItems.ROSE_QUARTZ_LAMP.get());

		HELPER.addToTag(MOVEMENT_ANCHOR).add(AllItems.MECHANICAL_PISTON.get()).add(AllItems.WINDMILL_BEARING.get())
			.add(AllItems.MECHANICAL_BEARING.get()).add(AllItems.CLOCKWORK_BEARING.get()).add(AllItems.ROPE_PULLEY.get())
			.add(AllItems.ELEVATOR_PULLEY.get()).add(AllItems.GANTRY_CARRIAGE.get()).add(AllItems.CART_ASSEMBLER.get())
			.add(AllItems.TRACK_STATION.get());

		HELPER.addToTag(CONTRAPTION_ASSEMBLY).add(AllItems.LINEAR_CHASSIS.get()).add(AllItems.SECONDARY_LINEAR_CHASSIS.get())
			.add(AllItems.RADIAL_CHASSIS.get()).add(AllItems.SUPER_GLUE.get()).add(AllItems.STICKER.get());

		itemHelper.addToTag(CONTRAPTION_ASSEMBLY).add(Blocks.SLIME_BLOCK).add(Blocks.HONEY_BLOCK);

		HELPER.addToTag(HIGH_LOGISTICS).add(AllItems.PACKAGER.get()).add(AllItems.STOCK_LINK.get()).add(AllItems.STOCK_TICKER.get())
			.add(AllItems.PACKAGE_FROGPORT.get()).add(AllItems.POSTBOX.white()).add(AllItems.REDSTONE_REQUESTER.get())
			.add(AllItems.TABLE_CLOTH.red()).add(AllItems.FACTORY_GAUGE.get()).add(AllItems.REPACKAGER.get())
			.add(AllItems.PACKAGE_FILTER.get());

		HELPER.addToTag(CONTRAPTION_ACTOR).add(AllItems.MECHANICAL_HARVESTER.get()).add(AllItems.MECHANICAL_PLOUGH.get())
			.add(AllItems.MECHANICAL_DRILL.get()).add(AllItems.MECHANICAL_SAW.get()).add(AllItems.DEPLOYER.get())
			.add(AllItems.PORTABLE_STORAGE_INTERFACE.get()).add(AllItems.PORTABLE_FLUID_INTERFACE.get())
			.add(AllItems.MECHANICAL_BEARING.get()).add(AllItems.ANDESITE_FUNNEL.get()).add(AllItems.BRASS_FUNNEL.get())
			.add(AllItems.SEAT.white()).add(AllItems.TRAIN_CONTROLS.get()).add(AllItems.CONTRAPTION_CONTROLS.get())
			.add(AllItems.REDSTONE_CONTACT.get());

		itemHelper.addToTag(CONTRAPTION_ACTOR).add(Blocks.BELL).add(Blocks.DISPENSER).add(Blocks.DROPPER);

		HELPER.addToTag(DISPLAY_SOURCES).add(AllItems.SEAT.white()).add(AllItems.NIXIE_TUBE.get())
			.add(AllItems.THRESHOLD_SWITCH.get()).add(AllItems.SMART_OBSERVER.get()).add(AllItems.ANDESITE_TUNNEL.get())
			.add(AllItems.TRACK_OBSERVER.get()).add(AllItems.TRACK_STATION.get()).add(AllItems.DISPLAY_LINK.get())
			.add(AllItems.BRASS_TUNNEL.get()).add(AllItems.CUCKOO_CLOCK.get()).add(AllItems.STRESSOMETER.get()).add(AllItems.SPEEDOMETER.get())
			.add(AllItems.FLUID_TANK.get()).add(AllItems.FACTORY_GAUGE.get()).add(AllItems.BELT_CONNECTOR.get());

		itemHelper.addToTag(DISPLAY_SOURCES).add(Blocks.ENCHANTING_TABLE).add(Blocks.RESPAWN_ANCHOR)
			.add(Blocks.COMMAND_BLOCK).add(Blocks.TARGET);

		HELPER.addToTag(THRESHOLD_SWITCH_TARGETS).add(AllItems.ROPE_PULLEY.get()).add(AllItems.ITEM_VAULT.get())
			.add(AllItems.FLUID_TANK.get());

		itemHelper.addToTag(THRESHOLD_SWITCH_TARGETS).add(Blocks.CHEST).add(Blocks.BARREL);

		HELPER.addToTag(DISPLAY_TARGETS).add(AllItems.NIXIE_TUBE.get()).add(AllItems.DISPLAY_BOARD.get())
			.add(AllItems.DISPLAY_LINK.get());

		itemHelper.addToTag(DISPLAY_TARGETS).add(Blocks.OAK_SIGN).add(Blocks.LECTERN);
	}

}