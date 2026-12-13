package com.simibubi.create.compat.eiv.category;

import java.util.List;

import com.simibubi.create.AllItems;
import com.simibubi.create.compat.eiv.CreateCategory;
import com.simibubi.create.compat.eiv.EivCommonPlugin;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public class MechanicalCraftingCategory extends CreateCategory {
	@Override
	public Component getDisplayName() {
		return CreateLang.translateDirect("recipe.mechanical_crafting");
	}

	@Override
	public int getDisplayHeight() {
		return 94;
	}

	@Override
	public int getSlotCount() {
		return 26;
	}

	@Override
	public Identifier getId() {
		return EivCommonPlugin.MECHANICAL_CRAFTING.getId();
	}

	@Override
	public ItemStack getIcon() {
		return AllItems.MECHANICAL_CRAFTER.get().getDefaultInstance();
	}

	@Override
	public List<ItemStack> getCraftReferences() {
		return List.of(AllItems.MECHANICAL_CRAFTER.get().getDefaultInstance());
	}
}
