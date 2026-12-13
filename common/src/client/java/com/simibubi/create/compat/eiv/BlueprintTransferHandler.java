package com.simibubi.create.compat.eiv;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.equipment.blueprint.BlueprintAssignCompleteRecipePacket;
import com.simibubi.create.content.equipment.blueprint.BlueprintScreen;
import com.simibubi.create.content.logistics.filter.AttributeFilterWhitelistMode;
import com.simibubi.create.content.logistics.item.filter.attribute.attributes.InTagAttribute;
import com.simibubi.create.foundation.mixin.client.CraftingViewRecipeAccessor;
import com.simibubi.create.infrastructure.component.ItemAttributeEntry;

import de.crafty.eiv.common.api.recipe.IEivViewRecipe;
import de.crafty.eiv.common.recipe.inventory.SlotContent;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

public class BlueprintTransferHandler implements RecipeTransferHandler {
	@Override
	public boolean checkApplicable(Screen screen) {
		return screen instanceof BlueprintScreen;
	}

	@Override
	public boolean handle(Screen screen, IEivViewRecipe current, RecipeButton button, boolean craft) {
		if (craft) {
			HashMap<Integer, SlotContent> ingredientSlotContents = ((CraftingViewRecipeAccessor) current).getIngredientSlotContents();
			List<ItemStack> input = new ArrayList<>();
			for (int i = 0; i < 9; i++) {
				SlotContent ingredient = ingredientSlotContents.get(i);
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
					input.add(items.getFirst());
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
				filterItem.set(AllDataComponents.FILTER_ITEMS, ItemContainerContents.fromItems(items));
				input.add(filterItem);
			}
			ItemStack output = null;
			for (SlotContent result : current.getResults()) {
				for (ItemStack stack : result.getValidContents()) {
					if (stack.isEmpty()) {
						continue;
					}
					output = stack;
				}
			}
			if (output == null) {
				return false;
			}
			CatnipServices.NETWORK.sendToServer(new BlueprintAssignCompleteRecipePacket(input, output));
		}
		return true;
	}
}
