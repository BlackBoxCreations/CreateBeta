package com.simibubi.create.compat.rei;

import java.util.Objects;

import com.simibubi.create.AllFluids;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.Create;
import com.simibubi.create.compat.rei.display.AutoCompactingDisplay;
import com.simibubi.create.compat.rei.display.AutoMixingDisplay;
import com.simibubi.create.compat.rei.display.BlockCuttingDisplay;
import com.simibubi.create.compat.rei.display.CompactingDisplay;
import com.simibubi.create.compat.rei.display.CrushingDisplay;
import com.simibubi.create.compat.rei.display.DeployingDisplay;
import com.simibubi.create.compat.rei.display.DrainingDisplay;
import com.simibubi.create.compat.rei.display.FanBlastingDisplay;
import com.simibubi.create.compat.rei.display.FanHauntingDisplay;
import com.simibubi.create.compat.rei.display.FanSmokingDisplay;
import com.simibubi.create.compat.rei.display.FanWashingDisplay;
import com.simibubi.create.compat.rei.display.ManualApplicationDisplay;
import com.simibubi.create.compat.rei.display.MechanicalCraftingDisplay;
import com.simibubi.create.compat.rei.display.MillingDisplay;
import com.simibubi.create.compat.rei.display.MixingDisplay;
import com.simibubi.create.compat.rei.display.PotionDisplay;
import com.simibubi.create.compat.rei.display.PressingDisplay;
import com.simibubi.create.compat.rei.display.SandpaperPolishingDisplay;
import com.simibubi.create.compat.rei.display.SawingDisplay;
import com.simibubi.create.compat.rei.display.SequencedAssemblyDisplay;
import com.simibubi.create.compat.rei.display.SpoutFillingDisplay;
import com.simibubi.create.content.equipment.sandPaper.SandPaperPolishingRecipe;
import com.simibubi.create.content.fluids.transfer.EmptyingRecipe;
import com.simibubi.create.content.fluids.transfer.FillingRecipe;
import com.simibubi.create.content.kinetics.crafter.MechanicalCraftingRecipe;
import com.simibubi.create.content.kinetics.crusher.CrushingRecipe;
import com.simibubi.create.content.kinetics.deployer.ItemApplicationRecipe;
import com.simibubi.create.content.kinetics.deployer.ManualApplicationRecipe;
import com.simibubi.create.content.kinetics.fan.processing.HauntingRecipe;
import com.simibubi.create.content.kinetics.fan.processing.SplashingRecipe;
import com.simibubi.create.content.kinetics.millstone.MillingRecipe;
import com.simibubi.create.content.kinetics.mixer.CompactingRecipe;
import com.simibubi.create.content.kinetics.mixer.MixingRecipe;
import com.simibubi.create.content.kinetics.mixer.PotionRecipe;
import com.simibubi.create.content.kinetics.press.PressingRecipe;
import com.simibubi.create.content.kinetics.saw.CuttingRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;

import dev.architectury.utils.GameInstance;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.DisplaySerializerRegistry;
import me.shedaniel.rei.api.common.entry.comparison.FluidComparatorRegistry;
import me.shedaniel.rei.api.common.plugins.REICommonPlugin;
import me.shedaniel.rei.api.common.registry.display.ServerDisplayRegistry;
import me.shedaniel.rei.plugin.common.displays.crafting.CraftingDisplay;
import net.minecraft.world.item.crafting.BlastingRecipe;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.crafting.SmokingRecipe;


public class ReiCommonPlugin implements REICommonPlugin {
	public static final CategoryIdentifier<CraftingDisplay> AUTOMATIC_PACKING = CategoryIdentifier.of(
		Create.ID,
		"automatic_packing"
	);
	public static final CategoryIdentifier<CompactingDisplay> PACKING = CategoryIdentifier.of(Create.ID, "packing");
	public static final CategoryIdentifier<PressingDisplay> PRESSING = CategoryIdentifier.of(Create.ID, "pressing");
	public static final CategoryIdentifier<CraftingDisplay> AUTOMATIC_SHAPELESS = CategoryIdentifier.of(
		Create.ID,
		"automatic_shapeless"
	);
	public static final CategoryIdentifier<MixingDisplay> MIXING = CategoryIdentifier.of(Create.ID, "mixing");
	public static final CategoryIdentifier<MillingDisplay> MILLING = CategoryIdentifier.of(Create.ID, "milling");
	public static final CategoryIdentifier<SawingDisplay> SAWING = CategoryIdentifier.of(Create.ID, "sawing");
	public static final CategoryIdentifier<CrushingDisplay> CRUSHING = CategoryIdentifier.of(Create.ID, "crushing");
	public static final CategoryIdentifier<ManualApplicationDisplay> ITEM_APPLICATION = CategoryIdentifier.of(
		Create.ID,
		"item_application"
	);
	public static final CategoryIdentifier<DeployingDisplay> DEPLOYING = CategoryIdentifier.of(Create.ID, "deploying");
	public static final CategoryIdentifier<DrainingDisplay> DRAINING = CategoryIdentifier.of(Create.ID, "draining");
	public static final CategoryIdentifier<MechanicalCraftingDisplay> MECHANICAL_CRAFTING = CategoryIdentifier.of(
		Create.ID,
		"mechanical_crafting"
	);
	public static final CategoryIdentifier<SpoutFillingDisplay> SPOUT_FILLING = CategoryIdentifier.of(
		Create.ID,
		"spout_filling"
	);
	public static final CategoryIdentifier<SandpaperPolishingDisplay> SANDPAPER_POLISHING = CategoryIdentifier.of(
		Create.ID,
		"sandpaper_polishing"
	);
	public static final CategoryIdentifier<SequencedAssemblyDisplay> SEQUENCED_ASSEMBLY = CategoryIdentifier.of(
		Create.ID,
		"sequenced_assembly"
	);
	public static final CategoryIdentifier<BlockCuttingDisplay> BLOCK_CUTTING = CategoryIdentifier.of(
		Create.ID,
		"block_cutting"
	);
	public static final CategoryIdentifier<FanBlastingDisplay> FAN_BLASTING = CategoryIdentifier.of(
		Create.ID,
		"fan_blasting"
	);
	public static final CategoryIdentifier<FanHauntingDisplay> FAN_HAUNTING = CategoryIdentifier.of(
		Create.ID,
		"fan_haunting"
	);
	public static final CategoryIdentifier<FanSmokingDisplay> FAN_SMOKING = CategoryIdentifier.of(
		Create.ID,
		"fan_smoking"
	);
	public static final CategoryIdentifier<FanWashingDisplay> FAN_WASHING = CategoryIdentifier.of(
		Create.ID,
		"fan_washing"
	);
	public static final CategoryIdentifier<PotionDisplay> AUTOMATIC_BREWING = CategoryIdentifier.of(
		Create.ID,
		"automatic_brewing"
	);

	@Override
	public void registerDisplays(ServerDisplayRegistry registry) {
		registry.beginRecipeFiller(CraftingRecipe.class).fill(AutoCompactingDisplay::of);
		registry.beginRecipeFiller(CompactingRecipe.class).filterType(AllRecipeTypes.COMPACTING)
			.fill(CompactingDisplay::new);
		registry.beginRecipeFiller(PressingRecipe.class).filterType(AllRecipeTypes.PRESSING).fill(PressingDisplay::new);
		registry.beginRecipeFiller(ShapelessRecipe.class).fill(AutoMixingDisplay::of);
		registry.beginRecipeFiller(MixingRecipe.class).fill(MixingDisplay::new);
		registry.beginRecipeFiller(MillingRecipe.class).fill(MillingDisplay::new);
		registry.beginRecipeFiller(CuttingRecipe.class).fill(SawingDisplay::new);
		registry.beginRecipeFiller(CrushingRecipe.class).fill(CrushingDisplay::of);
		registry.beginRecipeFiller(MillingRecipe.class).fill(CrushingDisplay::of);
		registry.beginRecipeFiller(ManualApplicationRecipe.class).fill(ManualApplicationDisplay::new);
		registry.beginRecipeFiller(ItemApplicationRecipe.class).fill(DeployingDisplay::of);
		registry.beginRecipeFiller(SandPaperPolishingRecipe.class).fill(DeployingDisplay::of);
		registry.beginRecipeFiller(EmptyingRecipe.class).fill(DrainingDisplay::new);
		registry.beginRecipeFiller(MechanicalCraftingRecipe.class).fill(MechanicalCraftingDisplay::new);
		registry.beginRecipeFiller(FillingRecipe.class).fill(SpoutFillingDisplay::new);
		registry.beginRecipeFiller(SandPaperPolishingRecipe.class).fill(SandpaperPolishingDisplay::new);
		registry.beginRecipeFiller(SequencedAssemblyRecipe.class).fill(SequencedAssemblyDisplay::new);
		registry.beginRecipeFiller(BlastingRecipe.class).fill(FanBlastingDisplay::of);
		registry.beginRecipeFiller(SmeltingRecipe.class).fill(FanBlastingDisplay::of);
		registry.beginRecipeFiller(HauntingRecipe.class).fill(FanHauntingDisplay::new);
		registry.beginRecipeFiller(SmokingRecipe.class).fill(FanSmokingDisplay::of);
		registry.beginRecipeFiller(SplashingRecipe.class).fill(FanWashingDisplay::new);
		registry.beginRecipeFiller(PotionRecipe.class).fill(PotionDisplay::new);
		if (GameInstance.getServer() != null) {
			BlockCuttingDisplay.register(registry);
		}
	}

	@Override
	public void registerDisplaySerializer(DisplaySerializerRegistry registry) {
		registry.register(
			AUTOMATIC_PACKING.getIdentifier().withSuffix("/default/shapeless"),
			AutoCompactingDisplay.ShapelessDisplay.SERIALIZER
		);
		registry.register(
			AUTOMATIC_PACKING.getIdentifier().withSuffix("/default/shaped"),
			AutoCompactingDisplay.ShapedDisplay.SERIALIZER
		);
		registry.register(
			AUTOMATIC_PACKING.getIdentifier().withSuffix("/client/shaped"),
			AutoCompactingDisplay.CraftingDisplayShaped.SERIALIZER
		);
		registry.register(
			AUTOMATIC_PACKING.getIdentifier().withSuffix("/client/shapeless"),
			AutoCompactingDisplay.CraftingDisplayShapeless.SERIALIZER
		);
		registry.register(PACKING.getIdentifier(), CompactingDisplay.SERIALIZER);
		registry.register(PRESSING.getIdentifier(), PressingDisplay.SERIALIZER);
		registry.register(
			AUTOMATIC_SHAPELESS.getIdentifier().withSuffix("/default/shapeless"),
			AutoMixingDisplay.ShapelessDisplay.SERIALIZER
		);
		registry.register(
			AUTOMATIC_SHAPELESS.getIdentifier().withSuffix("/client/shapeless"),
			AutoMixingDisplay.CraftingDisplayShapeless.SERIALIZER
		);
		registry.register(MIXING.getIdentifier(), MixingDisplay.SERIALIZER);
		registry.register(MILLING.getIdentifier(), MillingDisplay.SERIALIZER);
		registry.register(SAWING.getIdentifier(), SawingDisplay.SERIALIZER);
		registry.register(CRUSHING.getIdentifier(), CrushingDisplay.SERIALIZER);
		registry.register(ITEM_APPLICATION.getIdentifier(), ManualApplicationDisplay.SERIALIZER);
		registry.register(DEPLOYING.getIdentifier(), DeployingDisplay.SERIALIZER);
		registry.register(DRAINING.getIdentifier(), DrainingDisplay.SERIALIZER);
		registry.register(MECHANICAL_CRAFTING.getIdentifier(), MechanicalCraftingDisplay.SERIALIZER);
		registry.register(SPOUT_FILLING.getIdentifier(), SpoutFillingDisplay.SERIALIZER);
		registry.register(SANDPAPER_POLISHING.getIdentifier(), SandpaperPolishingDisplay.SERIALIZER);
		registry.register(SEQUENCED_ASSEMBLY.getIdentifier(), SequencedAssemblyDisplay.SERIALIZER);
		registry.register(BLOCK_CUTTING.getIdentifier(), BlockCuttingDisplay.SERIALIZER);
		registry.register(FAN_BLASTING.getIdentifier(), FanBlastingDisplay.SERIALIZER);
		registry.register(FAN_HAUNTING.getIdentifier(), FanHauntingDisplay.SERIALIZER);
		registry.register(FAN_SMOKING.getIdentifier(), FanSmokingDisplay.SERIALIZER);
		registry.register(FAN_WASHING.getIdentifier(), FanWashingDisplay.SERIALIZER);
		registry.register(AUTOMATIC_BREWING.getIdentifier(), PotionDisplay.SERIALIZER);
	}

	@Override
	public void registerFluidComparators(FluidComparatorRegistry registry) {
		registry.register((context, stack) -> Objects.hash(stack.getFluid(), stack.getComponents()), AllFluids.POTION);
	}
}
