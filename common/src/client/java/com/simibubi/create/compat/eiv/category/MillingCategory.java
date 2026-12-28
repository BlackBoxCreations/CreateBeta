package com.simibubi.create.compat.eiv.category;

import java.util.List;

import com.simibubi.create.AllItems;
import com.simibubi.create.compat.eiv.CreateCategory;
import com.simibubi.create.compat.eiv.EivCommonPlugin;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public class MillingCategory extends CreateCategory {
	@Override
	public Component getDisplayName() {
		return CreateLang.translateDirect("recipe.milling");
	}

	@Override
	public int getDisplayHeight() {
		return 47;
	}

	@Override
	public int getSlotCount() {
		return 4;
	}

	@Override
	public Identifier getId() {
		return EivCommonPlugin.MILLING.getId();
	}

	@Override
	public ItemStack getIcon() {
		return AllItems.MILLSTONE.get().getDefaultInstance();
	}

	@Override
	public ItemStack getSubIcon() {
		return AllItems.WHEAT_FLOUR.get().getDefaultInstance();
	}

	@Override
	public List<ItemStack> getCraftReferences() {
		return List.of(AllItems.MILLSTONE.get().getDefaultInstance());
	}
}
