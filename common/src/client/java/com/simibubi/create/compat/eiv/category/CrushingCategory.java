package com.simibubi.create.compat.eiv.category;

import java.util.List;

import com.simibubi.create.AllItems;
import com.simibubi.create.compat.eiv.CreateCategory;
import com.simibubi.create.compat.eiv.EivCommonPlugin;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public class CrushingCategory extends CreateCategory {
	@Override
	public Component getDisplayName() {
		return CreateLang.translateDirect("recipe.crushing");
	}

	@Override
	public int getDisplayHeight() {
		return 98;
	}

	@Override
	public int getSlotCount() {
		return 6;
	}

	@Override
	public Identifier getId() {
		return EivCommonPlugin.CRUSHING.getId();
	}

	@Override
	public ItemStack getIcon() {
		return AllItems.CRUSHING_WHEEL.get().getDefaultInstance();
	}

	@Override
	public ItemStack getSubIcon() {
		return AllItems.CRUSHED_GOLD.get().getDefaultInstance();
	}

	@Override
	public List<ItemStack> getCraftReferences() {
		return List.of(AllItems.CRUSHING_WHEEL.get().getDefaultInstance());
	}
}
