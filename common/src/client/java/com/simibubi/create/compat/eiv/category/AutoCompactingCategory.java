package com.simibubi.create.compat.eiv.category;

import java.util.List;

import com.simibubi.create.AllItems;
import com.simibubi.create.compat.eiv.CreateCategory;
import com.simibubi.create.compat.eiv.EivCommonPlugin;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class AutoCompactingCategory extends CreateCategory {
	@Override
	public Component getDisplayName() {
		return CreateLang.translateDirect("recipe.automatic_packing");
	}

	@Override
	public int getDisplayHeight() {
		return 70;
	}

	@Override
	public int getSlotCount() {
		return 10;
	}

	@Override
	public Identifier getId() {
		return EivCommonPlugin.AUTOMATIC_PACKING.getId();
	}

	@Override
	public ItemStack getIcon() {
		return AllItems.MECHANICAL_PRESS.get().getDefaultInstance();
	}

	@Override
	public ItemStack getSubIcon() {
		return Items.CRAFTING_TABLE.getDefaultInstance();
	}

	@Override
	public List<ItemStack> getCraftReferences() {
		return List.of(AllItems.MECHANICAL_PRESS.get().getDefaultInstance(), AllItems.BASIN.get().getDefaultInstance());
	}
}
