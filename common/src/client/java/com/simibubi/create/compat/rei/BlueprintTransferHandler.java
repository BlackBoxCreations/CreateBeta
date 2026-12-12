package com.simibubi.create.compat.rei;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.equipment.blueprint.BlueprintAssignCompleteRecipePacket;
import com.simibubi.create.content.equipment.blueprint.BlueprintScreen;
import com.simibubi.create.content.logistics.filter.AttributeFilterWhitelistMode;
import com.simibubi.create.content.logistics.item.filter.attribute.attributes.InTagAttribute;
import com.simibubi.create.infrastructure.component.ItemAttributeEntry;

import me.shedaniel.rei.api.client.registry.transfer.TransferHandler;
import me.shedaniel.rei.api.common.entry.EntryStack;
import me.shedaniel.rei.api.common.entry.InputIngredient;
import me.shedaniel.rei.plugin.common.BuiltinPlugin;
import me.shedaniel.rei.plugin.common.displays.crafting.CraftingDisplay;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

public class BlueprintTransferHandler implements TransferHandler {
	@Override
	public ApplicabilityResult checkApplicable(Context context) {
		if (context.getContainerScreen() instanceof BlueprintScreen && context.getDisplay().getCategoryIdentifier()
			.equals(BuiltinPlugin.CRAFTING)) {
			return ApplicabilityResult.createApplicable();
		}
		return ApplicabilityResult.createNotApplicable();
	}

	@Override
	public Result handle(Context context) {
		if (context.isActuallyCrafting()) {
			CraftingDisplay display = (CraftingDisplay) context.getDisplay();
			List<ItemStack> input = new ArrayList<>();
			List<TagKey<Item>> cache = new ArrayList<>();
			List<InputIngredient<EntryStack<?>>> entries = display.getInputIngredients(
				context.getMenu(),
				context.getMinecraft().player
			);
			for (InputIngredient<EntryStack<?>> inputIngredient : entries) {
				List<EntryStack<?>> ingredient = inputIngredient.get();
				int size = ingredient.size();
				if (size == 0) {
					input.add(ItemStack.EMPTY);
					continue;
				}
				if (size == 1) {
					input.add(ingredient.getFirst().castValue());
					continue;
				}
				TagKey<Item> tag = findTag(ingredient, cache);
				if (tag != null) {
					ItemStack filterItem = AllItems.ATTRIBUTE_FILTER.get().getDefaultInstance();
					filterItem.set(
						AllDataComponents.ATTRIBUTE_FILTER_WHITELIST_MODE,
						AttributeFilterWhitelistMode.WHITELIST_DISJ
					);
					filterItem.set(
						AllDataComponents.ATTRIBUTE_FILTER_MATCHED_ATTRIBUTES,
						List.of(new ItemAttributeEntry(new InTagAttribute(tag), false))
					);
					input.add(filterItem);
					continue;
				}
				ItemStack filterItem = AllItems.FILTER.get().getDefaultInstance();
				List<ItemStack> items = new ArrayList<>(size);
				for (EntryStack<?> stack : ingredient) {
					items.add(stack.castValue());
				}
				filterItem.set(AllDataComponents.FILTER_ITEMS, ItemContainerContents.fromItems(items));
				input.add(filterItem);
			}
			ItemStack output = display.getOutputEntries().getFirst().getFirst().castValue();
			BlueprintAssignCompleteRecipePacket packet = new BlueprintAssignCompleteRecipePacket(input, output);
			CatnipServices.NETWORK.sendToServer(packet);
		}
		return Result.createSuccessful().blocksFurtherHandling();
	}

	@Nullable
	public static TagKey<Item> findTag(List<EntryStack<?>> ingredient, List<TagKey<Item>> cache) {
		List<Holder.Reference<Item>> list = getEntries(ingredient);
		for (TagKey<Item> tag : cache) {
			if (matchTag(list, tag)) {
				return tag;
			}
		}
		int size = list.size();
		return BuiltInRegistries.ITEM.getTags().filter(set -> set.size() == size).map(HolderSet.Named::key)
			.filter(t -> matchTag(list, t)).findFirst().map(tag -> {
				cache.add(tag);
				return tag;
			}).orElse(null);
	}

	@SuppressWarnings("deprecation")
	public static List<Holder.Reference<Item>> getEntries(List<EntryStack<?>> ingredient) {
		List<Holder.Reference<Item>> list = new ArrayList<>(ingredient.size());
		for (EntryStack<?> stack : ingredient) {
			list.add(stack.<ItemStack>castValue().getItem().builtInRegistryHolder());
		}
		return list;
	}

	public static boolean matchTag(List<Holder.Reference<Item>> list, TagKey<Item> tag) {
		for (Holder.Reference<Item> entry : list) {
			if (entry.is(tag)) {
				continue;
			}
			return false;
		}
		return true;
	}
}
