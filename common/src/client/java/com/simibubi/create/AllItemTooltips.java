package com.simibubi.create;

import java.util.function.Supplier;

import com.simibubi.create.AllItems;
import com.simibubi.create.foundation.item.ItemDescription;
import com.simibubi.create.foundation.item.KineticStats;
import com.simibubi.create.foundation.item.TooltipModifier;

import net.createmod.catnip.lang.FontHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.ColorCollection;

public class AllItemTooltips {
	public static void register(Item item) {
		TooltipModifier.REGISTRY.register(
			item,
			new ItemDescription.Modifier(item, FontHelper.Palette.STANDARD_CREATE).andThen(TooltipModifier.mapNull(
				KineticStats.create(item)))
		);
	}

	public static void register(Item item, Item otherItem) {
		register(item);
		ItemDescription.referKey(item, () -> otherItem);
	}

	public static void register(Item item, String id) {
		register(item);
		ItemDescription.useKey(item, id);
	}

	public static void register(ColorCollection<? extends Item> collection, String id) {
		Supplier<String> supplier = () -> id;
		collection.forEach(item -> {
			register(item);
			ItemDescription.useKey(item, supplier);
		});
	}

	public static void register() {
		register(AllItems.ATTRIBUTE_FILTER.get());
		register(AllItems.BLAZE_CAKE.get());
		register(AllItems.BUILDERS_TEA.get());
		register(AllItems.CARDBOARD_SWORD.get());
		register(AllItems.CHAIN_CONVEYOR.get());
		register(AllItems.CLIPBOARD.get());
		register(AllItems.CLOCKWORK_BEARING.get());
		register(AllItems.CONTROLLER_RAIL.get());
		register(AllItems.COPPER_BACKTANK.get());
		register(AllItems.COPPER_DIVING_BOOTS.get());
		register(AllItems.COPPER_DIVING_HELMET.get());
		register(AllItems.COPPER_VALVE_HANDLE.get());
		register(AllItems.CRAFTING_BLUEPRINT.get());
		register(AllItems.CREATIVE_BLAZE_CAKE.get());
		register(AllItems.CREATIVE_CRATE.get());
		register(AllItems.CREATIVE_MOTOR.get());
		register(AllItems.CRUSHING_WHEEL.get());
		register(AllItems.CUCKOO_CLOCK.get());
		register(AllItems.DEPLOYER.get());
		register(AllItems.DESK_BELL.get());
		register(AllItems.ELEVATOR_PULLEY.get());
		register(AllItems.EMPTY_SCHEMATIC.get());
		register(AllItems.ENCASED_FAN.get());
		register(AllItems.EXP_NUGGET.get());
		register(AllItems.EXTENDO_GRIP.get());
		register(AllItems.FILTER.get());
		register(AllItems.FLYWHEEL.get());
		register(AllItems.GOGGLES.get());
		register(AllItems.HAND_CRANK.get());
		register(AllItems.HAUNTED_BELL.get());
		register(AllItems.HOSE_PULLEY.get());
		register(AllItems.ITEM_HATCH.get());
		register(AllItems.LARGE_WATER_WHEEL.get());
		register(AllItems.LINKED_CONTROLLER.get());
		register(AllItems.MECHANICAL_ARM.get());
		register(AllItems.MECHANICAL_BEARING.get());
		register(AllItems.MECHANICAL_CRAFTER.get());
		register(AllItems.MECHANICAL_DRILL.get());
		register(AllItems.MECHANICAL_MIXER.get());
		register(AllItems.MECHANICAL_PISTON.get());
		register(AllItems.MECHANICAL_PRESS.get());
		register(AllItems.MECHANICAL_PUMP.get());
		register(AllItems.MECHANICAL_SAW.get());
		register(AllItems.METAL_BRACKET.get());
		register(AllItems.MILLSTONE.get());
		register(AllItems.MINECART_COUPLING.get());
		register(AllItems.MYSTERIOUS_CUCKOO_CLOCK.get());
		register(AllItems.NETHERITE_BACKTANK.get());
		register(AllItems.NETHERITE_DIVING_BOOTS.get());
		register(AllItems.NETHERITE_DIVING_HELMET.get());
		register(AllItems.NOZZLE.get());
		register(AllItems.PACKAGE_FILTER.get());
		register(AllItems.PECULIAR_BELL.get());
		register(AllItems.PLACARD.get());
		register(AllItems.POTATO_CANNON.get());
		register(AllItems.ROPE_PULLEY.get());
		register(AllItems.SAND_PAPER.get());
		register(AllItems.SCHEMATIC.get());
		register(AllItems.SCHEMATICANNON.get());
		register(AllItems.SCHEMATIC_AND_QUILL.get());
		register(AllItems.SCHEMATIC_TABLE.get());
		register(AllItems.STEAM_ENGINE.get());
		register(AllItems.STICKY_MECHANICAL_PISTON.get());
		register(AllItems.TREE_FERTILIZER.get());
		register(AllItems.TURNTABLE.get());
		register(AllItems.WAND_OF_SYMMETRY.get());
		register(AllItems.WATER_WHEEL.get());
		register(AllItems.WEIGHTED_EJECTOR.get());
		register(AllItems.WINDMILL_BEARING.get());
		register(AllItems.WOODEN_BRACKET.get());
		register(AllItems.WORLDSHAPER.get());
		register(AllItems.WRENCH.get());
		register(AllItems.COPYCAT_STEP.get());
		register(AllItems.COPYCAT_PANEL.get());
		register(AllItems.RED_SAND_PAPER.get(), AllItems.SAND_PAPER.get());
		register(AllItems.CARDBOARD_HELMET.get(), "item.create.cardboard_armor");
		register(AllItems.CARDBOARD_CHESTPLATE.get(), "item.create.cardboard_armor");
		register(AllItems.CARDBOARD_LEGGINGS.get(), "item.create.cardboard_armor");
		register(AllItems.CARDBOARD_BOOTS.get(), "item.create.cardboard_armor");
		register(AllItems.TOOLBOX, "block.create.toolbox");
	}
}
