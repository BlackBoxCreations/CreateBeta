package com.simibubi.create.compat.rei;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllTags.AllItemTags;
import com.simibubi.create.Create;
import com.simibubi.create.compat.rei.category.AutoCompactingCategory;
import com.simibubi.create.compat.rei.category.AutoMixingCategory;
import com.simibubi.create.compat.rei.category.BlockCuttingCategory;
import com.simibubi.create.compat.rei.category.CompactingCategory;
import com.simibubi.create.compat.rei.category.CrushingCategory;
import com.simibubi.create.compat.rei.category.DeployingCategory;
import com.simibubi.create.compat.rei.category.DrainingCategory;
import com.simibubi.create.compat.rei.category.FanBlastingCategory;
import com.simibubi.create.compat.rei.category.FanHauntingCategory;
import com.simibubi.create.compat.rei.category.FanSmokingCategory;
import com.simibubi.create.compat.rei.category.FanWashingCategory;
import com.simibubi.create.compat.rei.category.ManualApplicationCategory;
import com.simibubi.create.compat.rei.category.MechanicalCraftingCategory;
import com.simibubi.create.compat.rei.category.MillingCategory;
import com.simibubi.create.compat.rei.category.MixingCategory;
import com.simibubi.create.compat.rei.category.MysteriousItemConversionCategory;
import com.simibubi.create.compat.rei.category.PotionCategory;
import com.simibubi.create.compat.rei.category.PressingCategory;
import com.simibubi.create.compat.rei.category.SandpaperPolishingCategory;
import com.simibubi.create.compat.rei.category.SawingCategory;
import com.simibubi.create.compat.rei.category.SequencedAssemblyCategory;
import com.simibubi.create.compat.rei.category.SpoutFillingCategory;
import com.simibubi.create.compat.rei.display.DrainingDisplay;
import com.simibubi.create.compat.rei.display.MysteriousItemConversionDisplay;
import com.simibubi.create.compat.rei.display.SpoutFillingDisplay;
import com.simibubi.create.content.logistics.stockTicker.StockKeeperRequestScreen;
import com.simibubi.create.foundation.gui.menu.AbstractSimiContainerScreen;

import me.shedaniel.rei.api.client.REIRuntime;
import me.shedaniel.rei.api.client.gui.widgets.TextField;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry.CategoryConfiguration;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.client.registry.entry.EntryRegistry;
import me.shedaniel.rei.api.client.registry.screen.ExclusionZones;
import me.shedaniel.rei.api.client.registry.screen.ScreenRegistry;
import me.shedaniel.rei.api.client.registry.transfer.TransferHandlerRegistry;
import me.shedaniel.rei.api.client.search.method.InputMethodRegistry;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.Display;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.entry.type.VanillaEntryTypes;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import me.shedaniel.rei.plugin.client.displays.ClientsidedCraftingDisplay;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;


public class ReiClientPlugin implements REIClientPlugin {
	public static final CategoryIdentifier<MysteriousItemConversionDisplay> MYSTERY_CONVERSION = CategoryIdentifier.of(Create.ID,
		"mystery_conversion"
	);

	private <T extends Display> Consumer<CategoryConfiguration<T>> workstations(ItemLike... item) {
		EntryIngredient[] workstations = new EntryIngredient[item.length];
		for (int i = 0; i < item.length; i++) {
			workstations[i] = EntryIngredients.of(item[i]);
		}
		return config -> config.addWorkstations(workstations);
	}

	@Override
	public void registerCategories(CategoryRegistry registry) {
		registry.add(new PotionCategory(), workstations(AllItems.MECHANICAL_MIXER.get(), AllItems.BASIN.get()));
		registry.add(new AutoCompactingCategory(), workstations(AllItems.MECHANICAL_PRESS.get(), AllItems.BASIN.get()));
		registry.add(new AutoMixingCategory(), workstations(AllItems.MECHANICAL_MIXER.get(), AllItems.BASIN.get()));
		registry.add(new BlockCuttingCategory(), workstations(AllItems.MECHANICAL_SAW.get()));
		registry.add(new CrushingCategory(), workstations(AllItems.CRUSHING_WHEEL.get()));
		registry.add(new DeployingCategory(), workstations(AllItems.DEPLOYER.get(), AllItems.DEPOT.get(), AllItems.BELT_CONNECTOR.get()));
		registry.add(new DrainingCategory(), workstations(AllItems.ITEM_DRAIN.get()));
		registry.add(new FanBlastingCategory(), workstations(AllItems.ENCASED_FAN.get()));
		registry.add(new FanHauntingCategory(), workstations(AllItems.ENCASED_FAN.get()));
		registry.add(new FanSmokingCategory(), workstations(AllItems.ENCASED_FAN.get()));
		registry.add(new FanWashingCategory(), workstations(AllItems.ENCASED_FAN.get()));
		registry.add(new ManualApplicationCategory());
		registry.add(new MechanicalCraftingCategory(), workstations(AllItems.MECHANICAL_CRAFTER.get()));
		registry.add(new MillingCategory(), workstations(AllItems.MILLSTONE.get()));
		registry.add(new MixingCategory(), workstations(AllItems.MECHANICAL_MIXER.get(), AllItems.BASIN.get()));
		registry.add(new MysteriousItemConversionCategory());
		registry.add(new CompactingCategory(), workstations(AllItems.MECHANICAL_PRESS.get(), AllItems.BASIN.get()));
		registry.add(new PressingCategory(), workstations(AllItems.MECHANICAL_PRESS.get()));
		registry.add(new SandpaperPolishingCategory(), workstations(AllItems.SAND_PAPER.get(), AllItems.RED_SAND_PAPER.get()));
		registry.add(new SawingCategory(), workstations(AllItems.MECHANICAL_SAW.get()));
		registry.add(new SequencedAssemblyCategory());
		registry.add(new SpoutFillingCategory(), workstations(AllItems.SPOUT.get()));
	}

	@Override
	public void registerDisplays(DisplayRegistry registry) {
		registry.add(new MysteriousItemConversionDisplay(AllItems.EMPTY_BLAZE_BURNER.get(), AllItems.BLAZE_BURNER.get()));
		registry.add(new MysteriousItemConversionDisplay(AllItems.PECULIAR_BELL.get(), AllItems.HAUNTED_BELL.get()));
		registerToolboxRecipes(registry);
		EntryRegistry entrys = EntryRegistry.getInstance();
		SpoutFillingDisplay.register(
			entrys.getEntryStacks().filter(stack -> Objects.equals(stack.getType(), VanillaEntryTypes.ITEM)),
			entrys.getEntryStacks().filter(stack -> Objects.equals(stack.getType(), VanillaEntryTypes.FLUID)),
			registry
		);
		DrainingDisplay.register(
			entrys.getEntryStacks().filter(stack -> Objects.equals(stack.getType(), VanillaEntryTypes.ITEM)), registry);
	}

	private static void registerToolboxRecipes(DisplayRegistry registry) {
		EntryIngredient ingredient = EntryIngredients.ofItemTag(AllItemTags.TOOLBOXES.tag);
		for (DyeColor color : DyeColor.values()) {
			registry.add(new ClientsidedCraftingDisplay.Shapeless(
				List.of(ingredient, EntryIngredients.of(Items.DYE.pick(color))),
				List.of(EntryIngredients.of(AllBlocks.TOOLBOX.pick(color))),
				Optional.empty()
			));
		}
	}

	@Override
	public void registerScreens(ScreenRegistry registry) {
		registry.registerDraggableStackVisitor(new GhostIngredientHandler<>());
		registry.registerFocusedStack(new StockKeeperGuiContainerHandler());
	}

	@Override
	public void registerTransferHandlers(TransferHandlerRegistry registry) {
		registry.register(new BlueprintTransferHandler());
		registry.register(new StockKeeperTransferHandler());
	}

	@Override
	public void registerExclusionZones(ExclusionZones zones) {
		zones.register(AbstractSimiContainerScreen.class, new ReiExclusionZones());
	}

	@Override
	@SuppressWarnings("UnstableApiUsage")
	public void registerInputMethods(InputMethodRegistry registry) {
		REIRuntime runtime = REIRuntime.getInstance();
		TextField search = runtime.getSearchTextField();
		if (search != null) {
			StockKeeperRequestScreen.setSearchSync(new ReiStockSearchSync(search));
		}
	}
}
