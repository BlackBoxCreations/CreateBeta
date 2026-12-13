package com.simibubi.create.compat.rrv;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllTags.AllItemTags;
import com.simibubi.create.Create;
import com.simibubi.create.compat.rrv.PotionDisplay;
import com.simibubi.create.compat.rrv.RrvCommonPlugin;
import com.simibubi.create.compat.rrv.category.AutoCompactingCategory;
import com.simibubi.create.compat.rrv.category.AutoMixingCategory;
import com.simibubi.create.compat.rrv.category.BlockCuttingCategory;
import com.simibubi.create.compat.rrv.category.CompactingCategory;
import com.simibubi.create.compat.rrv.category.CrushingCategory;
import com.simibubi.create.compat.rrv.category.DeployingCategory;
import com.simibubi.create.compat.rrv.category.DrainingCategory;
import com.simibubi.create.compat.rrv.category.FanBlastingCategory;
import com.simibubi.create.compat.rrv.category.FanHauntingCategory;
import com.simibubi.create.compat.rrv.category.FanSmokingCategory;
import com.simibubi.create.compat.rrv.category.FanWashingCategory;
import com.simibubi.create.compat.rrv.category.ManualApplicationCategory;
import com.simibubi.create.compat.rrv.category.MechanicalCraftingCategory;
import com.simibubi.create.compat.rrv.category.MillingCategory;
import com.simibubi.create.compat.rrv.category.MixingCategory;
import com.simibubi.create.compat.rrv.category.MysteriousItemConversionCategory;
import com.simibubi.create.compat.rrv.category.PotionCategory;
import com.simibubi.create.compat.rrv.category.PressingCategory;
import com.simibubi.create.compat.rrv.category.SandPaperPolishingCategory;
import com.simibubi.create.compat.rrv.category.SawingCategory;
import com.simibubi.create.compat.rrv.category.SequencedAssemblyCategory;
import com.simibubi.create.compat.rrv.category.SpoutFillingCategory;
import com.simibubi.create.compat.rrv.view.DrainingView;
import com.simibubi.create.compat.rrv.view.SpoutFillingView;
import com.simibubi.create.content.logistics.stockTicker.StockKeeperRequestScreen;
import com.simibubi.create.foundation.gui.menu.AbstractSimiContainerScreen;
import com.simibubi.create.infrastructure.fluids.FluidStack;

import cc.cassian.rrv.api.ReliableRecipeViewerClientPlugin;
import cc.cassian.rrv.api.recipe.ItemView;
import cc.cassian.rrv.api.recipe.ReliableClientRecipe;
import cc.cassian.rrv.api.recipe.ReliableClientRecipeType;
import cc.cassian.rrv.client.recipe.ClientRecipeManager;
import cc.cassian.rrv.common.builtin.crafting.CraftingClientRecipe;
import cc.cassian.rrv.common.builtin.crafting.CraftingClientRecipeType;
import cc.cassian.rrv.common.overlay.OverlayManager;
import cc.cassian.rrv.common.overlay.itemlist.view.ItemViewOverlay;
import cc.cassian.rrv.common.recipe.inventory.SlotContent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;


public class RrvClientPlugin implements ReliableRecipeViewerClientPlugin {
	public static final Map<ReliableClientRecipeType, List<RecipeTransferHandler>> TRANSFER = new IdentityHashMap<>();
	public static final List<RecipeTransferHandler> UNIVERSAL_TRANSFER = new ArrayList<>();

	public static void addTransferHandler(CraftingClientRecipeType type, RecipeTransferHandler handler) {
		TRANSFER.computeIfAbsent(type, t -> new ArrayList<>()).add(handler);
	}

	public static void addTransferHandler(RecipeTransferHandler handler) {
		UNIVERSAL_TRANSFER.add(handler);
	}

	@Override
	public void onIntegrationInitialize() {
		ItemView.addClientRecipeProvider(RrvClientPlugin::register);
		ItemView.addClientRecipeWrapper(RrvCommonPlugin.POTION, RrvClientPlugin::register);
		addTransferHandler(CraftingClientRecipeType.INSTANCE, new BlueprintTransferHandler());
		addTransferHandler(new StockKeeperTransferHandler());
		AbstractSimiContainerScreen.setExclusionZoneSync(new RrvExclusionZoneSync(OverlayManager.INSTANCE));
		StockKeeperRequestScreen.setSearchSync(new RrvStockSearchSync(ItemViewOverlay.INSTANCE));
	}

	private static List<CreateView> register(PotionDisplay display) {
		int id = display.id;
		ItemStack item = display.item;
		FluidStack fluid = display.fluid;
		ItemStack bottle = Items.GLASS_BOTTLE.getDefaultInstance();
		return List.of(
			new SpoutFillingView(Identifier.fromNamespaceAndPath(Create.ID, "filling_potions_" + id), item, fluid, bottle),
			new DrainingView(Identifier.fromNamespaceAndPath(Create.ID, "draining_potions_" + id), bottle, fluid, item)
		);
	}

	private static void register(List<ReliableClientRecipe> output) {
		ClientRecipeManager recipeManager = ClientRecipeManager.INSTANCE;
		AutoCompactingCategory.register(recipeManager, output);
		CompactingCategory.register(recipeManager, output);
		PressingCategory.register(recipeManager, output);
		AutoMixingCategory.register(recipeManager, output);
		MixingCategory.register(recipeManager, output);
		MillingCategory.register(recipeManager, output);
		SawingCategory.register(recipeManager, output);
		CrushingCategory.register(recipeManager, output);
		MysteriousItemConversionCategory.register(output);
		ManualApplicationCategory.register(recipeManager, output);
		DeployingCategory.register(recipeManager, output);
		DrainingCategory.register(recipeManager, output);
		MechanicalCraftingCategory.register(recipeManager, output);
		SpoutFillingCategory.register(recipeManager, output);
		SandPaperPolishingCategory.register(recipeManager, output);
		SequencedAssemblyCategory.register(recipeManager, output);
		FanBlastingCategory.register(recipeManager, output);
		FanHauntingCategory.register(recipeManager, output);
		FanSmokingCategory.register(recipeManager, output);
		FanWashingCategory.register(recipeManager, output);
		PotionCategory.register(recipeManager, output);
		BlockCuttingCategory.register(recipeManager, output);
		registerToolboxRecipes(output);
	}

	public static void registerToolboxRecipes(List<ReliableClientRecipe> output) {
		for (DyeColor color : DyeColor.values()) {
			Identifier id = Identifier.fromNamespaceAndPath(Create.ID, "create.toolbox.color/" + color);
			List<SlotContent> ingredients = List.of(
				SlotContent.of(Items.DYE.pick(color)),
				SlotContent.of(AllItemTags.TOOLBOXES.tag)
			);
			SlotContent result = SlotContent.of(AllItems.TOOLBOX.pick(color));
			output.add(new CraftingClientRecipe.Builder(id, ingredients).setResult(result).build());
		}
	}
}
