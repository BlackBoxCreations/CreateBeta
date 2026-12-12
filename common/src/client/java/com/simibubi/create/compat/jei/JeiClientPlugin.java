package com.simibubi.create.compat.jei;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import com.simibubi.create.AllFluids;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllTags.AllItemTags;
import com.simibubi.create.Create;
import com.simibubi.create.CreateClient;
import com.simibubi.create.compat.jei.category.AutoCompactingCategory;
import com.simibubi.create.compat.jei.category.AutoMixingCategory;
import com.simibubi.create.compat.jei.category.AutoShapedCategory;
import com.simibubi.create.compat.jei.category.BlockCuttingCategory;
import com.simibubi.create.compat.jei.category.CompactingCategory;
import com.simibubi.create.compat.jei.category.CrushingCategory;
import com.simibubi.create.compat.jei.category.DeployingCategory;
import com.simibubi.create.compat.jei.category.DrainingCategory;
import com.simibubi.create.compat.jei.category.FanBlastingCategory;
import com.simibubi.create.compat.jei.category.FanHauntingCategory;
import com.simibubi.create.compat.jei.category.FanSmokingCategory;
import com.simibubi.create.compat.jei.category.FanWashingCategory;
import com.simibubi.create.compat.jei.category.ManualApplicationCategory;
import com.simibubi.create.compat.jei.category.MechanicalCraftingCategory;
import com.simibubi.create.compat.jei.category.MillingCategory;
import com.simibubi.create.compat.jei.category.MixingCategory;
import com.simibubi.create.compat.jei.category.MysteriousItemConversionCategory;
import com.simibubi.create.compat.jei.category.PotionCategory;
import com.simibubi.create.compat.jei.category.PressingCategory;
import com.simibubi.create.compat.jei.category.SandpaperPolishingCategory;
import com.simibubi.create.compat.jei.category.SawingCategory;
import com.simibubi.create.compat.jei.category.SequencedAssemblyCategory;
import com.simibubi.create.compat.jei.category.SpoutFillingCategory;
import com.simibubi.create.compat.jei.display.BlockCuttingDisplay;
import com.simibubi.create.compat.jei.display.MysteriousItemConversionDisplay;
import com.simibubi.create.content.equipment.blueprint.BlueprintScreen;
import com.simibubi.create.content.equipment.sandPaper.SandPaperPolishingRecipe;
import com.simibubi.create.content.fluids.transfer.EmptyingRecipe;
import com.simibubi.create.content.fluids.transfer.FillingRecipe;
import com.simibubi.create.content.kinetics.crafter.MechanicalCraftingRecipe;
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
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelSetItemScreen;
import com.simibubi.create.content.logistics.filter.AbstractFilterScreen;
import com.simibubi.create.content.logistics.redstoneRequester.RedstoneRequesterScreen;
import com.simibubi.create.content.logistics.stockTicker.StockKeeperRequestScreen;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import com.simibubi.create.content.redstone.link.controller.LinkedControllerScreen;
import com.simibubi.create.content.trains.schedule.ScheduleScreen;
import com.simibubi.create.foundation.gui.menu.AbstractSimiContainerScreen;
import com.simibubi.create.foundation.recipe.CreateSingleStackRollableRecipe;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.helpers.IPlatformFluidHelper;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.api.runtime.IJeiRuntime;
import mezz.jei.common.Internal;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.CraftingRecipe.CraftingBookInfo;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.item.crafting.SingleItemRecipe;
import net.minecraft.world.item.crafting.SmokingRecipe;


@JeiPlugin
public class JeiClientPlugin implements IModPlugin {
	public static final Identifier ID = CreateClient.asResource("jei_plugin");
	public static final IRecipeType<RecipeHolder<CraftingRecipe>> AUTOMATIC_PACKING = createRecipeHolderType(
		"automatic_packing");
	public static final IRecipeType<RecipeHolder<CompactingRecipe>> PACKING = createRecipeHolderType("packing");
	public static final IRecipeType<RecipeHolder<PressingRecipe>> PRESSING = createRecipeHolderType("pressing");
	public static final IRecipeType<RecipeHolder<ShapelessRecipe>> AUTOMATIC_SHAPELESS = createRecipeHolderType(
		"automatic_shapeless");
	public static final IRecipeType<RecipeHolder<MixingRecipe>> MIXING = createRecipeHolderType("mixing");
	public static final IRecipeType<RecipeHolder<MillingRecipe>> MILLING = createRecipeHolderType("milling");
	public static final IRecipeType<RecipeHolder<CuttingRecipe>> SAWING = createRecipeHolderType("sawing");
	public static final IRecipeType<RecipeHolder<? extends CreateSingleStackRollableRecipe>> CRUSHING = createRecipeHolderType(
		"crushing");
	public static final IRecipeType<RecipeHolder<ManualApplicationRecipe>> ITEM_APPLICATION = createRecipeHolderType(
		"item_application");
	public static final IRecipeType<RecipeHolder<? extends ItemApplicationRecipe>> DEPLOYING = createRecipeHolderType(
		"deploying");
	public static final IRecipeType<RecipeHolder<EmptyingRecipe>> DRAINING = createRecipeHolderType("draining");
	public static final IRecipeType<RecipeHolder<MechanicalCraftingRecipe>> MECHANICAL_CRAFTING = createRecipeHolderType(
		"mechanical_crafting");
	public static final IRecipeType<RecipeHolder<CraftingRecipe>> AUTOMATIC_SHAPED = createRecipeHolderType(
		"automatic_shaped");
	public static final IRecipeType<RecipeHolder<FillingRecipe>> SPOUT_FILLING = createRecipeHolderType("spout_filling");
	public static final IRecipeType<RecipeHolder<SandPaperPolishingRecipe>> SANDPAPER_POLISHING = createRecipeHolderType(
		"sandpaper_polishing");
	public static final IRecipeType<RecipeHolder<SequencedAssemblyRecipe>> SEQUENCED_ASSEMBLY = createRecipeHolderType(
		"sequenced_assembly");
	public static final IRecipeType<RecipeHolder<? extends SingleItemRecipe>> FAN_BLASTING = createRecipeHolderType(
		"fan_blasting");
	public static final IRecipeType<RecipeHolder<HauntingRecipe>> FAN_HAUNTING = createRecipeHolderType("fan_haunting");
	public static final IRecipeType<RecipeHolder<SmokingRecipe>> FAN_SMOKING = createRecipeHolderType("fan_smoking");
	public static final IRecipeType<RecipeHolder<SplashingRecipe>> FAN_WASHING = createRecipeHolderType("fan_washing");
	public static final IRecipeType<RecipeHolder<PotionRecipe>> AUTOMATIC_BREWING = createRecipeHolderType(
		"automatic_brewing");
	public static final IRecipeType<MysteriousItemConversionDisplay> MYSTERY_CONVERSION = IRecipeType.create(
		Create.ID,
		"mystery_conversion",
		MysteriousItemConversionDisplay.class
	);
	public static final IRecipeType<BlockCuttingDisplay> BLOCK_CUTTING = IRecipeType.create(
		Create.ID,
		"block_cutting",
		BlockCuttingDisplay.class
	);

	@SuppressWarnings("unchecked")
	public static <T> IRecipeType<T> createRecipeHolderType(String path) {
		Identifier uid = Identifier.fromNamespaceAndPath(Create.ID, path);
		return (IRecipeType<T>) IRecipeType.create(uid, RecipeHolder.class);
	}

	@Override
	public Identifier getPluginUid() {
		return ID;
	}

	@Override
	public void registerCategories(IRecipeCategoryRegistration registration) {
		registration.addRecipeCategories(
			new AutoCompactingCategory(),
			new CompactingCategory(),
			new PressingCategory(),
			new AutoMixingCategory(),
			new MixingCategory(),
			new MillingCategory(),
			new SawingCategory(),
			new CrushingCategory(),
			new MysteriousItemConversionCategory(),
			new ManualApplicationCategory(),
			new DeployingCategory(),
			new DrainingCategory(),
			new AutoShapedCategory(),
			new MechanicalCraftingCategory(),
			new SpoutFillingCategory(),
			new SandpaperPolishingCategory(),
			new SequencedAssemblyCategory(),
			new FanBlastingCategory(),
			new FanHauntingCategory(),
			new FanSmokingCategory(),
			new FanWashingCategory(),
			new PotionCategory(),
			new BlockCuttingCategory()
		);
	}

	@Override
	public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
		registration.addCraftingStation(AUTOMATIC_PACKING, AllItems.MECHANICAL_PRESS.get(), AllItems.BASIN.get());
		registration.addCraftingStation(PACKING, AllItems.MECHANICAL_PRESS.get(), AllItems.BASIN.get());
		registration.addCraftingStation(PRESSING, AllItems.MECHANICAL_PRESS.get());
		registration.addCraftingStation(AUTOMATIC_SHAPELESS, AllItems.MECHANICAL_MIXER.get(), AllItems.BASIN.get());
		registration.addCraftingStation(MIXING, AllItems.MECHANICAL_MIXER.get(), AllItems.BASIN.get());
		registration.addCraftingStation(MILLING, AllItems.MILLSTONE.get());
		registration.addCraftingStation(SAWING, AllItems.MECHANICAL_SAW.get());
		registration.addCraftingStation(CRUSHING, AllItems.CRUSHING_WHEEL.get());
		registration.addCraftingStation(DEPLOYING, AllItems.DEPLOYER.get(), AllItems.DEPOT.get(), AllItems.BELT_CONNECTOR.get());
		registration.addCraftingStation(DRAINING, AllItems.ITEM_DRAIN.get());
		registration.addCraftingStation(AUTOMATIC_SHAPED, AllItems.MECHANICAL_CRAFTER.get());
		registration.addCraftingStation(MECHANICAL_CRAFTING, AllItems.MECHANICAL_CRAFTER.get());
		registration.addCraftingStation(SPOUT_FILLING, AllItems.SPOUT.get());
		registration.addCraftingStation(SANDPAPER_POLISHING, AllItems.SAND_PAPER.get(), AllItems.RED_SAND_PAPER.get());
		registration.addCraftingStation(FAN_BLASTING, AllItems.ENCASED_FAN.get());
		registration.addCraftingStation(FAN_HAUNTING, AllItems.ENCASED_FAN.get());
		registration.addCraftingStation(FAN_SMOKING, AllItems.ENCASED_FAN.get());
		registration.addCraftingStation(FAN_WASHING, AllItems.ENCASED_FAN.get());
		registration.addCraftingStation(AUTOMATIC_BREWING, AllItems.MECHANICAL_MIXER.get(), AllItems.BASIN.get());
		registration.addCraftingStation(BLOCK_CUTTING, AllItems.MECHANICAL_SAW.get());
	}

	@Override
	public void registerRecipes(IRecipeRegistration registration) {
		RecipeMap preparedRecipes = Internal.getClientSyncedRecipes();
		registration.addRecipes(AUTOMATIC_PACKING, AutoCompactingCategory.getRecipes(preparedRecipes));
		registration.addRecipes(PACKING, CompactingCategory.getRecipes(preparedRecipes));
		registration.addRecipes(PRESSING, PressingCategory.getRecipes(preparedRecipes));
		registration.addRecipes(AUTOMATIC_SHAPELESS, AutoMixingCategory.getRecipes(preparedRecipes));
		registration.addRecipes(MIXING, MixingCategory.getRecipes(preparedRecipes));
		registration.addRecipes(MILLING, MillingCategory.getRecipes(preparedRecipes));
		registration.addRecipes(SAWING, SawingCategory.getRecipes(preparedRecipes));
		registration.addRecipes(CRUSHING, CrushingCategory.getRecipes(preparedRecipes));
		registration.addRecipes(MYSTERY_CONVERSION, MysteriousItemConversionCategory.getRecipes());
		registration.addRecipes(ITEM_APPLICATION, ManualApplicationCategory.getRecipes(preparedRecipes));
		registration.addRecipes(DEPLOYING, DeployingCategory.getRecipes(preparedRecipes));
		registration.addRecipes(AUTOMATIC_SHAPED, AutoShapedCategory.getRecipes(preparedRecipes));
		registration.addRecipes(MECHANICAL_CRAFTING, MechanicalCraftingCategory.getRecipes(preparedRecipes));
		registration.addRecipes(SANDPAPER_POLISHING, SandpaperPolishingCategory.getRecipes(preparedRecipes));
		registration.addRecipes(SEQUENCED_ASSEMBLY, SequencedAssemblyCategory.getRecipes(preparedRecipes));
		registration.addRecipes(FAN_BLASTING, FanBlastingCategory.getRecipes(preparedRecipes));
		registration.addRecipes(FAN_HAUNTING, FanHauntingCategory.getRecipes(preparedRecipes));
		registration.addRecipes(FAN_SMOKING, FanSmokingCategory.getRecipes(preparedRecipes));
		registration.addRecipes(FAN_WASHING, FanWashingCategory.getRecipes(preparedRecipes));
		registration.addRecipes(AUTOMATIC_BREWING, PotionCategory.getRecipes(preparedRecipes));
		IIngredientManager ingredientManager = registration.getIngredientManager();
		Collection<ItemStack> stacks = ingredientManager.getAllIngredients(VanillaTypes.ITEM_STACK);
		registration.addRecipes(DRAINING, DrainingCategory.getRecipes(preparedRecipes, stacks.stream()));
		registration.addRecipes(
			SPOUT_FILLING,
			SpoutFillingCategory.getRecipes(
				preparedRecipes,
				stacks.stream(),
				JeiPlatform.INSTANCE.allFluids(ingredientManager)
			)
		);
		registerToolboxRecipes(registration);
		registration.addRecipes(BLOCK_CUTTING, BlockCuttingCategory.getRecipes(preparedRecipes));
	}

	public static void registerToolboxRecipes(IRecipeRegistration registration) {
		List<Holder<Item>> toolboxes = new ArrayList<>();
		for (Holder<Item> entry : BuiltInRegistries.ITEM.getTagOrEmpty(AllItemTags.TOOLBOXES.tag)) {
			toolboxes.add(entry);
		}
		Ingredient ingredient = Ingredient.of(HolderSet.direct(toolboxes));
		String group = "create.toolbox.color";
		Recipe.CommonInfo commonInfo = new Recipe.CommonInfo(false);
		CraftingBookInfo bookInfo = new CraftingBookInfo(CraftingBookCategory.MISC, group);
		List<RecipeHolder<CraftingRecipe>> recipes = new ArrayList<>();
		for (DyeColor color : DyeColor.values()) {
			recipes.add(new RecipeHolder<>(
				ResourceKey.create(Registries.RECIPE, Identifier.fromNamespaceAndPath(Create.ID, group + "/" + color)),
				new ShapelessRecipe(
					commonInfo,
					bookInfo,
					new ItemStackTemplate(AllItems.TOOLBOX.pick(color)),
					List.of(Ingredient.of(Items.DYE.pick(color)), ingredient)
				)
			));
		}
		registration.addRecipes(RecipeTypes.CRAFTING, recipes);
	}

	@Override
	public <T> void registerFluidSubtypes(
		ISubtypeRegistration registration,
		IPlatformFluidHelper<T> platformFluidHelper
	) {
		JeiPlatform.INSTANCE.registerFluidSubtype(registration, AllFluids.POTION, PotionFluidSubtypeInterpreter::getSubtypeData);
		JeiPlatform.INSTANCE.registerFluidSubtype(registration, AllFluids.POTION.getFlowing(), PotionFluidSubtypeInterpreter::getSubtypeData);
	}

	@Override
	public void registerGuiHandlers(IGuiHandlerRegistration registration) {
		registration.addGenericGuiContainerHandler(AbstractSimiContainerScreen.class, new JeiExclusionZones());
		registration.addGhostIngredientHandler(AbstractFilterScreen.class, new GhostIngredientHandler<>());
		registration.addGhostIngredientHandler(BlueprintScreen.class, new GhostIngredientHandler<>());
		registration.addGhostIngredientHandler(LinkedControllerScreen.class, new GhostIngredientHandler<>());
		registration.addGhostIngredientHandler(ScheduleScreen.class, new GhostIngredientHandler<>());
		registration.addGhostIngredientHandler(RedstoneRequesterScreen.class, new GhostIngredientHandler<>());
		registration.addGhostIngredientHandler(FactoryPanelSetItemScreen.class, new GhostIngredientHandler<>());
		registration.addGuiContainerHandler(StockKeeperRequestScreen.class, new StockKeeperGuiContainerHandler());
	}

	@Override
	public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
		registration.addRecipeTransferHandler(new BlueprintTransferHandler(), RecipeTypes.CRAFTING);
		registration.addUniversalRecipeTransferHandler(new StockKeeperTransferHandler());
	}

	@Override
	public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
		StockKeeperRequestScreen.setSearchSync(new JeiStockSearchSync(
			jeiRuntime.getIngredientFilter(),
			jeiRuntime.getIngredientListOverlay()
		));
	}
}
