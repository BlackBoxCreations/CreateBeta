package com.simibubi.create.compat.rrv;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.equipment.blueprint.BlueprintAssignCompleteRecipePacket;
import com.simibubi.create.content.equipment.blueprint.BlueprintScreen;
import com.simibubi.create.content.logistics.filter.AttributeFilterWhitelistMode;
import com.simibubi.create.content.logistics.item.filter.attribute.attributes.InTagAttribute;
import com.simibubi.create.infrastructure.component.ItemAttributeEntry;

import cc.cassian.rrv.api.recipe.ReliableClientRecipe;
import cc.cassian.rrv.api.recipe.ReliableClientRecipeType;
import cc.cassian.rrv.api.recipe.SlotPlacementDefinition;
import cc.cassian.rrv.common.recipe.inventory.SlotContent;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class BlueprintTransferHandler implements RecipeTransferHandler {
	@Override
	public boolean checkApplicable(Screen screen, ReliableClientRecipeType type) {
		return screen instanceof BlueprintScreen;
	}

	@Override
	public boolean handle(Screen screen, ReliableClientRecipe current, RecipeButton button, boolean craft) {
		if (craft) {
			SlotPlacementDefinition context = new SlotPlacementDefinition(null);
			current.addSlots(context);
			Map<Integer, SlotContent> contents = context.getContents();
			List<ItemStack> input = new ArrayList<>();
			for (int i = 0; i < 9; i++) {
				SlotContent ingredient = contents.get(i);
				if (ingredient == null) {
					input.add(ItemStack.EMPTY);
					continue;
				}
				List<ItemStack> items = ingredient.getValidContents();
				int size = items.size();
				if (size == 0) {
					input.add(ItemStack.EMPTY);
					continue;
				}
				if (size == 1) {
					input.add(RecipeTransferHandler.getRawStack(items.getFirst()));
					continue;
				}
				Optional<TagKey<Item>> tag = ingredient.itemTag();
				if (tag.isPresent()) {
					ItemStack filterItem = AllItems.ATTRIBUTE_FILTER.get().getDefaultInstance();
					filterItem.set(
						AllDataComponents.ATTRIBUTE_FILTER_WHITELIST_MODE,
						AttributeFilterWhitelistMode.WHITELIST_DISJ
					);
					filterItem.set(
						AllDataComponents.ATTRIBUTE_FILTER_MATCHED_ATTRIBUTES,
						List.of(new ItemAttributeEntry(new InTagAttribute(tag.get()), false))
					);
					input.add(filterItem);
					continue;
				}
				ItemStack filterItem = AllItems.FILTER.get().getDefaultInstance();
				filterItem.set(AllDataComponents.FILTER_ITEMS, RecipeTransferHandler.createContents(items));
				input.add(filterItem);
			}
			SlotContent result = contents.get(9);
			if (result == null) {
				return false;
			}
			List<ItemStack> items = result.getValidContents();
			if (items.isEmpty()) {
				return false;
			}
			CatnipServices.NETWORK.sendToServer(new BlueprintAssignCompleteRecipePacket(
				input,
				RecipeTransferHandler.getRawStack(items.getFirst())
			));
		}
		return true;
	}
}
