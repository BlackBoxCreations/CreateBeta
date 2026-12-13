package com.simibubi.create.compat.eiv.category;

import java.util.List;

import com.simibubi.create.AllItems;
import com.simibubi.create.compat.eiv.CreateCategory;
import com.simibubi.create.compat.eiv.EivCommonPlugin;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public class CompactingCategory extends CreateCategory {
	@Override
	public Component getDisplayName() {
		return CreateLang.translateDirect("recipe.packing");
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
		return EivCommonPlugin.PACKING.getId();
	}

	@Override
	public ItemStack getIcon() {
		return AllItems.MECHANICAL_PRESS.get().getDefaultInstance();
	}

	@Override
	public ItemStack getSubIcon() {
		return AllItems.BASIN.get().getDefaultInstance();
	}

	@Override
	public List<ItemStack> getCraftReferences() {
		return List.of(AllItems.MECHANICAL_PRESS.get().getDefaultInstance(), AllItems.BASIN.get().getDefaultInstance());
	}
}
