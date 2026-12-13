package com.simibubi.create;

import static net.minecraft.world.item.Items.registerBlock;
import static net.minecraft.world.item.Items.registerItem;

import java.util.List;
import java.util.function.BiFunction;

import org.apache.commons.lang3.function.TriFunction;

import com.simibubi.create.content.contraptions.actors.roller.RollerBlockItem;
import com.simibubi.create.content.contraptions.bearing.BlankSailBlockItem;
import com.simibubi.create.content.contraptions.glue.SuperGlueItem;
import com.simibubi.create.content.contraptions.minecart.MinecartCouplingItem;
import com.simibubi.create.content.contraptions.mounted.CartAssemblerBlockItem;
import com.simibubi.create.content.contraptions.mounted.MinecartContraptionItem;
import com.simibubi.create.content.decoration.MetalScaffoldingBlockItem;
import com.simibubi.create.content.decoration.bracket.BracketBlockItem;
import com.simibubi.create.content.equipment.BuildersTeaItem;
import com.simibubi.create.content.equipment.TreeFertilizerItem;
import com.simibubi.create.content.equipment.armor.AllArmorMaterials;
import com.simibubi.create.content.equipment.armor.BacktankItem;
import com.simibubi.create.content.equipment.armor.CardboardArmorItem;
import com.simibubi.create.content.equipment.armor.DivingBootsItem;
import com.simibubi.create.content.equipment.armor.DivingHelmetItem;
import com.simibubi.create.content.equipment.blueprint.BlueprintItem;
import com.simibubi.create.content.equipment.clipboard.ClipboardBlockItem;
import com.simibubi.create.content.equipment.extendoGrip.ExtendoGripItem;
import com.simibubi.create.content.equipment.goggles.GogglesItem;
import com.simibubi.create.content.equipment.potatoCannon.PotatoCannonItem;
import com.simibubi.create.content.equipment.sandPaper.SandPaperItem;
import com.simibubi.create.content.equipment.symmetryWand.SymmetryWandItem;
import com.simibubi.create.content.equipment.tool.AllToolMaterials;
import com.simibubi.create.content.equipment.tool.CardboardSwordItem;
import com.simibubi.create.content.equipment.wrench.WrenchItem;
import com.simibubi.create.content.equipment.zapper.terrainzapper.WorldshaperItem;
import com.simibubi.create.content.fluids.tank.FluidTankItem;
import com.simibubi.create.content.kinetics.belt.item.BeltConnectorItem;
import com.simibubi.create.content.kinetics.gearbox.VerticalGearboxItem;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmItem;
import com.simibubi.create.content.kinetics.simpleRelays.CogwheelBlockItem;
import com.simibubi.create.content.kinetics.waterwheel.LargeWaterWheelBlockItem;
import com.simibubi.create.content.legacy.ChromaticCompoundItem;
import com.simibubi.create.content.legacy.RefinedRadianceItem;
import com.simibubi.create.content.legacy.ShadowSteelItem;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.chute.ChuteItem;
import com.simibubi.create.content.logistics.depot.EjectorItem;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockItem;
import com.simibubi.create.content.logistics.filter.AttributeFilterItem;
import com.simibubi.create.content.logistics.filter.FilterItem;
import com.simibubi.create.content.logistics.filter.ListFilterItem;
import com.simibubi.create.content.logistics.filter.PackageFilterItem;
import com.simibubi.create.content.logistics.funnel.FunnelItem;
import com.simibubi.create.content.logistics.packagePort.PackagePortItem;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBlockItem;
import com.simibubi.create.content.logistics.redstoneRequester.RedstoneRequesterBlockItem;
import com.simibubi.create.content.logistics.tableCloth.ShoppingListItem;
import com.simibubi.create.content.logistics.tableCloth.TableClothBlockItem;
import com.simibubi.create.content.logistics.tunnel.BeltTunnelItem;
import com.simibubi.create.content.logistics.vault.ItemVaultItem;
import com.simibubi.create.content.materials.ExperienceNuggetItem;
import com.simibubi.create.content.processing.AssemblyOperatorBlockItem;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockItem;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyItem;
import com.simibubi.create.content.redstone.contact.RedstoneContactItem;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlockItem;
import com.simibubi.create.content.redstone.link.controller.LinkedControllerItem;
import com.simibubi.create.content.schematics.SchematicAndQuillItem;
import com.simibubi.create.content.schematics.SchematicItem;
import com.simibubi.create.content.trains.schedule.ScheduleItem;
import com.simibubi.create.content.trains.track.TrackBlockItem;
import com.simibubi.create.content.trains.track.TrackTargetingBlockItem;
import com.simibubi.create.foundation.item.TagDependentIngredientItem;
import com.simibubi.create.foundation.item.UncontainableBlockItem;
import com.simibubi.create.foundation.registry.entry.ItemEntry;

import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Unit;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.food.FoodProperties.Builder;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.BlockTransformers;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.component.Tool.Rule;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ColorCollection;
import net.minecraft.world.level.block.WeatheringCopperCollection;

@SuppressWarnings({"unchecked", "rawtypes", "unused"})
public class AllItems {
	public static final ItemEntry<CogwheelBlockItem> COGWHEEL = new ItemEntry<>((CogwheelBlockItem) registerBlock(
		AllBlockItemIds.COGWHEEL,
		AllBlocks.COGWHEEL.get(),
		CogwheelBlockItem::new
	));
	public static final ItemEntry<BlockItem> ANDESITE_ENCASED_COGWHEEL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.ANDESITE_ENCASED_COGWHEEL,
		AllBlocks.ANDESITE_ENCASED_COGWHEEL.get()
	));
	public static final ItemEntry<BlockItem> BRASS_ENCASED_COGWHEEL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.BRASS_ENCASED_COGWHEEL,
		AllBlocks.BRASS_ENCASED_COGWHEEL.get()
	));
	public static final ItemEntry<CogwheelBlockItem> LARGE_COGWHEEL = new ItemEntry<>((CogwheelBlockItem) registerBlock(
		AllBlockItemIds.LARGE_COGWHEEL,
		AllBlocks.LARGE_COGWHEEL.get(),
		CogwheelBlockItem::new
	));
	public static final ItemEntry<BlockItem> ANDESITE_ENCASED_LARGE_COGWHEEL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.ANDESITE_ENCASED_LARGE_COGWHEEL,
		AllBlocks.ANDESITE_ENCASED_LARGE_COGWHEEL.get()
	));
	public static final ItemEntry<BlockItem> BRASS_ENCASED_LARGE_COGWHEEL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.BRASS_ENCASED_LARGE_COGWHEEL,
		AllBlocks.BRASS_ENCASED_LARGE_COGWHEEL.get()
	));
	public static final ItemEntry<BlockItem> SHAFT = new ItemEntry<>((BlockItem) registerBlock(AllBlockItemIds.SHAFT, AllBlocks.SHAFT.get()));
	public static final ItemEntry<BlockItem> GANTRY_SHAFT = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.GANTRY_SHAFT,
		AllBlocks.GANTRY_SHAFT.get()
	));
	public static final ItemEntry<BlockItem> SEQUENCED_GEARSHIFT = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SEQUENCED_GEARSHIFT,
		AllBlocks.SEQUENCED_GEARSHIFT.get()
	));
	public static final ItemEntry<BlockItem> STEAM_ENGINE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.STEAM_ENGINE,
		AllBlocks.STEAM_ENGINE.get()
	));
	public static final ItemEntry<BlockItem> GANTRY_CARRIAGE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.GANTRY_CARRIAGE,
		AllBlocks.GANTRY_CARRIAGE.get()
	));
	public static final ItemEntry<LargeWaterWheelBlockItem> LARGE_WATER_WHEEL = new ItemEntry<>((LargeWaterWheelBlockItem) registerBlock(AllBlockItemIds.LARGE_WATER_WHEEL,
		AllBlocks.LARGE_WATER_WHEEL.get(),
		LargeWaterWheelBlockItem::new
	));
	public static final ItemEntry<BlockItem> CREATIVE_MOTOR = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CREATIVE_MOTOR,
		AllBlocks.CREATIVE_MOTOR.get(),
		BlockItem::new,
		new Properties().rarity(Rarity.EPIC)
	));
	public static final ItemEntry<BlockItem> ROTATION_SPEED_CONTROLLER = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.ROTATION_SPEED_CONTROLLER,
		AllBlocks.ROTATION_SPEED_CONTROLLER.get()
	));
	public static final ItemEntry<BlockItem> GEARBOX = new ItemEntry<>((BlockItem) registerBlock(AllBlockItemIds.GEARBOX, AllBlocks.GEARBOX.get()));
	public static final ItemEntry<BlockItem> WATER_WHEEL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.WATER_WHEEL,
		AllBlocks.WATER_WHEEL.get()
	));
	public static final ItemEntry<BlockItem> ANDESITE_CASING = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.ANDESITE_CASING,
		AllBlocks.ANDESITE_CASING.get()
	));
	public static final ItemEntry<BlockItem> BRASS_CASING = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.BRASS_CASING,
		AllBlocks.BRASS_CASING.get()
	));
	public static final ItemEntry<BlockItem> COPPER_CASING = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.COPPER_CASING,
		AllBlocks.COPPER_CASING.get()
	));
	public static final ItemEntry<BlockItem> SHADOW_STEEL_CASING = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SHADOW_STEEL_CASING,
		AllBlocks.SHADOW_STEEL_CASING.get()
	));
	public static final ItemEntry<BlockItem> REFINED_RADIANCE_CASING = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.REFINED_RADIANCE_CASING,
		AllBlocks.REFINED_RADIANCE_CASING.get()
	));
	public static final ItemEntry<BlockItem> RAILWAY_CASING = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.RAILWAY_CASING,
		AllBlocks.RAILWAY_CASING.get()
	));
	public static final ItemEntry<ArmItem> MECHANICAL_ARM = new ItemEntry<>((ArmItem) registerBlock(
		AllBlockItemIds.MECHANICAL_ARM,
		AllBlocks.MECHANICAL_ARM.get(),
		ArmItem::new
	));
	public static final ItemEntry<BlockItem> DEPOT = new ItemEntry<>((BlockItem) registerBlock(AllBlockItemIds.DEPOT, AllBlocks.DEPOT.get()));
	public static final ItemEntry<BlockItem> CLUTCH = new ItemEntry<>((BlockItem) registerBlock(AllBlockItemIds.CLUTCH, AllBlocks.CLUTCH.get()));
	public static final ItemEntry<BlockItem> GEARSHIFT = new ItemEntry<>((BlockItem) registerBlock(AllBlockItemIds.GEARSHIFT, AllBlocks.GEARSHIFT.get()));
	public static final ItemEntry<BlockItem> ENCASED_CHAIN_DRIVE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.ENCASED_CHAIN_DRIVE,
		AllBlocks.ENCASED_CHAIN_DRIVE.get()
	));
	public static final ItemEntry<BlockItem> ADJUSTABLE_CHAIN_GEARSHIFT = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.ADJUSTABLE_CHAIN_GEARSHIFT,
		AllBlocks.ADJUSTABLE_CHAIN_GEARSHIFT.get()
	));
	public static final ItemEntry<BlockItem> CHAIN_CONVEYOR = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CHAIN_CONVEYOR,
		AllBlocks.CHAIN_CONVEYOR.get()
	));
	public static final ItemEntry<BlockItem> HAND_CRANK = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.HAND_CRANK,
		AllBlocks.HAND_CRANK.get()
	));
	public static final ItemEntry<BlockItem> COPPER_VALVE_HANDLE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.COPPER_VALVE_HANDLE,
		AllBlocks.COPPER_VALVE_HANDLE.get()
	));
	public static final ColorCollection<BlockItem> VALVE_HANDLE = (ColorCollection) ColorCollection.registerBlockItems(AllBlockItemIds.VALVE_HANDLE,
		(ColorCollection) AllBlocks.VALVE_HANDLE,
		AllItems::registerBlockIgnoreColor
	);
	public static final ItemEntry<BlockItem> RADIAL_CHASSIS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.RADIAL_CHASSIS,
		AllBlocks.RADIAL_CHASSIS.get()
	));
	public static final ItemEntry<BlockItem> LINEAR_CHASSIS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.LINEAR_CHASSIS,
		AllBlocks.LINEAR_CHASSIS.get()
	));
	public static final ItemEntry<BlockItem> SECONDARY_LINEAR_CHASSIS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SECONDARY_LINEAR_CHASSIS,
		AllBlocks.SECONDARY_LINEAR_CHASSIS.get()
	));
	public static final ItemEntry<BlockItem> WINDMILL_BEARING = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.WINDMILL_BEARING,
		AllBlocks.WINDMILL_BEARING.get()
	));
	public static final ItemEntry<BlockItem> MECHANICAL_BEARING = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.MECHANICAL_BEARING,
		AllBlocks.MECHANICAL_BEARING.get()
	));
	public static final ItemEntry<BlockItem> MECHANICAL_PISTON = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.MECHANICAL_PISTON,
		AllBlocks.MECHANICAL_PISTON.get()
	));
	public static final ItemEntry<BlockItem> STICKY_MECHANICAL_PISTON = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.STICKY_MECHANICAL_PISTON,
		AllBlocks.STICKY_MECHANICAL_PISTON.get()
	));
	public static final ItemEntry<BlockItem> PISTON_EXTENSION_POLE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.PISTON_EXTENSION_POLE,
		AllBlocks.PISTON_EXTENSION_POLE.get()
	));
	public static final ItemEntry<BlockItem> SAIL_FRAME = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SAIL_FRAME,
		AllBlocks.SAIL_FRAME.get()
	));
	public static final ItemEntry<BlankSailBlockItem> SAIL = new ItemEntry<>((BlankSailBlockItem) registerBlock(
		AllBlockItemIds.SAIL.white(),
		AllBlocks.SAIL.white(),
		BlankSailBlockItem::new
	));
	public static final ItemEntry<BlockItem> FLUID_PIPE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.FLUID_PIPE,
		AllBlocks.FLUID_PIPE.get()
	));
	public static final ItemEntry<BlockItem> MECHANICAL_PUMP = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.MECHANICAL_PUMP,
		AllBlocks.MECHANICAL_PUMP.get()
	));
	public static final ItemEntry<BlazeBurnerBlockItem> BLAZE_BURNER = new ItemEntry<>((BlazeBurnerBlockItem) registerBlock(
		AllBlockItemIds.BLAZE_BURNER,
		AllBlocks.BLAZE_BURNER.get(),
		BlazeBurnerBlockItem::withBlaze
	));
	public static final ItemEntry<FluidTankItem> FLUID_TANK = new ItemEntry<>((FluidTankItem) registerBlock(
		AllBlockItemIds.FLUID_TANK,
		AllBlocks.FLUID_TANK.get(),
		FluidTankItem::new
	));
	public static final ItemEntry<FluidTankItem> CREATIVE_FLUID_TANK = new ItemEntry<>((FluidTankItem) registerBlock(
		AllBlockItemIds.CREATIVE_FLUID_TANK,
		AllBlocks.CREATIVE_FLUID_TANK.get(),
		FluidTankItem::new,
		new Properties().rarity(Rarity.EPIC)
	));
	public static final ItemEntry<AssemblyOperatorBlockItem> MECHANICAL_PRESS = new ItemEntry<>((AssemblyOperatorBlockItem) registerBlock(AllBlockItemIds.MECHANICAL_PRESS,
		AllBlocks.MECHANICAL_PRESS.get(),
		AssemblyOperatorBlockItem::new
	));
	public static final ItemEntry<EjectorItem> WEIGHTED_EJECTOR = new ItemEntry<>((EjectorItem) registerBlock(
		AllBlockItemIds.WEIGHTED_EJECTOR,
		AllBlocks.WEIGHTED_EJECTOR.get(),
		EjectorItem::new
	));
	public static final ItemEntry<BlockItem> ROPE_PULLEY = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.ROPE_PULLEY,
		AllBlocks.ROPE_PULLEY.get()
	));
	public static final ItemEntry<BlockItem> MILLSTONE = new ItemEntry<>((BlockItem) registerBlock(AllBlockItemIds.MILLSTONE, AllBlocks.MILLSTONE.get()));
	public static final ItemEntry<BlockItem> ENCASED_FAN = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.ENCASED_FAN,
		AllBlocks.ENCASED_FAN.get()
	));
	public static final ItemEntry<BlockItem> PECULIAR_BELL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.PECULIAR_BELL,
		AllBlocks.PECULIAR_BELL.get()
	));
	public static final ItemEntry<BlockItem> HAUNTED_BELL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.HAUNTED_BELL,
		AllBlocks.HAUNTED_BELL.get()
	));
	public static final ItemEntry<BlockItem> INDUSTRIAL_IRON_BLOCK = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.INDUSTRIAL_IRON_BLOCK,
		AllBlocks.INDUSTRIAL_IRON_BLOCK.get()
	));
	public static final ItemEntry<BlockItem> WEATHERED_IRON_BLOCK = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.WEATHERED_IRON_BLOCK,
		AllBlocks.WEATHERED_IRON_BLOCK.get()
	));
	public static final ItemEntry<BlockItem> INDUSTRIAL_IRON_WINDOW = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.INDUSTRIAL_IRON_WINDOW,
		AllBlocks.INDUSTRIAL_IRON_WINDOW.get()
	));
	public static final ItemEntry<BlockItem> INDUSTRIAL_IRON_WINDOW_PANE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.INDUSTRIAL_IRON_WINDOW_PANE,
		AllBlocks.INDUSTRIAL_IRON_WINDOW_PANE.get()
	));
	public static final ItemEntry<BlockItem> WEATHERED_IRON_WINDOW = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.WEATHERED_IRON_WINDOW,
		AllBlocks.WEATHERED_IRON_WINDOW.get()
	));
	public static final ItemEntry<BlockItem> WEATHERED_IRON_WINDOW_PANE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.WEATHERED_IRON_WINDOW_PANE,
		AllBlocks.WEATHERED_IRON_WINDOW_PANE.get()
	));
	public static final ItemEntry<BlockItem> MECHANICAL_SAW = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.MECHANICAL_SAW,
		AllBlocks.MECHANICAL_SAW.get()
	));
	public static final ItemEntry<BlockItem> BASIN = new ItemEntry<>((BlockItem) registerBlock(AllBlockItemIds.BASIN, AllBlocks.BASIN.get()));
	public static final ItemEntry<FunnelItem> ANDESITE_FUNNEL = new ItemEntry<>((FunnelItem) registerBlock(
		AllBlockItemIds.ANDESITE_FUNNEL,
		AllBlocks.ANDESITE_FUNNEL.get(),
		FunnelItem::new
	));
	public static final ItemEntry<FunnelItem> BRASS_FUNNEL = new ItemEntry<>((FunnelItem) registerBlock(
		AllBlockItemIds.BRASS_FUNNEL,
		AllBlocks.BRASS_FUNNEL.get(),
		FunnelItem::new
	));
	public static final ItemEntry<BeltTunnelItem> ANDESITE_TUNNEL = new ItemEntry<>((BeltTunnelItem) registerBlock(
		AllBlockItemIds.ANDESITE_TUNNEL,
		AllBlocks.ANDESITE_TUNNEL.get(),
		BeltTunnelItem::new
	));
	public static final ItemEntry<BeltTunnelItem> BRASS_TUNNEL = new ItemEntry<>((BeltTunnelItem) registerBlock(
		AllBlockItemIds.BRASS_TUNNEL,
		AllBlocks.BRASS_TUNNEL.get(),
		BeltTunnelItem::new
	));
	public static final ItemEntry<ChuteItem> CHUTE = new ItemEntry<>((ChuteItem) registerBlock(
		AllBlockItemIds.CHUTE,
		AllBlocks.CHUTE.get(),
		ChuteItem::new
	));
	public static final ItemEntry<BlockItem> SMART_CHUTE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMART_CHUTE,
		AllBlocks.SMART_CHUTE.get()
	));
	public static final ItemEntry<CartAssemblerBlockItem> CART_ASSEMBLER = new ItemEntry<>((CartAssemblerBlockItem) registerBlock(
		AllBlockItemIds.CART_ASSEMBLER,
		AllBlocks.CART_ASSEMBLER.get(),
		CartAssemblerBlockItem::new
	));
	public static final ItemEntry<BlockItem> CONTROLLER_RAIL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CONTROLLER_RAIL,
		AllBlocks.CONTROLLER_RAIL.get()
	));
	public static final ItemEntry<BlockItem> MECHANICAL_PLOUGH = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.MECHANICAL_PLOUGH,
		AllBlocks.MECHANICAL_PLOUGH.get()
	));
	public static final ItemEntry<BlockItem> MECHANICAL_HARVESTER = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.MECHANICAL_HARVESTER,
		AllBlocks.MECHANICAL_HARVESTER.get()
	));
	public static final ItemEntry<BlockItem> PORTABLE_FLUID_INTERFACE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.PORTABLE_FLUID_INTERFACE,
		AllBlocks.PORTABLE_FLUID_INTERFACE.get()
	));
	public static final ItemEntry<BlockItem> PORTABLE_STORAGE_INTERFACE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.PORTABLE_STORAGE_INTERFACE,
		AllBlocks.PORTABLE_STORAGE_INTERFACE.get()
	));
	public static final ItemEntry<BlockItem> SPEEDOMETER = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SPEEDOMETER,
		AllBlocks.SPEEDOMETER.get()
	));
	public static final ItemEntry<BlockItem> STRESSOMETER = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.STRESSOMETER,
		AllBlocks.STRESSOMETER.get()
	));
	public static final ItemEntry<BlockItem> CUCKOO_CLOCK = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUCKOO_CLOCK,
		AllBlocks.CUCKOO_CLOCK.get()
	));
	public static final ItemEntry<BlockItem> MYSTERIOUS_CUCKOO_CLOCK = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.MYSTERIOUS_CUCKOO_CLOCK,
		AllBlocks.MYSTERIOUS_CUCKOO_CLOCK.get()
	));
	public static final ItemEntry<BlockItem> MECHANICAL_MIXER = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.MECHANICAL_MIXER,
		AllBlocks.MECHANICAL_MIXER.get(),
		AssemblyOperatorBlockItem::new
	));
	public static final ItemEntry<BlockItem> HOSE_PULLEY = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.HOSE_PULLEY,
		AllBlocks.HOSE_PULLEY.get()
	));
	public static final ItemEntry<AssemblyOperatorBlockItem> SPOUT = new ItemEntry<>((AssemblyOperatorBlockItem) registerBlock(
		AllBlockItemIds.SPOUT,
		AllBlocks.SPOUT.get(),
		AssemblyOperatorBlockItem::new
	));
	public static final ItemEntry<BlockItem> ITEM_DRAIN = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.ITEM_DRAIN,
		AllBlocks.ITEM_DRAIN.get()
	));
	public static final ItemEntry<BlockItem> STEAM_WHISTLE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.STEAM_WHISTLE,
		AllBlocks.STEAM_WHISTLE.get()
	));
	public static final ItemEntry<AssemblyOperatorBlockItem> DEPLOYER = new ItemEntry<>((AssemblyOperatorBlockItem) registerBlock(
		AllBlockItemIds.DEPLOYER,
		AllBlocks.DEPLOYER.get(),
		AssemblyOperatorBlockItem::new
	));
	public static final ItemEntry<BlockItem> TURNTABLE = new ItemEntry<>((BlockItem) registerBlock(AllBlockItemIds.TURNTABLE, AllBlocks.TURNTABLE.get()));
	public static final ItemEntry<BlockItem> MECHANICAL_DRILL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.MECHANICAL_DRILL,
		AllBlocks.MECHANICAL_DRILL.get()
	));
	public static final ItemEntry<BlockItem> CLOCKWORK_BEARING = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CLOCKWORK_BEARING,
		AllBlocks.CLOCKWORK_BEARING.get()
	));
	public static final ItemEntry<BlockItem> CRUSHING_WHEEL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CRUSHING_WHEEL,
		AllBlocks.CRUSHING_WHEEL.get()
	));
	public static final ItemEntry<BlockItem> RAW_ZINC_BLOCK = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.RAW_ZINC_BLOCK,
		AllBlocks.RAW_ZINC_BLOCK.get()
	));
	public static final ItemEntry<BlockItem> ZINC_BLOCK = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.ZINC_BLOCK,
		AllBlocks.ZINC_BLOCK.get()
	));
	public static final ItemEntry<BlockItem> ZINC_ORE = new ItemEntry<>((BlockItem) registerBlock(AllBlockItemIds.ZINC_ORE, AllBlocks.ZINC_ORE.get()));
	public static final ItemEntry<BlockItem> DEEPSLATE_ZINC_ORE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.DEEPSLATE_ZINC_ORE,
		AllBlocks.DEEPSLATE_ZINC_ORE.get()
	));
	public static final ItemEntry<BlockItem> BRASS_BLOCK = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.BRASS_BLOCK,
		AllBlocks.BRASS_BLOCK.get()
	));
	public static final ItemEntry<BlockItem> DISPLAY_BOARD = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.DISPLAY_BOARD,
		AllBlocks.DISPLAY_BOARD.get()
	));
	public static final ItemEntry<ClipboardBlockItem> CLIPBOARD = new ItemEntry<>((ClipboardBlockItem) registerBlock(
		AllBlockItemIds.CLIPBOARD,
		AllBlocks.CLIPBOARD.get(),
		ClipboardBlockItem::new
	));
	public static final ItemEntry<DisplayLinkBlockItem> DISPLAY_LINK = new ItemEntry<>((DisplayLinkBlockItem) registerBlock(
		AllBlockItemIds.DISPLAY_LINK,
		AllBlocks.DISPLAY_LINK.get(),
		DisplayLinkBlockItem::new
	));
	public static final ItemEntry<BlockItem> NIXIE_TUBE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.NIXIE_TUBE.orange(),
		AllBlocks.NIXIE_TUBE.orange()
	));
	public static final ItemEntry<BracketBlockItem> WOODEN_BRACKET = new ItemEntry<>((BracketBlockItem) registerBlock(
		AllBlockItemIds.WOODEN_BRACKET,
		AllBlocks.WOODEN_BRACKET.get(),
		BracketBlockItem::new
	));
	public static final ItemEntry<BracketBlockItem> METAL_BRACKET = new ItemEntry<>((BracketBlockItem) registerBlock(
		AllBlockItemIds.METAL_BRACKET,
		AllBlocks.METAL_BRACKET.get(),
		BracketBlockItem::new
	));
	public static final ItemEntry<BlockItem> METAL_GIRDER = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.METAL_GIRDER,
		AllBlocks.METAL_GIRDER.get()
	));
	public static final ItemEntry<BlockItem> FLUID_VALVE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.FLUID_VALVE,
		AllBlocks.FLUID_VALVE.get()
	));
	public static final ItemEntry<BlockItem> SMART_FLUID_PIPE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMART_FLUID_PIPE,
		AllBlocks.SMART_FLUID_PIPE.get()
	));
	public static final ItemEntry<BlockItem> ANALOG_LEVER = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.ANALOG_LEVER,
		AllBlocks.ANALOG_LEVER.get()
	));
	public static final ItemEntry<RedstoneContactItem> REDSTONE_CONTACT = new ItemEntry<>((RedstoneContactItem) registerBlock(
		AllBlockItemIds.REDSTONE_CONTACT,
		AllBlocks.REDSTONE_CONTACT.get(),
		RedstoneContactItem::new
	));
	public static final ItemEntry<BlockItem> REDSTONE_LINK = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.REDSTONE_LINK,
		AllBlocks.REDSTONE_LINK.get()
	));
	public static final ItemEntry<BlockItem> PULSE_REPEATER = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.PULSE_REPEATER,
		AllBlocks.PULSE_REPEATER.get()
	));
	public static final ItemEntry<BlockItem> PULSE_EXTENDER = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.PULSE_EXTENDER,
		AllBlocks.PULSE_EXTENDER.get()
	));
	public static final ItemEntry<BlockItem> PULSE_TIMER = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.PULSE_TIMER,
		AllBlocks.PULSE_TIMER.get()
	));
	public static final ItemEntry<BlockItem> POWERED_LATCH = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POWERED_LATCH,
		AllBlocks.POWERED_LATCH.get()
	));
	public static final ItemEntry<BlockItem> POWERED_TOGGLE_LATCH = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POWERED_TOGGLE_LATCH,
		AllBlocks.POWERED_TOGGLE_LATCH.get()
	));
	public static final ItemEntry<BlockItem> ROSE_QUARTZ_LAMP = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.ROSE_QUARTZ_LAMP,
		AllBlocks.ROSE_QUARTZ_LAMP.get()
	));
	public static final ItemEntry<BlockItem> SMART_OBSERVER = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMART_OBSERVER,
		AllBlocks.SMART_OBSERVER.get()
	));
	public static final ItemEntry<BlockItem> THRESHOLD_SWITCH = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.THRESHOLD_SWITCH,
		AllBlocks.THRESHOLD_SWITCH.get()
	));
	public static final ItemEntry<BlockItem> STICKER = new ItemEntry<>((BlockItem) registerBlock(AllBlockItemIds.STICKER, AllBlocks.STICKER.get()));
	public static final ItemEntry<BlockItem> CONTRAPTION_CONTROLS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CONTRAPTION_CONTROLS,
		AllBlocks.CONTRAPTION_CONTROLS.get()
	));
	public static final ItemEntry<BlockItem> ELEVATOR_PULLEY = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.ELEVATOR_PULLEY,
		AllBlocks.ELEVATOR_PULLEY.get()
	));
	public static final ItemEntry<BlockItem> ELEVATOR_CONTACT = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.ELEVATOR_CONTACT,
		AllBlocks.ELEVATOR_CONTACT.get()
	));
	public static final ItemEntry<BlockItem> ANDESITE_DOOR = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.ANDESITE_DOOR,
		AllBlocks.ANDESITE_DOOR.get()
	));
	public static final ItemEntry<BlockItem> BRASS_DOOR = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.BRASS_DOOR,
		AllBlocks.BRASS_DOOR.get()
	));
	public static final ItemEntry<BlockItem> COPPER_DOOR = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.COPPER_DOOR,
		AllBlocks.COPPER_DOOR.get()
	));
	public static final ItemEntry<BlockItem> TRAIN_DOOR = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.TRAIN_DOOR,
		AllBlocks.TRAIN_DOOR.get()
	));
	public static final ItemEntry<BlockItem> FRAMED_GLASS_DOOR = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.FRAMED_GLASS_DOOR,
		AllBlocks.FRAMED_GLASS_DOOR.get()
	));
	public static final ItemEntry<BlockItem> NOZZLE = new ItemEntry<>((BlockItem) registerBlock(AllBlockItemIds.NOZZLE, AllBlocks.NOZZLE.get()));
	public static final ItemEntry<BlockItem> DESK_BELL = new ItemEntry<>((BlockItem) registerBlock(AllBlockItemIds.DESK_BELL, AllBlocks.DESK_BELL.get()));
	public static final ItemEntry<BlockItem> MECHANICAL_CRAFTER = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.MECHANICAL_CRAFTER,
		AllBlocks.MECHANICAL_CRAFTER.get()
	));
	public static final ItemEntry<BlockItem> CREATIVE_CRATE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CREATIVE_CRATE,
		AllBlocks.CREATIVE_CRATE.get(),
		BlockItem::new,
		new Properties().rarity(Rarity.EPIC)
	));
	public static final ItemEntry<ItemVaultItem> ITEM_VAULT = new ItemEntry<>((ItemVaultItem) registerBlock(
		AllBlockItemIds.ITEM_VAULT,
		AllBlocks.ITEM_VAULT.get(),
		ItemVaultItem::new
	));
	public static final ItemEntry<TrackBlockItem> TRACK = new ItemEntry<>((TrackBlockItem) registerBlock(
		AllBlockItemIds.TRACK,
		AllBlocks.TRACK.get(),
		TrackBlockItem::new
	));
	public static final ItemEntry<BlockItem> TRAIN_CONTROLS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.TRAIN_CONTROLS,
		AllBlocks.TRAIN_CONTROLS.get()
	));
	public static final ItemEntry<TrackTargetingBlockItem> TRACK_STATION = new ItemEntry<>((TrackTargetingBlockItem) registerBlock(
		AllBlockItemIds.TRACK_STATION,
		AllBlocks.TRACK_STATION.get(),
		TrackTargetingBlockItem::station
	));
	public static final ItemEntry<TrackTargetingBlockItem> TRACK_SIGNAL = new ItemEntry<>((TrackTargetingBlockItem) registerBlock(
		AllBlockItemIds.TRACK_SIGNAL,
		AllBlocks.TRACK_SIGNAL.get(),
		TrackTargetingBlockItem::signal
	));
	public static final ItemEntry<TrackTargetingBlockItem> TRACK_OBSERVER = new ItemEntry<>((TrackTargetingBlockItem) registerBlock(
		AllBlockItemIds.TRACK_OBSERVER,
		AllBlocks.TRACK_OBSERVER.get(),
		TrackTargetingBlockItem::observer
	));
	public static final ColorCollection<BlockItem> SEAT = (ColorCollection) ColorCollection.registerBlockItems(AllBlockItemIds.SEAT,
		(ColorCollection) AllBlocks.SEAT,
		AllItems::registerBlockIgnoreColor
	);
	public static final ItemEntry<RollerBlockItem> MECHANICAL_ROLLER = new ItemEntry<>((RollerBlockItem) registerBlock(
		AllBlockItemIds.MECHANICAL_ROLLER,
		AllBlocks.MECHANICAL_ROLLER.get(),
		RollerBlockItem::new
	));
	public static final ItemEntry<BlockItem> PACKAGER = new ItemEntry<>((BlockItem) registerBlock(AllBlockItemIds.PACKAGER, AllBlocks.PACKAGER.get()));
	public static final ItemEntry<BlockItem> CARDBOARD_BLOCK = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CARDBOARD_BLOCK,
		AllBlocks.CARDBOARD_BLOCK.get(),
		new Properties().cookingFuel(AllFuelTimes.CARDBOARD_BLOCK)
	));
	public static final ItemEntry<LogisticallyLinkedBlockItem> STOCK_LINK = new ItemEntry<>((LogisticallyLinkedBlockItem) registerBlock(AllBlockItemIds.STOCK_LINK,
		AllBlocks.STOCK_LINK.get(),
		LogisticallyLinkedBlockItem::new
	));
	public static final ItemEntry<RedstoneRequesterBlockItem> REDSTONE_REQUESTER = new ItemEntry<>((RedstoneRequesterBlockItem) registerBlock(AllBlockItemIds.REDSTONE_REQUESTER,
		AllBlocks.REDSTONE_REQUESTER.get(),
		RedstoneRequesterBlockItem::new
	));
	public static final ItemEntry<BlockItem> REPACKAGER = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.REPACKAGER,
		AllBlocks.REPACKAGER.get()
	));
	public static final ItemEntry<LogisticallyLinkedBlockItem> STOCK_TICKER = new ItemEntry<>((LogisticallyLinkedBlockItem) registerBlock(AllBlockItemIds.STOCK_TICKER,
		AllBlocks.STOCK_TICKER.get(),
		LogisticallyLinkedBlockItem::new
	));
	public static final ColorCollection<TableClothBlockItem> TABLE_CLOTH = (ColorCollection) ColorCollection.registerBlockItems(
		AllBlockItemIds.TABLE_CLOTH,
		(ColorCollection) AllBlocks.TABLE_CLOTH,
		registerBlockIgnoreColor(TableClothBlockItem::new)
	);
	public static final ItemEntry<TableClothBlockItem> ANDESITE_TABLE_CLOTH = new ItemEntry<>((TableClothBlockItem) registerBlock(
		AllBlockItemIds.ANDESITE_TABLE_CLOTH,
		AllBlocks.ANDESITE_TABLE_CLOTH.get(),
		TableClothBlockItem::new
	));
	public static final ItemEntry<TableClothBlockItem> BRASS_TABLE_CLOTH = new ItemEntry<>((TableClothBlockItem) registerBlock(
		AllBlockItemIds.BRASS_TABLE_CLOTH,
		AllBlocks.BRASS_TABLE_CLOTH.get(),
		TableClothBlockItem::new
	));
	public static final ItemEntry<TableClothBlockItem> COPPER_TABLE_CLOTH = new ItemEntry<>((TableClothBlockItem) registerBlock(
		AllBlockItemIds.COPPER_TABLE_CLOTH,
		AllBlocks.COPPER_TABLE_CLOTH.get(),
		TableClothBlockItem::new
	));
	public static final ColorCollection<PackagePortItem> POSTBOX = (ColorCollection) ColorCollection.registerBlockItems(AllBlockItemIds.POSTBOX,
		(ColorCollection) AllBlocks.POSTBOX,
		registerBlockIgnoreColor(PackagePortItem::new)
	);
	public static final ItemEntry<PackagePortItem> PACKAGE_FROGPORT = new ItemEntry<>((PackagePortItem) registerBlock(
		AllBlockItemIds.PACKAGE_FROGPORT,
		AllBlocks.PACKAGE_FROGPORT.get(),
		PackagePortItem::new
	));
	public static final ItemEntry<FactoryPanelBlockItem> FACTORY_GAUGE = new ItemEntry<>((FactoryPanelBlockItem) registerBlock(
		AllBlockItemIds.FACTORY_GAUGE,
		AllBlocks.FACTORY_GAUGE.get(),
		FactoryPanelBlockItem::new
	));
	public static final ItemEntry<BlockItem> FLYWHEEL = new ItemEntry<>((BlockItem) registerBlock(AllBlockItemIds.FLYWHEEL, AllBlocks.FLYWHEEL.get()));
	public static final ItemEntry<BlockItem> ITEM_HATCH = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.ITEM_HATCH,
		AllBlocks.ITEM_HATCH.get()
	));
	public static final ItemEntry<BlockItem> PLACARD = new ItemEntry<>((BlockItem) registerBlock(AllBlockItemIds.PLACARD, AllBlocks.PLACARD.get()));
	public static final ColorCollection<UncontainableBlockItem> TOOLBOX = (ColorCollection) ColorCollection.registerBlockItems(
		AllBlockItemIds.TOOLBOX,
		(ColorCollection) AllBlocks.TOOLBOX,
		registerBlockIgnoreColor(UncontainableBlockItem::new)
	);
	public static final ItemEntry<BlockItem> SCHEMATIC_TABLE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SCHEMATIC_TABLE,
		AllBlocks.SCHEMATIC_TABLE.get()
	));
	public static final ItemEntry<BlockItem> SCHEMATICANNON = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SCHEMATICANNON,
		AllBlocks.SCHEMATICANNON.get()
	));
	public static final ItemEntry<BlockItem> ANDESITE_ENCASED_SHAFT = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.ANDESITE_ENCASED_SHAFT,
		AllBlocks.ANDESITE_ENCASED_SHAFT.get()
	));
	public static final ItemEntry<BlockItem> BRASS_ENCASED_SHAFT = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.BRASS_ENCASED_SHAFT,
		AllBlocks.BRASS_ENCASED_SHAFT.get()
	));
	public static final ItemEntry<BlockItem> ORNATE_IRON_WINDOW = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.ORNATE_IRON_WINDOW,
		AllBlocks.ORNATE_IRON_WINDOW.get()
	));
	public static final ItemEntry<BlockItem> ANDESITE_LADDER = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.ANDESITE_LADDER,
		AllBlocks.ANDESITE_LADDER.get()
	));
	public static final ItemEntry<BlockItem> BRASS_LADDER = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.BRASS_LADDER,
		AllBlocks.BRASS_LADDER.get()
	));
	public static final ItemEntry<BlockItem> COPPER_LADDER = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.COPPER_LADDER,
		AllBlocks.COPPER_LADDER.get()
	));
	public static final ItemEntry<MetalScaffoldingBlockItem> ANDESITE_SCAFFOLD = new ItemEntry<>((MetalScaffoldingBlockItem) registerBlock(AllBlockItemIds.ANDESITE_SCAFFOLD,
		AllBlocks.ANDESITE_SCAFFOLD.get(),
		MetalScaffoldingBlockItem::new
	));
	public static final ItemEntry<MetalScaffoldingBlockItem> BRASS_SCAFFOLD = new ItemEntry<>((MetalScaffoldingBlockItem) registerBlock(AllBlockItemIds.BRASS_SCAFFOLD,
		AllBlocks.BRASS_SCAFFOLD.get(),
		MetalScaffoldingBlockItem::new
	));
	public static final ItemEntry<MetalScaffoldingBlockItem> COPPER_SCAFFOLD = new ItemEntry<>((MetalScaffoldingBlockItem) registerBlock(AllBlockItemIds.COPPER_SCAFFOLD,
		AllBlocks.COPPER_SCAFFOLD.get(),
		MetalScaffoldingBlockItem::new
	));
	public static final ItemEntry<BlockItem> ANDESITE_BARS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.ANDESITE_BARS,
		AllBlocks.ANDESITE_BARS.get()
	));
	public static final ItemEntry<BlockItem> BRASS_BARS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.BRASS_BARS,
		AllBlocks.BRASS_BARS.get()
	));
	public static final ItemEntry<BlockItem> COPPER_BARS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.COPPER_BARS,
		AllBlocks.COPPER_BARS.get()
	));
	public static final ItemEntry<BlockItem> TRAIN_TRAPDOOR = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.TRAIN_TRAPDOOR,
		AllBlocks.TRAIN_TRAPDOOR.get()
	));
	public static final ItemEntry<BlockItem> FRAMED_GLASS_TRAPDOOR = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.FRAMED_GLASS_TRAPDOOR,
		AllBlocks.FRAMED_GLASS_TRAPDOOR.get()
	));
	public static final ItemEntry<BlockItem> ANDESITE_ALLOY_BLOCK = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.ANDESITE_ALLOY_BLOCK,
		AllBlocks.ANDESITE_ALLOY_BLOCK.get()
	));
	public static final ItemEntry<BlockItem> BOUND_CARDBOARD_BLOCK = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.BOUND_CARDBOARD_BLOCK,
		AllBlocks.BOUND_CARDBOARD_BLOCK.get(),
		new Properties().cookingFuel(AllFuelTimes.CARDBOARD_BLOCK)
	));
	public static final ItemEntry<BlockItem> EXPERIENCE_BLOCK = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.EXPERIENCE_BLOCK,
		AllBlocks.EXPERIENCE_BLOCK.get(),
		BlockItem::new,
		new Properties().rarity(Rarity.UNCOMMON)
	));
	public static final ItemEntry<BlockItem> ROSE_QUARTZ_BLOCK = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.ROSE_QUARTZ_BLOCK,
		AllBlocks.ROSE_QUARTZ_BLOCK.get()
	));
	public static final ItemEntry<BlockItem> ROSE_QUARTZ_TILES = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.ROSE_QUARTZ_TILES,
		AllBlocks.ROSE_QUARTZ_TILES.get()
	));
	public static final ItemEntry<BlockItem> SMALL_ROSE_QUARTZ_TILES = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_ROSE_QUARTZ_TILES,
		AllBlocks.SMALL_ROSE_QUARTZ_TILES.get()
	));
	public static final WeatheringCopperCollection<BlockItem> COPPER_SHINGLES = (WeatheringCopperCollection) WeatheringCopperCollection.registerItems(AllBlockItemIds.COPPER_SHINGLES,
		AllBlocks.COPPER_SHINGLES,
		Items::registerBlock
	);
	public static final WeatheringCopperCollection<BlockItem> COPPER_SHINGLE_SLAB = (WeatheringCopperCollection) WeatheringCopperCollection.registerItems(AllBlockItemIds.COPPER_SHINGLE_SLAB,
		AllBlocks.COPPER_SHINGLE_SLAB,
		Items::registerBlock
	);
	public static final WeatheringCopperCollection<BlockItem> COPPER_SHINGLE_STAIRS = (WeatheringCopperCollection) WeatheringCopperCollection.registerItems(AllBlockItemIds.COPPER_SHINGLE_STAIRS,
		AllBlocks.COPPER_SHINGLE_STAIRS,
		Items::registerBlock
	);
	public static final WeatheringCopperCollection<BlockItem> COPPER_TILES = (WeatheringCopperCollection) WeatheringCopperCollection.registerItems(AllBlockItemIds.COPPER_TILES,
		AllBlocks.COPPER_TILES,
		Items::registerBlock
	);
	public static final WeatheringCopperCollection<BlockItem> COPPER_TILE_SLAB = (WeatheringCopperCollection) WeatheringCopperCollection.registerItems(AllBlockItemIds.COPPER_TILE_SLAB,
		AllBlocks.COPPER_TILE_SLAB,
		Items::registerBlock
	);
	public static final WeatheringCopperCollection<BlockItem> COPPER_TILE_STAIRS = (WeatheringCopperCollection) WeatheringCopperCollection.registerItems(AllBlockItemIds.COPPER_TILE_STAIRS,
		AllBlocks.COPPER_TILE_STAIRS,
		Items::registerBlock
	);
	public static final ItemEntry<BlockItem> TILED_GLASS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.TILED_GLASS,
		AllBlocks.TILED_GLASS.get()
	));
	public static final ItemEntry<BlockItem> FRAMED_GLASS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.FRAMED_GLASS,
		AllBlocks.FRAMED_GLASS.get()
	));
	public static final ItemEntry<BlockItem> HORIZONTAL_FRAMED_GLASS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.HORIZONTAL_FRAMED_GLASS,
		AllBlocks.HORIZONTAL_FRAMED_GLASS.get()
	));
	public static final ItemEntry<BlockItem> VERTICAL_FRAMED_GLASS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.VERTICAL_FRAMED_GLASS,
		AllBlocks.VERTICAL_FRAMED_GLASS.get()
	));
	public static final ItemEntry<BlockItem> TILED_GLASS_PANE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.TILED_GLASS_PANE,
		AllBlocks.TILED_GLASS_PANE.get()
	));
	public static final ItemEntry<BlockItem> FRAMED_GLASS_PANE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.FRAMED_GLASS_PANE,
		AllBlocks.FRAMED_GLASS_PANE.get()
	));
	public static final ItemEntry<BlockItem> HORIZONTAL_FRAMED_GLASS_PANE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.HORIZONTAL_FRAMED_GLASS_PANE,
		AllBlocks.HORIZONTAL_FRAMED_GLASS_PANE.get()
	));
	public static final ItemEntry<BlockItem> VERTICAL_FRAMED_GLASS_PANE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.VERTICAL_FRAMED_GLASS_PANE,
		AllBlocks.VERTICAL_FRAMED_GLASS_PANE.get()
	));
	public static final ItemEntry<BlockItem> OAK_WINDOW = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.OAK_WINDOW,
		AllBlocks.OAK_WINDOW.get()
	));
	public static final ItemEntry<BlockItem> SPRUCE_WINDOW = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SPRUCE_WINDOW,
		AllBlocks.SPRUCE_WINDOW.get()
	));
	public static final ItemEntry<BlockItem> BIRCH_WINDOW = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.BIRCH_WINDOW,
		AllBlocks.BIRCH_WINDOW.get()
	));
	public static final ItemEntry<BlockItem> JUNGLE_WINDOW = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.JUNGLE_WINDOW,
		AllBlocks.JUNGLE_WINDOW.get()
	));
	public static final ItemEntry<BlockItem> ACACIA_WINDOW = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.ACACIA_WINDOW,
		AllBlocks.ACACIA_WINDOW.get()
	));
	public static final ItemEntry<BlockItem> DARK_OAK_WINDOW = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.DARK_OAK_WINDOW,
		AllBlocks.DARK_OAK_WINDOW.get()
	));
	public static final ItemEntry<BlockItem> MANGROVE_WINDOW = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.MANGROVE_WINDOW,
		AllBlocks.MANGROVE_WINDOW.get()
	));
	public static final ItemEntry<BlockItem> CRIMSON_WINDOW = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CRIMSON_WINDOW,
		AllBlocks.CRIMSON_WINDOW.get()
	));
	public static final ItemEntry<BlockItem> WARPED_WINDOW = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.WARPED_WINDOW,
		AllBlocks.WARPED_WINDOW.get()
	));
	public static final ItemEntry<BlockItem> CHERRY_WINDOW = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CHERRY_WINDOW,
		AllBlocks.CHERRY_WINDOW.get()
	));
	public static final ItemEntry<BlockItem> BAMBOO_WINDOW = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.BAMBOO_WINDOW,
		AllBlocks.BAMBOO_WINDOW.get()
	));
	public static final ItemEntry<BlockItem> OAK_WINDOW_PANE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.OAK_WINDOW_PANE,
		AllBlocks.OAK_WINDOW_PANE.get()
	));
	public static final ItemEntry<BlockItem> SPRUCE_WINDOW_PANE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SPRUCE_WINDOW_PANE,
		AllBlocks.SPRUCE_WINDOW_PANE.get()
	));
	public static final ItemEntry<BlockItem> BIRCH_WINDOW_PANE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.BIRCH_WINDOW_PANE,
		AllBlocks.BIRCH_WINDOW_PANE.get()
	));
	public static final ItemEntry<BlockItem> JUNGLE_WINDOW_PANE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.JUNGLE_WINDOW_PANE,
		AllBlocks.JUNGLE_WINDOW_PANE.get()
	));
	public static final ItemEntry<BlockItem> ACACIA_WINDOW_PANE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.ACACIA_WINDOW_PANE,
		AllBlocks.ACACIA_WINDOW_PANE.get()
	));
	public static final ItemEntry<BlockItem> DARK_OAK_WINDOW_PANE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.DARK_OAK_WINDOW_PANE,
		AllBlocks.DARK_OAK_WINDOW_PANE.get()
	));
	public static final ItemEntry<BlockItem> MANGROVE_WINDOW_PANE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.MANGROVE_WINDOW_PANE,
		AllBlocks.MANGROVE_WINDOW_PANE.get()
	));
	public static final ItemEntry<BlockItem> CRIMSON_WINDOW_PANE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CRIMSON_WINDOW_PANE,
		AllBlocks.CRIMSON_WINDOW_PANE.get()
	));
	public static final ItemEntry<BlockItem> WARPED_WINDOW_PANE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.WARPED_WINDOW_PANE,
		AllBlocks.WARPED_WINDOW_PANE.get()
	));
	public static final ItemEntry<BlockItem> CHERRY_WINDOW_PANE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CHERRY_WINDOW_PANE,
		AllBlocks.CHERRY_WINDOW_PANE.get()
	));
	public static final ItemEntry<BlockItem> BAMBOO_WINDOW_PANE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.BAMBOO_WINDOW_PANE,
		AllBlocks.BAMBOO_WINDOW_PANE.get()
	));
	public static final ItemEntry<BlockItem> ORNATE_IRON_WINDOW_PANE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.ORNATE_IRON_WINDOW_PANE,
		AllBlocks.ORNATE_IRON_WINDOW_PANE.get()
	));
	public static final ItemEntry<BlockItem> CUT_GRANITE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_GRANITE,
		AllBlocks.CUT_GRANITE.get()
	));
	public static final ItemEntry<BlockItem> CUT_GRANITE_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_GRANITE_STAIRS,
		AllBlocks.CUT_GRANITE_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> CUT_GRANITE_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_GRANITE_SLAB,
		AllBlocks.CUT_GRANITE_SLAB.get()
	));
	public static final ItemEntry<BlockItem> CUT_GRANITE_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_GRANITE_WALL,
		AllBlocks.CUT_GRANITE_WALL.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_GRANITE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_GRANITE,
		AllBlocks.POLISHED_CUT_GRANITE.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_GRANITE_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_GRANITE_STAIRS,
		AllBlocks.POLISHED_CUT_GRANITE_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_GRANITE_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_GRANITE_SLAB,
		AllBlocks.POLISHED_CUT_GRANITE_SLAB.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_GRANITE_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_GRANITE_WALL,
		AllBlocks.POLISHED_CUT_GRANITE_WALL.get()
	));
	public static final ItemEntry<BlockItem> CUT_GRANITE_BRICKS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_GRANITE_BRICKS,
		AllBlocks.CUT_GRANITE_BRICKS.get()
	));
	public static final ItemEntry<BlockItem> CUT_GRANITE_BRICK_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_GRANITE_BRICK_STAIRS,
		AllBlocks.CUT_GRANITE_BRICK_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> CUT_GRANITE_BRICK_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_GRANITE_BRICK_SLAB,
		AllBlocks.CUT_GRANITE_BRICK_SLAB.get()
	));
	public static final ItemEntry<BlockItem> CUT_GRANITE_BRICK_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_GRANITE_BRICK_WALL,
		AllBlocks.CUT_GRANITE_BRICK_WALL.get()
	));
	public static final ItemEntry<BlockItem> SMALL_GRANITE_BRICKS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_GRANITE_BRICKS,
		AllBlocks.SMALL_GRANITE_BRICKS.get()
	));
	public static final ItemEntry<BlockItem> SMALL_GRANITE_BRICK_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_GRANITE_BRICK_STAIRS,
		AllBlocks.SMALL_GRANITE_BRICK_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> SMALL_GRANITE_BRICK_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_GRANITE_BRICK_SLAB,
		AllBlocks.SMALL_GRANITE_BRICK_SLAB.get()
	));
	public static final ItemEntry<BlockItem> SMALL_GRANITE_BRICK_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_GRANITE_BRICK_WALL,
		AllBlocks.SMALL_GRANITE_BRICK_WALL.get()
	));
	public static final ItemEntry<BlockItem> LAYERED_GRANITE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.LAYERED_GRANITE,
		AllBlocks.LAYERED_GRANITE.get()
	));
	public static final ItemEntry<BlockItem> GRANITE_PILLAR = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.GRANITE_PILLAR,
		AllBlocks.GRANITE_PILLAR.get()
	));
	public static final ItemEntry<BlockItem> CUT_DIORITE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_DIORITE,
		AllBlocks.CUT_DIORITE.get()
	));
	public static final ItemEntry<BlockItem> CUT_DIORITE_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_DIORITE_STAIRS,
		AllBlocks.CUT_DIORITE_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> CUT_DIORITE_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_DIORITE_SLAB,
		AllBlocks.CUT_DIORITE_SLAB.get()
	));
	public static final ItemEntry<BlockItem> CUT_DIORITE_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_DIORITE_WALL,
		AllBlocks.CUT_DIORITE_WALL.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_DIORITE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_DIORITE,
		AllBlocks.POLISHED_CUT_DIORITE.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_DIORITE_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_DIORITE_STAIRS,
		AllBlocks.POLISHED_CUT_DIORITE_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_DIORITE_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_DIORITE_SLAB,
		AllBlocks.POLISHED_CUT_DIORITE_SLAB.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_DIORITE_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_DIORITE_WALL,
		AllBlocks.POLISHED_CUT_DIORITE_WALL.get()
	));
	public static final ItemEntry<BlockItem> CUT_DIORITE_BRICKS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_DIORITE_BRICKS,
		AllBlocks.CUT_DIORITE_BRICKS.get()
	));
	public static final ItemEntry<BlockItem> CUT_DIORITE_BRICK_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_DIORITE_BRICK_STAIRS,
		AllBlocks.CUT_DIORITE_BRICK_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> CUT_DIORITE_BRICK_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_DIORITE_BRICK_SLAB,
		AllBlocks.CUT_DIORITE_BRICK_SLAB.get()
	));
	public static final ItemEntry<BlockItem> CUT_DIORITE_BRICK_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_DIORITE_BRICK_WALL,
		AllBlocks.CUT_DIORITE_BRICK_WALL.get()
	));
	public static final ItemEntry<BlockItem> SMALL_DIORITE_BRICKS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_DIORITE_BRICKS,
		AllBlocks.SMALL_DIORITE_BRICKS.get()
	));
	public static final ItemEntry<BlockItem> SMALL_DIORITE_BRICK_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_DIORITE_BRICK_STAIRS,
		AllBlocks.SMALL_DIORITE_BRICK_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> SMALL_DIORITE_BRICK_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_DIORITE_BRICK_SLAB,
		AllBlocks.SMALL_DIORITE_BRICK_SLAB.get()
	));
	public static final ItemEntry<BlockItem> SMALL_DIORITE_BRICK_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_DIORITE_BRICK_WALL,
		AllBlocks.SMALL_DIORITE_BRICK_WALL.get()
	));
	public static final ItemEntry<BlockItem> LAYERED_DIORITE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.LAYERED_DIORITE,
		AllBlocks.LAYERED_DIORITE.get()
	));
	public static final ItemEntry<BlockItem> DIORITE_PILLAR = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.DIORITE_PILLAR,
		AllBlocks.DIORITE_PILLAR.get()
	));
	public static final ItemEntry<BlockItem> CUT_ANDESITE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_ANDESITE,
		AllBlocks.CUT_ANDESITE.get()
	));
	public static final ItemEntry<BlockItem> CUT_ANDESITE_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_ANDESITE_STAIRS,
		AllBlocks.CUT_ANDESITE_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> CUT_ANDESITE_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_ANDESITE_SLAB,
		AllBlocks.CUT_ANDESITE_SLAB.get()
	));
	public static final ItemEntry<BlockItem> CUT_ANDESITE_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_ANDESITE_WALL,
		AllBlocks.CUT_ANDESITE_WALL.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_ANDESITE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_ANDESITE,
		AllBlocks.POLISHED_CUT_ANDESITE.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_ANDESITE_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_ANDESITE_STAIRS,
		AllBlocks.POLISHED_CUT_ANDESITE_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_ANDESITE_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_ANDESITE_SLAB,
		AllBlocks.POLISHED_CUT_ANDESITE_SLAB.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_ANDESITE_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_ANDESITE_WALL,
		AllBlocks.POLISHED_CUT_ANDESITE_WALL.get()
	));
	public static final ItemEntry<BlockItem> CUT_ANDESITE_BRICKS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_ANDESITE_BRICKS,
		AllBlocks.CUT_ANDESITE_BRICKS.get()
	));
	public static final ItemEntry<BlockItem> CUT_ANDESITE_BRICK_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_ANDESITE_BRICK_STAIRS,
		AllBlocks.CUT_ANDESITE_BRICK_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> CUT_ANDESITE_BRICK_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_ANDESITE_BRICK_SLAB,
		AllBlocks.CUT_ANDESITE_BRICK_SLAB.get()
	));
	public static final ItemEntry<BlockItem> CUT_ANDESITE_BRICK_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_ANDESITE_BRICK_WALL,
		AllBlocks.CUT_ANDESITE_BRICK_WALL.get()
	));
	public static final ItemEntry<BlockItem> SMALL_ANDESITE_BRICKS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_ANDESITE_BRICKS,
		AllBlocks.SMALL_ANDESITE_BRICKS.get()
	));
	public static final ItemEntry<BlockItem> SMALL_ANDESITE_BRICK_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_ANDESITE_BRICK_STAIRS,
		AllBlocks.SMALL_ANDESITE_BRICK_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> SMALL_ANDESITE_BRICK_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_ANDESITE_BRICK_SLAB,
		AllBlocks.SMALL_ANDESITE_BRICK_SLAB.get()
	));
	public static final ItemEntry<BlockItem> SMALL_ANDESITE_BRICK_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_ANDESITE_BRICK_WALL,
		AllBlocks.SMALL_ANDESITE_BRICK_WALL.get()
	));
	public static final ItemEntry<BlockItem> LAYERED_ANDESITE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.LAYERED_ANDESITE,
		AllBlocks.LAYERED_ANDESITE.get()
	));
	public static final ItemEntry<BlockItem> ANDESITE_PILLAR = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.ANDESITE_PILLAR,
		AllBlocks.ANDESITE_PILLAR.get()
	));
	public static final ItemEntry<BlockItem> CUT_CALCITE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_CALCITE,
		AllBlocks.CUT_CALCITE.get()
	));
	public static final ItemEntry<BlockItem> CUT_CALCITE_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_CALCITE_STAIRS,
		AllBlocks.CUT_CALCITE_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> CUT_CALCITE_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_CALCITE_SLAB,
		AllBlocks.CUT_CALCITE_SLAB.get()
	));
	public static final ItemEntry<BlockItem> CUT_CALCITE_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_CALCITE_WALL,
		AllBlocks.CUT_CALCITE_WALL.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_CALCITE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_CALCITE,
		AllBlocks.POLISHED_CUT_CALCITE.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_CALCITE_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_CALCITE_STAIRS,
		AllBlocks.POLISHED_CUT_CALCITE_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_CALCITE_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_CALCITE_SLAB,
		AllBlocks.POLISHED_CUT_CALCITE_SLAB.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_CALCITE_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_CALCITE_WALL,
		AllBlocks.POLISHED_CUT_CALCITE_WALL.get()
	));
	public static final ItemEntry<BlockItem> CUT_CALCITE_BRICKS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_CALCITE_BRICKS,
		AllBlocks.CUT_CALCITE_BRICKS.get()
	));
	public static final ItemEntry<BlockItem> CUT_CALCITE_BRICK_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_CALCITE_BRICK_STAIRS,
		AllBlocks.CUT_CALCITE_BRICK_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> CUT_CALCITE_BRICK_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_CALCITE_BRICK_SLAB,
		AllBlocks.CUT_CALCITE_BRICK_SLAB.get()
	));
	public static final ItemEntry<BlockItem> CUT_CALCITE_BRICK_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_CALCITE_BRICK_WALL,
		AllBlocks.CUT_CALCITE_BRICK_WALL.get()
	));
	public static final ItemEntry<BlockItem> SMALL_CALCITE_BRICKS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_CALCITE_BRICKS,
		AllBlocks.SMALL_CALCITE_BRICKS.get()
	));
	public static final ItemEntry<BlockItem> SMALL_CALCITE_BRICK_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_CALCITE_BRICK_STAIRS,
		AllBlocks.SMALL_CALCITE_BRICK_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> SMALL_CALCITE_BRICK_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_CALCITE_BRICK_SLAB,
		AllBlocks.SMALL_CALCITE_BRICK_SLAB.get()
	));
	public static final ItemEntry<BlockItem> SMALL_CALCITE_BRICK_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_CALCITE_BRICK_WALL,
		AllBlocks.SMALL_CALCITE_BRICK_WALL.get()
	));
	public static final ItemEntry<BlockItem> LAYERED_CALCITE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.LAYERED_CALCITE,
		AllBlocks.LAYERED_CALCITE.get()
	));
	public static final ItemEntry<BlockItem> CALCITE_PILLAR = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CALCITE_PILLAR,
		AllBlocks.CALCITE_PILLAR.get()
	));
	public static final ItemEntry<BlockItem> CUT_DRIPSTONE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_DRIPSTONE,
		AllBlocks.CUT_DRIPSTONE.get()
	));
	public static final ItemEntry<BlockItem> CUT_DRIPSTONE_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_DRIPSTONE_STAIRS,
		AllBlocks.CUT_DRIPSTONE_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> CUT_DRIPSTONE_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_DRIPSTONE_SLAB,
		AllBlocks.CUT_DRIPSTONE_SLAB.get()
	));
	public static final ItemEntry<BlockItem> CUT_DRIPSTONE_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_DRIPSTONE_WALL,
		AllBlocks.CUT_DRIPSTONE_WALL.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_DRIPSTONE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_DRIPSTONE,
		AllBlocks.POLISHED_CUT_DRIPSTONE.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_DRIPSTONE_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_DRIPSTONE_STAIRS,
		AllBlocks.POLISHED_CUT_DRIPSTONE_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_DRIPSTONE_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_DRIPSTONE_SLAB,
		AllBlocks.POLISHED_CUT_DRIPSTONE_SLAB.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_DRIPSTONE_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_DRIPSTONE_WALL,
		AllBlocks.POLISHED_CUT_DRIPSTONE_WALL.get()
	));
	public static final ItemEntry<BlockItem> CUT_DRIPSTONE_BRICKS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_DRIPSTONE_BRICKS,
		AllBlocks.CUT_DRIPSTONE_BRICKS.get()
	));
	public static final ItemEntry<BlockItem> CUT_DRIPSTONE_BRICK_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_DRIPSTONE_BRICK_STAIRS,
		AllBlocks.CUT_DRIPSTONE_BRICK_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> CUT_DRIPSTONE_BRICK_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_DRIPSTONE_BRICK_SLAB,
		AllBlocks.CUT_DRIPSTONE_BRICK_SLAB.get()
	));
	public static final ItemEntry<BlockItem> CUT_DRIPSTONE_BRICK_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_DRIPSTONE_BRICK_WALL,
		AllBlocks.CUT_DRIPSTONE_BRICK_WALL.get()
	));
	public static final ItemEntry<BlockItem> SMALL_DRIPSTONE_BRICKS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_DRIPSTONE_BRICKS,
		AllBlocks.SMALL_DRIPSTONE_BRICKS.get()
	));
	public static final ItemEntry<BlockItem> SMALL_DRIPSTONE_BRICK_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_DRIPSTONE_BRICK_STAIRS,
		AllBlocks.SMALL_DRIPSTONE_BRICK_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> SMALL_DRIPSTONE_BRICK_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_DRIPSTONE_BRICK_SLAB,
		AllBlocks.SMALL_DRIPSTONE_BRICK_SLAB.get()
	));
	public static final ItemEntry<BlockItem> SMALL_DRIPSTONE_BRICK_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_DRIPSTONE_BRICK_WALL,
		AllBlocks.SMALL_DRIPSTONE_BRICK_WALL.get()
	));
	public static final ItemEntry<BlockItem> LAYERED_DRIPSTONE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.LAYERED_DRIPSTONE,
		AllBlocks.LAYERED_DRIPSTONE.get()
	));
	public static final ItemEntry<BlockItem> DRIPSTONE_PILLAR = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.DRIPSTONE_PILLAR,
		AllBlocks.DRIPSTONE_PILLAR.get()
	));
	public static final ItemEntry<BlockItem> CUT_DEEPSLATE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_DEEPSLATE,
		AllBlocks.CUT_DEEPSLATE.get()
	));
	public static final ItemEntry<BlockItem> CUT_DEEPSLATE_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_DEEPSLATE_STAIRS,
		AllBlocks.CUT_DEEPSLATE_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> CUT_DEEPSLATE_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_DEEPSLATE_SLAB,
		AllBlocks.CUT_DEEPSLATE_SLAB.get()
	));
	public static final ItemEntry<BlockItem> CUT_DEEPSLATE_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_DEEPSLATE_WALL,
		AllBlocks.CUT_DEEPSLATE_WALL.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_DEEPSLATE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_DEEPSLATE,
		AllBlocks.POLISHED_CUT_DEEPSLATE.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_DEEPSLATE_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_DEEPSLATE_STAIRS,
		AllBlocks.POLISHED_CUT_DEEPSLATE_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_DEEPSLATE_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_DEEPSLATE_SLAB,
		AllBlocks.POLISHED_CUT_DEEPSLATE_SLAB.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_DEEPSLATE_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_DEEPSLATE_WALL,
		AllBlocks.POLISHED_CUT_DEEPSLATE_WALL.get()
	));
	public static final ItemEntry<BlockItem> CUT_DEEPSLATE_BRICKS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_DEEPSLATE_BRICKS,
		AllBlocks.CUT_DEEPSLATE_BRICKS.get()
	));
	public static final ItemEntry<BlockItem> CUT_DEEPSLATE_BRICK_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_DEEPSLATE_BRICK_STAIRS,
		AllBlocks.CUT_DEEPSLATE_BRICK_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> CUT_DEEPSLATE_BRICK_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_DEEPSLATE_BRICK_SLAB,
		AllBlocks.CUT_DEEPSLATE_BRICK_SLAB.get()
	));
	public static final ItemEntry<BlockItem> CUT_DEEPSLATE_BRICK_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_DEEPSLATE_BRICK_WALL,
		AllBlocks.CUT_DEEPSLATE_BRICK_WALL.get()
	));
	public static final ItemEntry<BlockItem> SMALL_DEEPSLATE_BRICKS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_DEEPSLATE_BRICKS,
		AllBlocks.SMALL_DEEPSLATE_BRICKS.get()
	));
	public static final ItemEntry<BlockItem> SMALL_DEEPSLATE_BRICK_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_DEEPSLATE_BRICK_STAIRS,
		AllBlocks.SMALL_DEEPSLATE_BRICK_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> SMALL_DEEPSLATE_BRICK_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_DEEPSLATE_BRICK_SLAB,
		AllBlocks.SMALL_DEEPSLATE_BRICK_SLAB.get()
	));
	public static final ItemEntry<BlockItem> SMALL_DEEPSLATE_BRICK_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_DEEPSLATE_BRICK_WALL,
		AllBlocks.SMALL_DEEPSLATE_BRICK_WALL.get()
	));
	public static final ItemEntry<BlockItem> LAYERED_DEEPSLATE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.LAYERED_DEEPSLATE,
		AllBlocks.LAYERED_DEEPSLATE.get()
	));
	public static final ItemEntry<BlockItem> DEEPSLATE_PILLAR = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.DEEPSLATE_PILLAR,
		AllBlocks.DEEPSLATE_PILLAR.get()
	));
	public static final ItemEntry<BlockItem> CUT_TUFF = new ItemEntry<>((BlockItem) registerBlock(AllBlockItemIds.CUT_TUFF, AllBlocks.CUT_TUFF.get()));
	public static final ItemEntry<BlockItem> CUT_TUFF_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_TUFF_STAIRS,
		AllBlocks.CUT_TUFF_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> CUT_TUFF_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_TUFF_SLAB,
		AllBlocks.CUT_TUFF_SLAB.get()
	));
	public static final ItemEntry<BlockItem> CUT_TUFF_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_TUFF_WALL,
		AllBlocks.CUT_TUFF_WALL.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_TUFF = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_TUFF,
		AllBlocks.POLISHED_CUT_TUFF.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_TUFF_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_TUFF_STAIRS,
		AllBlocks.POLISHED_CUT_TUFF_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_TUFF_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_TUFF_SLAB,
		AllBlocks.POLISHED_CUT_TUFF_SLAB.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_TUFF_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_TUFF_WALL,
		AllBlocks.POLISHED_CUT_TUFF_WALL.get()
	));
	public static final ItemEntry<BlockItem> CUT_TUFF_BRICKS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_TUFF_BRICKS,
		AllBlocks.CUT_TUFF_BRICKS.get()
	));
	public static final ItemEntry<BlockItem> CUT_TUFF_BRICK_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_TUFF_BRICK_STAIRS,
		AllBlocks.CUT_TUFF_BRICK_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> CUT_TUFF_BRICK_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_TUFF_BRICK_SLAB,
		AllBlocks.CUT_TUFF_BRICK_SLAB.get()
	));
	public static final ItemEntry<BlockItem> CUT_TUFF_BRICK_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_TUFF_BRICK_WALL,
		AllBlocks.CUT_TUFF_BRICK_WALL.get()
	));
	public static final ItemEntry<BlockItem> SMALL_TUFF_BRICKS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_TUFF_BRICKS,
		AllBlocks.SMALL_TUFF_BRICKS.get()
	));
	public static final ItemEntry<BlockItem> SMALL_TUFF_BRICK_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_TUFF_BRICK_STAIRS,
		AllBlocks.SMALL_TUFF_BRICK_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> SMALL_TUFF_BRICK_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_TUFF_BRICK_SLAB,
		AllBlocks.SMALL_TUFF_BRICK_SLAB.get()
	));
	public static final ItemEntry<BlockItem> SMALL_TUFF_BRICK_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_TUFF_BRICK_WALL,
		AllBlocks.SMALL_TUFF_BRICK_WALL.get()
	));
	public static final ItemEntry<BlockItem> LAYERED_TUFF = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.LAYERED_TUFF,
		AllBlocks.LAYERED_TUFF.get()
	));
	public static final ItemEntry<BlockItem> TUFF_PILLAR = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.TUFF_PILLAR,
		AllBlocks.TUFF_PILLAR.get()
	));
	public static final ItemEntry<BlockItem> ASURINE = new ItemEntry<>((BlockItem) registerBlock(AllBlockItemIds.ASURINE, AllBlocks.ASURINE.get()));
	public static final ItemEntry<BlockItem> CUT_ASURINE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_ASURINE,
		AllBlocks.CUT_ASURINE.get()
	));
	public static final ItemEntry<BlockItem> CUT_ASURINE_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_ASURINE_STAIRS,
		AllBlocks.CUT_ASURINE_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> CUT_ASURINE_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_ASURINE_SLAB,
		AllBlocks.CUT_ASURINE_SLAB.get()
	));
	public static final ItemEntry<BlockItem> CUT_ASURINE_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_ASURINE_WALL,
		AllBlocks.CUT_ASURINE_WALL.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_ASURINE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_ASURINE,
		AllBlocks.POLISHED_CUT_ASURINE.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_ASURINE_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_ASURINE_STAIRS,
		AllBlocks.POLISHED_CUT_ASURINE_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_ASURINE_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_ASURINE_SLAB,
		AllBlocks.POLISHED_CUT_ASURINE_SLAB.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_ASURINE_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_ASURINE_WALL,
		AllBlocks.POLISHED_CUT_ASURINE_WALL.get()
	));
	public static final ItemEntry<BlockItem> CUT_ASURINE_BRICKS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_ASURINE_BRICKS,
		AllBlocks.CUT_ASURINE_BRICKS.get()
	));
	public static final ItemEntry<BlockItem> CUT_ASURINE_BRICK_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_ASURINE_BRICK_STAIRS,
		AllBlocks.CUT_ASURINE_BRICK_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> CUT_ASURINE_BRICK_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_ASURINE_BRICK_SLAB,
		AllBlocks.CUT_ASURINE_BRICK_SLAB.get()
	));
	public static final ItemEntry<BlockItem> CUT_ASURINE_BRICK_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_ASURINE_BRICK_WALL,
		AllBlocks.CUT_ASURINE_BRICK_WALL.get()
	));
	public static final ItemEntry<BlockItem> SMALL_ASURINE_BRICKS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_ASURINE_BRICKS,
		AllBlocks.SMALL_ASURINE_BRICKS.get()
	));
	public static final ItemEntry<BlockItem> SMALL_ASURINE_BRICK_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_ASURINE_BRICK_STAIRS,
		AllBlocks.SMALL_ASURINE_BRICK_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> SMALL_ASURINE_BRICK_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_ASURINE_BRICK_SLAB,
		AllBlocks.SMALL_ASURINE_BRICK_SLAB.get()
	));
	public static final ItemEntry<BlockItem> SMALL_ASURINE_BRICK_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_ASURINE_BRICK_WALL,
		AllBlocks.SMALL_ASURINE_BRICK_WALL.get()
	));
	public static final ItemEntry<BlockItem> LAYERED_ASURINE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.LAYERED_ASURINE,
		AllBlocks.LAYERED_ASURINE.get()
	));
	public static final ItemEntry<BlockItem> ASURINE_PILLAR = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.ASURINE_PILLAR,
		AllBlocks.ASURINE_PILLAR.get()
	));
	public static final ItemEntry<BlockItem> CRIMSITE = new ItemEntry<>((BlockItem) registerBlock(AllBlockItemIds.CRIMSITE, AllBlocks.CRIMSITE.get()));
	public static final ItemEntry<BlockItem> CUT_CRIMSITE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_CRIMSITE,
		AllBlocks.CUT_CRIMSITE.get()
	));
	public static final ItemEntry<BlockItem> CUT_CRIMSITE_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_CRIMSITE_STAIRS,
		AllBlocks.CUT_CRIMSITE_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> CUT_CRIMSITE_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_CRIMSITE_SLAB,
		AllBlocks.CUT_CRIMSITE_SLAB.get()
	));
	public static final ItemEntry<BlockItem> CUT_CRIMSITE_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_CRIMSITE_WALL,
		AllBlocks.CUT_CRIMSITE_WALL.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_CRIMSITE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_CRIMSITE,
		AllBlocks.POLISHED_CUT_CRIMSITE.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_CRIMSITE_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_CRIMSITE_STAIRS,
		AllBlocks.POLISHED_CUT_CRIMSITE_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_CRIMSITE_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_CRIMSITE_SLAB,
		AllBlocks.POLISHED_CUT_CRIMSITE_SLAB.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_CRIMSITE_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_CRIMSITE_WALL,
		AllBlocks.POLISHED_CUT_CRIMSITE_WALL.get()
	));
	public static final ItemEntry<BlockItem> CUT_CRIMSITE_BRICKS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_CRIMSITE_BRICKS,
		AllBlocks.CUT_CRIMSITE_BRICKS.get()
	));
	public static final ItemEntry<BlockItem> CUT_CRIMSITE_BRICK_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_CRIMSITE_BRICK_STAIRS,
		AllBlocks.CUT_CRIMSITE_BRICK_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> CUT_CRIMSITE_BRICK_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_CRIMSITE_BRICK_SLAB,
		AllBlocks.CUT_CRIMSITE_BRICK_SLAB.get()
	));
	public static final ItemEntry<BlockItem> CUT_CRIMSITE_BRICK_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_CRIMSITE_BRICK_WALL,
		AllBlocks.CUT_CRIMSITE_BRICK_WALL.get()
	));
	public static final ItemEntry<BlockItem> SMALL_CRIMSITE_BRICKS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_CRIMSITE_BRICKS,
		AllBlocks.SMALL_CRIMSITE_BRICKS.get()
	));
	public static final ItemEntry<BlockItem> SMALL_CRIMSITE_BRICK_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_CRIMSITE_BRICK_STAIRS,
		AllBlocks.SMALL_CRIMSITE_BRICK_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> SMALL_CRIMSITE_BRICK_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_CRIMSITE_BRICK_SLAB,
		AllBlocks.SMALL_CRIMSITE_BRICK_SLAB.get()
	));
	public static final ItemEntry<BlockItem> SMALL_CRIMSITE_BRICK_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_CRIMSITE_BRICK_WALL,
		AllBlocks.SMALL_CRIMSITE_BRICK_WALL.get()
	));
	public static final ItemEntry<BlockItem> LAYERED_CRIMSITE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.LAYERED_CRIMSITE,
		AllBlocks.LAYERED_CRIMSITE.get()
	));
	public static final ItemEntry<BlockItem> CRIMSITE_PILLAR = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CRIMSITE_PILLAR,
		AllBlocks.CRIMSITE_PILLAR.get()
	));
	public static final ItemEntry<BlockItem> LIMESTONE = new ItemEntry<>((BlockItem) registerBlock(AllBlockItemIds.LIMESTONE, AllBlocks.LIMESTONE.get()));
	public static final ItemEntry<BlockItem> CUT_LIMESTONE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_LIMESTONE,
		AllBlocks.CUT_LIMESTONE.get()
	));
	public static final ItemEntry<BlockItem> CUT_LIMESTONE_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_LIMESTONE_STAIRS,
		AllBlocks.CUT_LIMESTONE_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> CUT_LIMESTONE_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_LIMESTONE_SLAB,
		AllBlocks.CUT_LIMESTONE_SLAB.get()
	));
	public static final ItemEntry<BlockItem> CUT_LIMESTONE_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_LIMESTONE_WALL,
		AllBlocks.CUT_LIMESTONE_WALL.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_LIMESTONE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_LIMESTONE,
		AllBlocks.POLISHED_CUT_LIMESTONE.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_LIMESTONE_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_LIMESTONE_STAIRS,
		AllBlocks.POLISHED_CUT_LIMESTONE_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_LIMESTONE_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_LIMESTONE_SLAB,
		AllBlocks.POLISHED_CUT_LIMESTONE_SLAB.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_LIMESTONE_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_LIMESTONE_WALL,
		AllBlocks.POLISHED_CUT_LIMESTONE_WALL.get()
	));
	public static final ItemEntry<BlockItem> CUT_LIMESTONE_BRICKS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_LIMESTONE_BRICKS,
		AllBlocks.CUT_LIMESTONE_BRICKS.get()
	));
	public static final ItemEntry<BlockItem> CUT_LIMESTONE_BRICK_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_LIMESTONE_BRICK_STAIRS,
		AllBlocks.CUT_LIMESTONE_BRICK_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> CUT_LIMESTONE_BRICK_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_LIMESTONE_BRICK_SLAB,
		AllBlocks.CUT_LIMESTONE_BRICK_SLAB.get()
	));
	public static final ItemEntry<BlockItem> CUT_LIMESTONE_BRICK_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_LIMESTONE_BRICK_WALL,
		AllBlocks.CUT_LIMESTONE_BRICK_WALL.get()
	));
	public static final ItemEntry<BlockItem> SMALL_LIMESTONE_BRICKS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_LIMESTONE_BRICKS,
		AllBlocks.SMALL_LIMESTONE_BRICKS.get()
	));
	public static final ItemEntry<BlockItem> SMALL_LIMESTONE_BRICK_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_LIMESTONE_BRICK_STAIRS,
		AllBlocks.SMALL_LIMESTONE_BRICK_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> SMALL_LIMESTONE_BRICK_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_LIMESTONE_BRICK_SLAB,
		AllBlocks.SMALL_LIMESTONE_BRICK_SLAB.get()
	));
	public static final ItemEntry<BlockItem> SMALL_LIMESTONE_BRICK_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_LIMESTONE_BRICK_WALL,
		AllBlocks.SMALL_LIMESTONE_BRICK_WALL.get()
	));
	public static final ItemEntry<BlockItem> LAYERED_LIMESTONE = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.LAYERED_LIMESTONE,
		AllBlocks.LAYERED_LIMESTONE.get()
	));
	public static final ItemEntry<BlockItem> LIMESTONE_PILLAR = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.LIMESTONE_PILLAR,
		AllBlocks.LIMESTONE_PILLAR.get()
	));
	public static final ItemEntry<BlockItem> OCHRUM = new ItemEntry<>((BlockItem) registerBlock(AllBlockItemIds.OCHRUM, AllBlocks.OCHRUM.get()));
	public static final ItemEntry<BlockItem> CUT_OCHRUM = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_OCHRUM,
		AllBlocks.CUT_OCHRUM.get()
	));
	public static final ItemEntry<BlockItem> CUT_OCHRUM_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_OCHRUM_STAIRS,
		AllBlocks.CUT_OCHRUM_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> CUT_OCHRUM_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_OCHRUM_SLAB,
		AllBlocks.CUT_OCHRUM_SLAB.get()
	));
	public static final ItemEntry<BlockItem> CUT_OCHRUM_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_OCHRUM_WALL,
		AllBlocks.CUT_OCHRUM_WALL.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_OCHRUM = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_OCHRUM,
		AllBlocks.POLISHED_CUT_OCHRUM.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_OCHRUM_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_OCHRUM_STAIRS,
		AllBlocks.POLISHED_CUT_OCHRUM_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_OCHRUM_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_OCHRUM_SLAB,
		AllBlocks.POLISHED_CUT_OCHRUM_SLAB.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_OCHRUM_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_OCHRUM_WALL,
		AllBlocks.POLISHED_CUT_OCHRUM_WALL.get()
	));
	public static final ItemEntry<BlockItem> CUT_OCHRUM_BRICKS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_OCHRUM_BRICKS,
		AllBlocks.CUT_OCHRUM_BRICKS.get()
	));
	public static final ItemEntry<BlockItem> CUT_OCHRUM_BRICK_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_OCHRUM_BRICK_STAIRS,
		AllBlocks.CUT_OCHRUM_BRICK_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> CUT_OCHRUM_BRICK_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_OCHRUM_BRICK_SLAB,
		AllBlocks.CUT_OCHRUM_BRICK_SLAB.get()
	));
	public static final ItemEntry<BlockItem> CUT_OCHRUM_BRICK_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_OCHRUM_BRICK_WALL,
		AllBlocks.CUT_OCHRUM_BRICK_WALL.get()
	));
	public static final ItemEntry<BlockItem> SMALL_OCHRUM_BRICKS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_OCHRUM_BRICKS,
		AllBlocks.SMALL_OCHRUM_BRICKS.get()
	));
	public static final ItemEntry<BlockItem> SMALL_OCHRUM_BRICK_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_OCHRUM_BRICK_STAIRS,
		AllBlocks.SMALL_OCHRUM_BRICK_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> SMALL_OCHRUM_BRICK_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_OCHRUM_BRICK_SLAB,
		AllBlocks.SMALL_OCHRUM_BRICK_SLAB.get()
	));
	public static final ItemEntry<BlockItem> SMALL_OCHRUM_BRICK_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_OCHRUM_BRICK_WALL,
		AllBlocks.SMALL_OCHRUM_BRICK_WALL.get()
	));
	public static final ItemEntry<BlockItem> LAYERED_OCHRUM = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.LAYERED_OCHRUM,
		AllBlocks.LAYERED_OCHRUM.get()
	));
	public static final ItemEntry<BlockItem> OCHRUM_PILLAR = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.OCHRUM_PILLAR,
		AllBlocks.OCHRUM_PILLAR.get()
	));
	public static final ItemEntry<BlockItem> SCORIA = new ItemEntry<>((BlockItem) registerBlock(AllBlockItemIds.SCORIA, AllBlocks.SCORIA.get()));
	public static final ItemEntry<BlockItem> CUT_SCORIA = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_SCORIA,
		AllBlocks.CUT_SCORIA.get()
	));
	public static final ItemEntry<BlockItem> CUT_SCORIA_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_SCORIA_STAIRS,
		AllBlocks.CUT_SCORIA_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> CUT_SCORIA_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_SCORIA_SLAB,
		AllBlocks.CUT_SCORIA_SLAB.get()
	));
	public static final ItemEntry<BlockItem> CUT_SCORIA_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_SCORIA_WALL,
		AllBlocks.CUT_SCORIA_WALL.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_SCORIA = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_SCORIA,
		AllBlocks.POLISHED_CUT_SCORIA.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_SCORIA_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_SCORIA_STAIRS,
		AllBlocks.POLISHED_CUT_SCORIA_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_SCORIA_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_SCORIA_SLAB,
		AllBlocks.POLISHED_CUT_SCORIA_SLAB.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_SCORIA_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_SCORIA_WALL,
		AllBlocks.POLISHED_CUT_SCORIA_WALL.get()
	));
	public static final ItemEntry<BlockItem> CUT_SCORIA_BRICKS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_SCORIA_BRICKS,
		AllBlocks.CUT_SCORIA_BRICKS.get()
	));
	public static final ItemEntry<BlockItem> CUT_SCORIA_BRICK_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_SCORIA_BRICK_STAIRS,
		AllBlocks.CUT_SCORIA_BRICK_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> CUT_SCORIA_BRICK_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_SCORIA_BRICK_SLAB,
		AllBlocks.CUT_SCORIA_BRICK_SLAB.get()
	));
	public static final ItemEntry<BlockItem> CUT_SCORIA_BRICK_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_SCORIA_BRICK_WALL,
		AllBlocks.CUT_SCORIA_BRICK_WALL.get()
	));
	public static final ItemEntry<BlockItem> SMALL_SCORIA_BRICKS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_SCORIA_BRICKS,
		AllBlocks.SMALL_SCORIA_BRICKS.get()
	));
	public static final ItemEntry<BlockItem> SMALL_SCORIA_BRICK_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_SCORIA_BRICK_STAIRS,
		AllBlocks.SMALL_SCORIA_BRICK_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> SMALL_SCORIA_BRICK_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_SCORIA_BRICK_SLAB,
		AllBlocks.SMALL_SCORIA_BRICK_SLAB.get()
	));
	public static final ItemEntry<BlockItem> SMALL_SCORIA_BRICK_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_SCORIA_BRICK_WALL,
		AllBlocks.SMALL_SCORIA_BRICK_WALL.get()
	));
	public static final ItemEntry<BlockItem> LAYERED_SCORIA = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.LAYERED_SCORIA,
		AllBlocks.LAYERED_SCORIA.get()
	));
	public static final ItemEntry<BlockItem> SCORIA_PILLAR = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SCORIA_PILLAR,
		AllBlocks.SCORIA_PILLAR.get()
	));
	public static final ItemEntry<BlockItem> SCORCHIA = new ItemEntry<>((BlockItem) registerBlock(AllBlockItemIds.SCORCHIA, AllBlocks.SCORCHIA.get()));
	public static final ItemEntry<BlockItem> CUT_SCORCHIA = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_SCORCHIA,
		AllBlocks.CUT_SCORCHIA.get()
	));
	public static final ItemEntry<BlockItem> CUT_SCORCHIA_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_SCORCHIA_STAIRS,
		AllBlocks.CUT_SCORCHIA_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> CUT_SCORCHIA_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_SCORCHIA_SLAB,
		AllBlocks.CUT_SCORCHIA_SLAB.get()
	));
	public static final ItemEntry<BlockItem> CUT_SCORCHIA_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_SCORCHIA_WALL,
		AllBlocks.CUT_SCORCHIA_WALL.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_SCORCHIA = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_SCORCHIA,
		AllBlocks.POLISHED_CUT_SCORCHIA.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_SCORCHIA_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_SCORCHIA_STAIRS,
		AllBlocks.POLISHED_CUT_SCORCHIA_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_SCORCHIA_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_SCORCHIA_SLAB,
		AllBlocks.POLISHED_CUT_SCORCHIA_SLAB.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_SCORCHIA_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_SCORCHIA_WALL,
		AllBlocks.POLISHED_CUT_SCORCHIA_WALL.get()
	));
	public static final ItemEntry<BlockItem> CUT_SCORCHIA_BRICKS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_SCORCHIA_BRICKS,
		AllBlocks.CUT_SCORCHIA_BRICKS.get()
	));
	public static final ItemEntry<BlockItem> CUT_SCORCHIA_BRICK_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_SCORCHIA_BRICK_STAIRS,
		AllBlocks.CUT_SCORCHIA_BRICK_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> CUT_SCORCHIA_BRICK_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_SCORCHIA_BRICK_SLAB,
		AllBlocks.CUT_SCORCHIA_BRICK_SLAB.get()
	));
	public static final ItemEntry<BlockItem> CUT_SCORCHIA_BRICK_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_SCORCHIA_BRICK_WALL,
		AllBlocks.CUT_SCORCHIA_BRICK_WALL.get()
	));
	public static final ItemEntry<BlockItem> SMALL_SCORCHIA_BRICKS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_SCORCHIA_BRICKS,
		AllBlocks.SMALL_SCORCHIA_BRICKS.get()
	));
	public static final ItemEntry<BlockItem> SMALL_SCORCHIA_BRICK_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_SCORCHIA_BRICK_STAIRS,
		AllBlocks.SMALL_SCORCHIA_BRICK_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> SMALL_SCORCHIA_BRICK_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_SCORCHIA_BRICK_SLAB,
		AllBlocks.SMALL_SCORCHIA_BRICK_SLAB.get()
	));
	public static final ItemEntry<BlockItem> SMALL_SCORCHIA_BRICK_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_SCORCHIA_BRICK_WALL,
		AllBlocks.SMALL_SCORCHIA_BRICK_WALL.get()
	));
	public static final ItemEntry<BlockItem> LAYERED_SCORCHIA = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.LAYERED_SCORCHIA,
		AllBlocks.LAYERED_SCORCHIA.get()
	));
	public static final ItemEntry<BlockItem> SCORCHIA_PILLAR = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SCORCHIA_PILLAR,
		AllBlocks.SCORCHIA_PILLAR.get()
	));
	public static final ItemEntry<BlockItem> VERIDIUM = new ItemEntry<>((BlockItem) registerBlock(AllBlockItemIds.VERIDIUM, AllBlocks.VERIDIUM.get()));
	public static final ItemEntry<BlockItem> CUT_VERIDIUM = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_VERIDIUM,
		AllBlocks.CUT_VERIDIUM.get()
	));
	public static final ItemEntry<BlockItem> CUT_VERIDIUM_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_VERIDIUM_STAIRS,
		AllBlocks.CUT_VERIDIUM_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> CUT_VERIDIUM_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_VERIDIUM_SLAB,
		AllBlocks.CUT_VERIDIUM_SLAB.get()
	));
	public static final ItemEntry<BlockItem> CUT_VERIDIUM_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_VERIDIUM_WALL,
		AllBlocks.CUT_VERIDIUM_WALL.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_VERIDIUM = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_VERIDIUM,
		AllBlocks.POLISHED_CUT_VERIDIUM.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_VERIDIUM_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_VERIDIUM_STAIRS,
		AllBlocks.POLISHED_CUT_VERIDIUM_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_VERIDIUM_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_VERIDIUM_SLAB,
		AllBlocks.POLISHED_CUT_VERIDIUM_SLAB.get()
	));
	public static final ItemEntry<BlockItem> POLISHED_CUT_VERIDIUM_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.POLISHED_CUT_VERIDIUM_WALL,
		AllBlocks.POLISHED_CUT_VERIDIUM_WALL.get()
	));
	public static final ItemEntry<BlockItem> CUT_VERIDIUM_BRICKS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_VERIDIUM_BRICKS,
		AllBlocks.CUT_VERIDIUM_BRICKS.get()
	));
	public static final ItemEntry<BlockItem> CUT_VERIDIUM_BRICK_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_VERIDIUM_BRICK_STAIRS,
		AllBlocks.CUT_VERIDIUM_BRICK_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> CUT_VERIDIUM_BRICK_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_VERIDIUM_BRICK_SLAB,
		AllBlocks.CUT_VERIDIUM_BRICK_SLAB.get()
	));
	public static final ItemEntry<BlockItem> CUT_VERIDIUM_BRICK_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.CUT_VERIDIUM_BRICK_WALL,
		AllBlocks.CUT_VERIDIUM_BRICK_WALL.get()
	));
	public static final ItemEntry<BlockItem> SMALL_VERIDIUM_BRICKS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_VERIDIUM_BRICKS,
		AllBlocks.SMALL_VERIDIUM_BRICKS.get()
	));
	public static final ItemEntry<BlockItem> SMALL_VERIDIUM_BRICK_STAIRS = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_VERIDIUM_BRICK_STAIRS,
		AllBlocks.SMALL_VERIDIUM_BRICK_STAIRS.get()
	));
	public static final ItemEntry<BlockItem> SMALL_VERIDIUM_BRICK_SLAB = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_VERIDIUM_BRICK_SLAB,
		AllBlocks.SMALL_VERIDIUM_BRICK_SLAB.get()
	));
	public static final ItemEntry<BlockItem> SMALL_VERIDIUM_BRICK_WALL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.SMALL_VERIDIUM_BRICK_WALL,
		AllBlocks.SMALL_VERIDIUM_BRICK_WALL.get()
	));
	public static final ItemEntry<BlockItem> LAYERED_VERIDIUM = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.LAYERED_VERIDIUM,
		AllBlocks.LAYERED_VERIDIUM.get()
	));
	public static final ItemEntry<BlockItem> VERIDIUM_PILLAR = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.VERIDIUM_PILLAR,
		AllBlocks.VERIDIUM_PILLAR.get()
	));
	public static final ItemEntry<BlockItem> COPYCAT_STEP = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.COPYCAT_STEP,
		AllBlocks.COPYCAT_STEP.get()
	));
	public static final ItemEntry<BlockItem> COPYCAT_PANEL = new ItemEntry<>((BlockItem) registerBlock(
		AllBlockItemIds.COPYCAT_PANEL,
		AllBlocks.COPYCAT_PANEL.get()
	));

	public static final ItemEntry<BucketItem> HONEY_BUCKET = new ItemEntry<>(AllFluidEntries.HONEY.bucket = (BucketItem) registerItem(
		AllItemIds.HONEY_BUCKET,
		AllFluids::honeyBucket,
		new Properties().craftRemainder(Items.BUCKET).stacksTo(1)
	));
	public static final ItemEntry<BucketItem> CHOCOLATE_BUCKET = new ItemEntry<>(AllFluidEntries.CHOCOLATE.bucket = (BucketItem) registerItem(
		AllItemIds.CHOCOLATE_BUCKET,
		AllFluids::chocolateBucket,
		new Properties().craftRemainder(Items.BUCKET).stacksTo(1)
	));

	public static final ItemEntry<VerticalGearboxItem> VERTICAL_GEARBOX = new ItemEntry<>((VerticalGearboxItem) registerItem(
		AllItemIds.VERTICAL_GEARBOX,
		VerticalGearboxItem::new
	));
	public static final ItemEntry<GogglesItem> GOGGLES = new ItemEntry<>((GogglesItem) registerItem(
		AllItemIds.GOGGLES,
		GogglesItem::new,
		new Properties().stacksTo(1)
			.component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.HEAD).build())
	));
	public static final ItemEntry<Item> BRASS_HAND = new ItemEntry<>(registerItem(AllItemIds.BRASS_HAND));
	public static final ItemEntry<Item> ANDESITE_ALLOY = new ItemEntry<>(registerItem(AllItemIds.ANDESITE_ALLOY));
	public static final ItemEntry<WrenchItem> WRENCH = new ItemEntry<>((WrenchItem) registerItem(
		AllItemIds.WRENCH,
		WrenchItem::new,
		new Properties().stacksTo(1)
	));
	public static final ItemEntry<BeltConnectorItem> BELT_CONNECTOR = new ItemEntry<>((BeltConnectorItem) registerItem(
		AllItemIds.BELT_CONNECTOR,
		BeltConnectorItem::new
	));
	public static final ItemEntry<SuperGlueItem> SUPER_GLUE = new ItemEntry<>((SuperGlueItem) registerItem(
		AllItemIds.SUPER_GLUE,
		SuperGlueItem::new,
		new Properties().durability(99)
	));
	public static final ItemEntry<BlazeBurnerBlockItem> EMPTY_BLAZE_BURNER = new ItemEntry<>((BlazeBurnerBlockItem) registerItem(
		AllItemIds.EMPTY_BLAZE_BURNER,
		BlazeBurnerBlockItem::empty
	));
	public static final ItemEntry<BuildersTeaItem> BUILDERS_TEA = new ItemEntry<>((BuildersTeaItem) registerItem(
		AllItemIds.BUILDERS_TEA, BuildersTeaItem::new, new Properties().stacksTo(16).food(
			new Builder().nutrition(1).saturationModifier(0.6F).alwaysEdible().build(),
			Consumable.builder().consumeSeconds(2.1F).animation(ItemUseAnimation.DRINK).sound(SoundEvents.GENERIC_DRINK)
				.hasConsumeParticles(false).onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(
					MobEffects.HASTE,
					3 * 60 * 20,
					0,
					false,
					false
				))).build()
		)
	));
	public static final ItemEntry<Item> BLAZE_CAKE_BASE = new ItemEntry<>(registerItem(AllItemIds.BLAZE_CAKE_BASE));
	public static final ItemEntry<Item> BLAZE_CAKE = new ItemEntry<>(registerItem(
		AllItemIds.BLAZE_CAKE,
		new Item.Properties().cookingFuel(AllFuelTimes.BLAZE_CAKE)
	));
	public static final ItemEntry<Item> CREATIVE_BLAZE_CAKE = new ItemEntry<>(registerItem(
		AllItemIds.CREATIVE_BLAZE_CAKE,
		new Properties().rarity(Rarity.EPIC).cookingFuel(AllFuelTimes.CREATIVE)
	));
	public static final ItemEntry<Item> COPPER_SHEET = new ItemEntry<>(registerItem(AllItemIds.COPPER_SHEET));
	public static final ItemEntry<Item> BRASS_SHEET = new ItemEntry<>(registerItem(AllItemIds.BRASS_SHEET));
	public static final ItemEntry<Item> IRON_SHEET = new ItemEntry<>(registerItem(AllItemIds.IRON_SHEET));
	public static final ItemEntry<Item> GOLDEN_SHEET = new ItemEntry<>(registerItem(AllItemIds.GOLDEN_SHEET));
	public static final ItemEntry<Item> PULP = new ItemEntry<>(registerItem(AllItemIds.PULP));
	public static final ItemEntry<Item> CARDBOARD = new ItemEntry<>(registerItem(
		AllItemIds.CARDBOARD,
		new Properties().cookingFuel(AllFuelTimes.CARDBOARD)
	));
	public static final ItemEntry<Item> BRASS_INGOT = new ItemEntry<>(registerItem(AllItemIds.BRASS_INGOT));
	public static final ItemEntry<Item> WHEAT_FLOUR = new ItemEntry<>(registerItem(AllItemIds.WHEAT_FLOUR));
	public static final ItemEntry<Item> DOUGH = new ItemEntry<>(registerItem(AllItemIds.DOUGH));
	public static final ItemEntry<Item> PROPELLER = new ItemEntry<>(registerItem(AllItemIds.PROPELLER));
	public static final ItemEntry<ChromaticCompoundItem> CHROMATIC_COMPOUND = new ItemEntry<>((ChromaticCompoundItem) registerItem(
		AllItemIds.CHROMATIC_COMPOUND,
		ChromaticCompoundItem::new,
		new Properties().rarity(Rarity.UNCOMMON).stacksTo(16)
	));
	public static final ItemEntry<ShadowSteelItem> SHADOW_STEEL = new ItemEntry<>((ShadowSteelItem) registerItem(
		AllItemIds.SHADOW_STEEL,
		ShadowSteelItem::new,
		new Properties().rarity(Rarity.UNCOMMON)
	));
	public static final ItemEntry<RefinedRadianceItem> REFINED_RADIANCE = new ItemEntry<>((RefinedRadianceItem) registerItem(
		AllItemIds.REFINED_RADIANCE,
		RefinedRadianceItem::new,
		new Properties().rarity(Rarity.UNCOMMON).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
	));
	public static final ItemEntry<Item> ZINC_NUGGET = new ItemEntry<>(registerItem(AllItemIds.ZINC_NUGGET));
	public static final ItemEntry<Item> BRASS_NUGGET = new ItemEntry<>(registerItem(AllItemIds.BRASS_NUGGET));
	public static final ItemEntry<Item> CRUSHED_IRON = new ItemEntry<>(registerItem(AllItemIds.CRUSHED_IRON));
	public static final ItemEntry<Item> CRUSHED_GOLD = new ItemEntry<>(registerItem(AllItemIds.CRUSHED_GOLD));
	public static final ItemEntry<Item> CRUSHED_COPPER = new ItemEntry<>(registerItem(AllItemIds.CRUSHED_COPPER));
	public static final ItemEntry<Item> CRUSHED_ZINC = new ItemEntry<>(registerItem(AllItemIds.CRUSHED_ZINC));
	public static final ItemEntry<ListFilterItem> FILTER = new ItemEntry<>((ListFilterItem) registerItem(AllItemIds.FILTER, FilterItem::regular));
	public static final ItemEntry<AttributeFilterItem> ATTRIBUTE_FILTER = new ItemEntry<>((AttributeFilterItem) registerItem(
		AllItemIds.ATTRIBUTE_FILTER,
		FilterItem::attribute
	));
	public static final ItemEntry<PackageFilterItem> PACKAGE_FILTER = new ItemEntry<>((PackageFilterItem) registerItem(
		AllItemIds.PACKAGE_FILTER,
		FilterItem::address
	));
	public static final ItemEntry<MinecartCouplingItem> MINECART_COUPLING = new ItemEntry<>((MinecartCouplingItem) registerItem(
		AllItemIds.MINECART_COUPLING,
		MinecartCouplingItem::new
	));
	public static final ItemEntry<MinecartContraptionItem> MINECART_CONTRAPTION = new ItemEntry<>((MinecartContraptionItem) registerItem(
		AllItemIds.MINECART_CONTRAPTION,
		MinecartContraptionItem::rideable
	));
	public static final ItemEntry<MinecartContraptionItem> FURNACE_MINECART_CONTRAPTION = new ItemEntry<>((MinecartContraptionItem) registerItem(AllItemIds.FURNACE_MINECART_CONTRAPTION,
		MinecartContraptionItem::furnace
	));
	public static final ItemEntry<MinecartContraptionItem> CHEST_MINECART_CONTRAPTION = new ItemEntry<>((MinecartContraptionItem) registerItem(AllItemIds.CHEST_MINECART_CONTRAPTION,
		MinecartContraptionItem::chest
	));
	public static final ItemEntry<Item> CINDER_FLOUR = new ItemEntry<>(registerItem(AllItemIds.CINDER_FLOUR));
	public static final ItemEntry<Item> BAR_OF_CHOCOLATE = new ItemEntry<>(registerItem(
		AllItemIds.BAR_OF_CHOCOLATE,
		new Properties().food(new Builder().nutrition(6).saturationModifier(0.3F).build())
	));
	public static final ItemEntry<Item> ZINC_INGOT = new ItemEntry<>(registerItem(AllItemIds.ZINC_INGOT));
	public static final ItemEntry<Item> STURDY_SHEET = new ItemEntry<>(registerItem(AllItemIds.STURDY_SHEET));
	public static final ItemEntry<Item> CHOCOLATE_BERRIES = new ItemEntry<>(registerItem(
		AllItemIds.CHOCOLATE_BERRIES,
		new Properties().food(new Builder().nutrition(7).saturationModifier(0.8F).build())
	));
	public static final ItemEntry<Item> HONEYED_APPLE = new ItemEntry<>(registerItem(
		AllItemIds.HONEYED_APPLE,
		new Properties().food(new Builder().nutrition(8).saturationModifier(0.8F).build())
	));
	public static final ItemEntry<Item> SWEET_ROLL = new ItemEntry<>(registerItem(
		AllItemIds.SWEET_ROLL,
		new Properties().food(new Builder().nutrition(6).saturationModifier(0.8F).build())
	));
	public static final ItemEntry<DivingHelmetItem> COPPER_DIVING_HELMET = new ItemEntry<>((DivingHelmetItem) registerItem(
		AllItemIds.COPPER_DIVING_HELMET,
		DivingHelmetItem::new,
		new Properties().durability(ArmorType.HELMET.getDurability(AllArmorMaterials.COPPER.durability()))
			.attributes(DivingHelmetItem.createAttributeModifiers(AllArmorMaterials.COPPER))
			.enchantable(AllArmorMaterials.COPPER.enchantmentValue()).component(
				DataComponents.EQUIPPABLE,
				Equippable.builder(EquipmentSlot.HEAD).setEquipSound(AllArmorMaterials.COPPER.equipSound())
					.setAsset(AllArmorMaterials.COPPER.assetId()).build()
			).repairable(AllArmorMaterials.COPPER.repairIngredient())
	));
	public static final ItemEntry<BacktankItem> COPPER_BACKTANK = new ItemEntry<>((BacktankItem) registerItem(
		AllItemIds.COPPER_BACKTANK,
		BacktankItem::copper,
		AllArmorMaterials.chest(AllArmorMaterials.COPPER)
	));
	public static final ItemEntry<DivingBootsItem> COPPER_DIVING_BOOTS = new ItemEntry<>((DivingBootsItem) registerItem(
		AllItemIds.COPPER_DIVING_BOOTS,
		DivingBootsItem::new,
		new Properties().humanoidArmor(AllArmorMaterials.COPPER, ArmorType.BOOTS)
	));
	public static final ItemEntry<DivingHelmetItem> NETHERITE_DIVING_HELMET = new ItemEntry<>((DivingHelmetItem) registerItem(
		AllItemIds.NETHERITE_DIVING_HELMET,
		DivingHelmetItem::new,
		new Properties().durability(ArmorType.HELMET.getDurability(AllArmorMaterials.NETHERITE.durability()))
			.attributes(DivingHelmetItem.createAttributeModifiers(AllArmorMaterials.NETHERITE))
			.enchantable(AllArmorMaterials.NETHERITE.enchantmentValue()).component(
				DataComponents.EQUIPPABLE,
				Equippable.builder(EquipmentSlot.HEAD).setEquipSound(AllArmorMaterials.NETHERITE.equipSound())
					.setAsset(AllArmorMaterials.NETHERITE.assetId()).build()
			).repairable(AllArmorMaterials.NETHERITE.repairIngredient()).fireResistant()
	));
	public static final ItemEntry<BacktankItem> NETHERITE_BACKTANK = new ItemEntry<>((BacktankItem) registerItem(
		AllItemIds.NETHERITE_BACKTANK,
		BacktankItem::netherite,
		AllArmorMaterials.chest(AllArmorMaterials.NETHERITE).fireResistant()
	));
	public static final ItemEntry<DivingBootsItem> NETHERITE_DIVING_BOOTS = new ItemEntry<>((DivingBootsItem) registerItem(
		AllItemIds.NETHERITE_DIVING_BOOTS,
		DivingBootsItem::new,
		new Properties().humanoidArmor(AllArmorMaterials.NETHERITE, ArmorType.BOOTS).fireResistant()
	));
	public static final ItemEntry<Item> ROSE_QUARTZ = new ItemEntry<>(registerItem(AllItemIds.ROSE_QUARTZ));
	public static final ItemEntry<Item> POLISHED_ROSE_QUARTZ = new ItemEntry<>(registerItem(AllItemIds.POLISHED_ROSE_QUARTZ));
	public static final ItemEntry<SandPaperItem> SAND_PAPER = new ItemEntry<>((SandPaperItem) registerItem(
		AllItemIds.SAND_PAPER,
		SandPaperItem::new,
		new Properties().durability(8).enchantable(1)
			.delayedComponent(DataComponents.BLOCK_TRANSFORMER, context -> context.getOrThrow(BlockTransformers.AXE))
	));
	public static final ItemEntry<SandPaperItem> RED_SAND_PAPER = new ItemEntry<>((SandPaperItem) registerItem(
		AllItemIds.RED_SAND_PAPER,
		SandPaperItem::new,
		new Properties().durability(8).enchantable(1)
			.delayedComponent(DataComponents.BLOCK_TRANSFORMER, context -> context.getOrThrow(BlockTransformers.AXE))
	));
	public static final ItemEntry<Item> PRECISION_MECHANISM = new ItemEntry<>(registerItem(AllItemIds.PRECISION_MECHANISM));
	public static final ItemEntry<Item> POWDERED_OBSIDIAN = new ItemEntry<>(registerItem(AllItemIds.POWDERED_OBSIDIAN));
	public static final ItemEntry<Item> WHISK = new ItemEntry<>(registerItem(AllItemIds.WHISK));
	public static final ItemEntry<Item> CRAFTER_SLOT_COVER = new ItemEntry<>(registerItem(AllItemIds.CRAFTER_SLOT_COVER));
	public static final ItemEntry<Item> ELECTRON_TUBE = new ItemEntry<>(registerItem(AllItemIds.ELECTRON_TUBE));
	public static final ItemEntry<Item> TRANSMITTER = new ItemEntry<>(registerItem(AllItemIds.TRANSMITTER));
	public static final ItemEntry<Item> RAW_ZINC = new ItemEntry<>(registerItem(AllItemIds.RAW_ZINC));
	public static final ItemEntry<SequencedAssemblyItem> INCOMPLETE_PRECISION_MECHANISM = new ItemEntry<>((SequencedAssemblyItem) registerItem(AllItemIds.INCOMPLETE_PRECISION_MECHANISM,
		SequencedAssemblyItem::new,
		new Properties().stacksTo(1)
	));
	public static final ItemEntry<SequencedAssemblyItem> INCOMPLETE_REINFORCED_SHEET = new ItemEntry<>((SequencedAssemblyItem) registerItem(AllItemIds.INCOMPLETE_REINFORCED_SHEET,
		SequencedAssemblyItem::new,
		new Properties().stacksTo(1)
	));
	public static final ItemEntry<SequencedAssemblyItem> INCOMPLETE_TRACK = new ItemEntry<>((SequencedAssemblyItem) registerItem(
		AllItemIds.INCOMPLETE_TRACK,
		SequencedAssemblyItem::new,
		new Properties().stacksTo(1)
	));
	public static final ItemEntry<ExperienceNuggetItem> EXP_NUGGET = new ItemEntry<>((ExperienceNuggetItem) registerItem(
		AllItemIds.EXP_NUGGET,
		ExperienceNuggetItem::new,
		new Properties().rarity(Rarity.UNCOMMON)
	));
	public static final ItemEntry<ScheduleItem> SCHEDULE = new ItemEntry<>((ScheduleItem) registerItem(AllItemIds.SCHEDULE, ScheduleItem::new));
	public static final ItemEntry<PotatoCannonItem> POTATO_CANNON = new ItemEntry<>((PotatoCannonItem) registerItem(
		AllItemIds.POTATO_CANNON,
		PotatoCannonItem::new,
		new Properties().durability(100).enchantable(1)
	));
	public static final ItemEntry<ExtendoGripItem> EXTENDO_GRIP = new ItemEntry<>((ExtendoGripItem) registerItem(
		AllItemIds.EXTENDO_GRIP,
		ExtendoGripItem::new,
		new Properties().rarity(Rarity.UNCOMMON).durability(200).attributes(ExtendoGripItem.rangeModifier)
	));
	public static final ItemEntry<LinkedControllerItem> LINKED_CONTROLLER = new ItemEntry<>((LinkedControllerItem) registerItem(
		AllItemIds.LINKED_CONTROLLER,
		LinkedControllerItem::new,
		new Properties().stacksTo(1)
	));
	public static final ItemEntry<PackageItem> CARDBOARD_PACKAGE_12X12 = new ItemEntry<>((PackageItem) registerItem(
		AllItemIds.CARDBOARD_PACKAGE_12X12,
		PackageItem.styled(AllPackageStyles.CARDBOARD_12X12),
		new Properties().stacksTo(1).overrideDescription("item.create.package")
	));
	public static final ItemEntry<PackageItem> CARDBOARD_PACKAGE_10X12 = new ItemEntry<>((PackageItem) registerItem(
		AllItemIds.CARDBOARD_PACKAGE_10X12,
		PackageItem.styled(AllPackageStyles.CARDBOARD_10X12),
		new Properties().stacksTo(1).overrideDescription("item.create.package")
	));
	public static final ItemEntry<PackageItem> CARDBOARD_PACKAGE_10X8 = new ItemEntry<>((PackageItem) registerItem(
		AllItemIds.CARDBOARD_PACKAGE_10X8,
		PackageItem.styled(AllPackageStyles.CARDBOARD_10X8),
		new Properties().stacksTo(1).overrideDescription("item.create.package")
	));
	public static final ItemEntry<PackageItem> CARDBOARD_PACKAGE_12X10 = new ItemEntry<>((PackageItem) registerItem(
		AllItemIds.CARDBOARD_PACKAGE_12X10,
		PackageItem.styled(AllPackageStyles.CARDBOARD_12X10),
		new Properties().stacksTo(1).overrideDescription("item.create.package")
	));
	public static final ItemEntry<PackageItem> RARE_CREEPER_PACKAGE = new ItemEntry<>((PackageItem) registerItem(
		AllItemIds.RARE_CREEPER_PACKAGE,
		PackageItem.styled(AllPackageStyles.RARE_CREEPER),
		new Properties().stacksTo(1).overrideDescription("item.create.rare_package")
	));
	public static final ItemEntry<PackageItem> RARE_DARCY_PACKAGE = new ItemEntry<>((PackageItem) registerItem(
		AllItemIds.RARE_DARCY_PACKAGE,
		PackageItem.styled(AllPackageStyles.RARE_DARCY),
		new Properties().stacksTo(1).overrideDescription("item.create.rare_package")
	));
	public static final ItemEntry<PackageItem> RARE_EVAN_PACKAGE = new ItemEntry<>((PackageItem) registerItem(
		AllItemIds.RARE_EVAN_PACKAGE,
		PackageItem.styled(AllPackageStyles.RARE_EVAN),
		new Properties().stacksTo(1).overrideDescription("item.create.rare_package")
	));
	public static final ItemEntry<PackageItem> RARE_JINX_PACKAGE = new ItemEntry<>((PackageItem) registerItem(
		AllItemIds.RARE_JINX_PACKAGE,
		PackageItem.styled(AllPackageStyles.RARE_JINX),
		new Properties().stacksTo(1).overrideDescription("item.create.rare_package")
	));
	public static final ItemEntry<PackageItem> RARE_KRYPPERS_PACKAGE = new ItemEntry<>((PackageItem) registerItem(
		AllItemIds.RARE_KRYPPERS_PACKAGE,
		PackageItem.styled(AllPackageStyles.RARE_KRYPPERS),
		new Properties().stacksTo(1).overrideDescription("item.create.rare_package")
	));
	public static final ItemEntry<PackageItem> RARE_SIMI_PACKAGE = new ItemEntry<>((PackageItem) registerItem(
		AllItemIds.RARE_SIMI_PACKAGE,
		PackageItem.styled(AllPackageStyles.RARE_SIMI),
		new Properties().stacksTo(1).overrideDescription("item.create.rare_package")
	));
	public static final ItemEntry<PackageItem> RARE_STARLOTTE_PACKAGE = new ItemEntry<>((PackageItem) registerItem(
		AllItemIds.RARE_STARLOTTE_PACKAGE,
		PackageItem.styled(AllPackageStyles.RARE_STARLOTTE),
		new Properties().stacksTo(1).overrideDescription("item.create.rare_package")
	));
	public static final ItemEntry<PackageItem> RARE_THUNDER_PACKAGE = new ItemEntry<>((PackageItem) registerItem(
		AllItemIds.RARE_THUNDER_PACKAGE,
		PackageItem.styled(AllPackageStyles.RARE_THUNDER),
		new Properties().stacksTo(1).overrideDescription("item.create.rare_package")
	));
	public static final ItemEntry<PackageItem> RARE_UP_PACKAGE = new ItemEntry<>((PackageItem) registerItem(
		AllItemIds.RARE_UP_PACKAGE,
		PackageItem.styled(AllPackageStyles.RARE_UP),
		new Properties().stacksTo(1).overrideDescription("item.create.rare_package")
	));
	public static final ItemEntry<PackageItem> RARE_VECTOR_PACKAGE = new ItemEntry<>((PackageItem) registerItem(
		AllItemIds.RARE_VECTOR_PACKAGE,
		PackageItem.styled(AllPackageStyles.RARE_VECTOR),
		new Properties().stacksTo(1).overrideDescription("item.create.rare_package")
	));
	public static final ItemEntry<ShoppingListItem> SHOPPING_LIST = new ItemEntry<>((ShoppingListItem) registerItem(
		AllItemIds.SHOPPING_LIST,
		ShoppingListItem::new,
		new Properties().stacksTo(1)
	));
	public static final ItemEntry<CardboardArmorItem> CARDBOARD_HELMET = new ItemEntry<>((CardboardArmorItem) registerItem(
		AllItemIds.CARDBOARD_HELMET,
		CardboardArmorItem::new,
		new Properties().cookingFuel(AllFuelTimes.CARDBOARD)
			.durability(ArmorType.HELMET.getDurability(AllArmorMaterials.CARDBOARD.durability()))
			.attributes(AllArmorMaterials.CARDBOARD.createAttributes(ArmorType.HELMET))
			.enchantable(AllArmorMaterials.CARDBOARD.enchantmentValue()).component(
				DataComponents.EQUIPPABLE,
				Equippable.builder(ArmorType.HELMET.getSlot()).setEquipSound(AllArmorMaterials.CARDBOARD.equipSound())
					.setAsset(AllArmorMaterials.CARDBOARD.assetId())
					.setCameraOverlay(Identifier.fromNamespaceAndPath(Create.ID, "misc/package_blur")).build()
			).repairable(AllArmorMaterials.CARDBOARD.repairIngredient())
	));
	public static final ItemEntry<CardboardArmorItem> CARDBOARD_CHESTPLATE = new ItemEntry<>((CardboardArmorItem) registerItem(
		AllItemIds.CARDBOARD_CHESTPLATE,
		CardboardArmorItem::new,
		new Properties().cookingFuel(AllFuelTimes.CARDBOARD)
			.humanoidArmor(AllArmorMaterials.CARDBOARD, ArmorType.CHESTPLATE)
	));
	public static final ItemEntry<CardboardArmorItem> CARDBOARD_LEGGINGS = new ItemEntry<>((CardboardArmorItem) registerItem(
		AllItemIds.CARDBOARD_LEGGINGS,
		CardboardArmorItem::new,
		new Properties().cookingFuel(AllFuelTimes.CARDBOARD)
			.humanoidArmor(AllArmorMaterials.CARDBOARD, ArmorType.LEGGINGS)
	));
	public static final ItemEntry<CardboardArmorItem> CARDBOARD_BOOTS = new ItemEntry<>((CardboardArmorItem) registerItem(
		AllItemIds.CARDBOARD_BOOTS,
		CardboardArmorItem::new,
		new Properties().cookingFuel(AllFuelTimes.CARDBOARD).humanoidArmor(AllArmorMaterials.CARDBOARD, ArmorType.BOOTS)
	));
	@SuppressWarnings("deprecation")
	public static final ItemEntry<CardboardSwordItem> CARDBOARD_SWORD = new ItemEntry<>((CardboardSwordItem) registerItem(
		AllItemIds.CARDBOARD_SWORD,
		CardboardSwordItem::new,
		new Properties().cookingFuel(AllFuelTimes.CARDBOARD).durability(AllToolMaterials.CARDBOARD.durability())
			.component(DataComponents.UNBREAKABLE, Unit.INSTANCE)
			.component(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT.withHidden(DataComponents.UNBREAKABLE, true))
			.repairable(AllToolMaterials.CARDBOARD.repairItems())
			.enchantable(AllToolMaterials.CARDBOARD.enchantmentValue()).component(
				DataComponents.TOOL, new Tool(
					List.of(
						Rule.minesAndDrops(HolderSet.direct(Blocks.COBWEB.builtInRegistryHolder()), 15.0F),
						Rule.overrideSpeed(
							BuiltInRegistries.acquireBootstrapRegistrationLookup(BuiltInRegistries.BLOCK)
								.getOrThrow(BlockTags.SWORD_INSTANTLY_MINES), Float.MAX_VALUE
						),
						Rule.overrideSpeed(
							BuiltInRegistries.acquireBootstrapRegistrationLookup(BuiltInRegistries.BLOCK)
								.getOrThrow(BlockTags.SWORD_EFFICIENT), 1.5F
						)
					), 1.0F, 2, false
				)
			).attributes(ItemAttributeModifiers.builder().add(
				Attributes.ATTACK_DAMAGE,
				new AttributeModifier(
					Item.BASE_ATTACK_DAMAGE_ID,
					3.0F + AllToolMaterials.CARDBOARD.attackDamageBonus(),
					Operation.ADD_VALUE
				),
				EquipmentSlotGroup.MAINHAND
			).add(
				Attributes.ATTACK_SPEED,
				new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, 1.0F, Operation.ADD_VALUE),
				EquipmentSlotGroup.MAINHAND
			).add(Attributes.ATTACK_KNOCKBACK, CardboardSwordItem.KNOCKBACK_MODIFIER, EquipmentSlotGroup.MAINHAND).build())
			.component(DataComponents.WEAPON, new Weapon(1))
	));
	public static final ItemEntry<BlueprintItem> CRAFTING_BLUEPRINT = new ItemEntry<>((BlueprintItem) registerItem(
		AllItemIds.CRAFTING_BLUEPRINT,
		BlueprintItem::new
	));
	public static final ItemEntry<TreeFertilizerItem> TREE_FERTILIZER = new ItemEntry<>((TreeFertilizerItem) registerItem(
		AllItemIds.TREE_FERTILIZER,
		TreeFertilizerItem::new
	));
	public static final ItemEntry<SymmetryWandItem> WAND_OF_SYMMETRY = new ItemEntry<>((SymmetryWandItem) registerItem(
		AllItemIds.WAND_OF_SYMMETRY,
		SymmetryWandItem::new,
		new Properties().stacksTo(1).rarity(Rarity.UNCOMMON)
	));
	public static final ItemEntry<Item> EMPTY_SCHEMATIC = new ItemEntry<>(registerItem(AllItemIds.EMPTY_SCHEMATIC, new Properties().stacksTo(1)));
	public static final ItemEntry<SchematicAndQuillItem> SCHEMATIC_AND_QUILL = new ItemEntry<>((SchematicAndQuillItem) registerItem(
		AllItemIds.SCHEMATIC_AND_QUILL,
		SchematicAndQuillItem::new,
		new Properties().stacksTo(1)
	));
	public static final ItemEntry<SchematicItem> SCHEMATIC = new ItemEntry<>((SchematicItem) registerItem(
		AllItemIds.SCHEMATIC,
		SchematicItem::new,
		new Properties().stacksTo(1)
	));
	public static final ItemEntry<WorldshaperItem> WORLDSHAPER = new ItemEntry<>((WorldshaperItem) registerItem(
		AllItemIds.WORLDSHAPER,
		WorldshaperItem::new,
		new Properties().stacksTo(1).rarity(Rarity.EPIC)
	));
	public static final ItemEntry<TagDependentIngredientItem> CRUSHED_RAW_OSMIUM = new ItemEntry<>((TagDependentIngredientItem) registerItem(AllItemIds.CRUSHED_RAW_OSMIUM,
		TagDependentIngredientItem.tag("ores/osmium")
	));
	public static final ItemEntry<TagDependentIngredientItem> CRUSHED_RAW_PLATINUM = new ItemEntry<>((TagDependentIngredientItem) registerItem(AllItemIds.CRUSHED_RAW_PLATINUM,
		TagDependentIngredientItem.tag("ores/platinum")
	));
	public static final ItemEntry<TagDependentIngredientItem> CRUSHED_RAW_SILVER = new ItemEntry<>((TagDependentIngredientItem) registerItem(AllItemIds.CRUSHED_RAW_SILVER,
		TagDependentIngredientItem.tag("ores/silver")
	));
	public static final ItemEntry<TagDependentIngredientItem> CRUSHED_RAW_TIN = new ItemEntry<>((TagDependentIngredientItem) registerItem(AllItemIds.CRUSHED_RAW_TIN,
		TagDependentIngredientItem.tag("ores/tin")
	));
	public static final ItemEntry<TagDependentIngredientItem> CRUSHED_RAW_LEAD = new ItemEntry<>((TagDependentIngredientItem) registerItem(AllItemIds.CRUSHED_RAW_LEAD,
		TagDependentIngredientItem.tag("ores/lead")
	));
	public static final ItemEntry<TagDependentIngredientItem> CRUSHED_RAW_QUICKSILVER = new ItemEntry<>((TagDependentIngredientItem) registerItem(AllItemIds.CRUSHED_RAW_QUICKSILVER,
		TagDependentIngredientItem.tag("ores/quicksilver")
	));
	public static final ItemEntry<TagDependentIngredientItem> CRUSHED_RAW_ALUMINUM = new ItemEntry<>((TagDependentIngredientItem) registerItem(AllItemIds.CRUSHED_RAW_ALUMINUM,
		TagDependentIngredientItem.tag("ores/aluminum")
	));
	public static final ItemEntry<TagDependentIngredientItem> CRUSHED_RAW_URANIUM = new ItemEntry<>((TagDependentIngredientItem) registerItem(AllItemIds.CRUSHED_RAW_URANIUM,
		TagDependentIngredientItem.tag("ores/uranium")
	));
	public static final ItemEntry<TagDependentIngredientItem> CRUSHED_RAW_NICKEL = new ItemEntry<>((TagDependentIngredientItem) registerItem(AllItemIds.CRUSHED_RAW_NICKEL,
		TagDependentIngredientItem.tag("ores/nickel")
	));

	public static Item registerBlockIgnoreColor(BlockItemId id, Block block, DyeColor dyeColor) {
		return registerBlock(id, block);
	}

	public static TriFunction<BlockItemId, Block, DyeColor, Item> registerBlockIgnoreColor(BiFunction<Block, Properties, Item> factory) {
		return (id, block, _) -> registerBlock(id, block, factory);
	}

	public static void init() {
	}
}
