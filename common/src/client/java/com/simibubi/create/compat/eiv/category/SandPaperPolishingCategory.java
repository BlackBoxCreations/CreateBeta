package com.simibubi.create.compat.eiv.category;

import java.util.List;

import com.simibubi.create.AllItems;
import com.simibubi.create.compat.eiv.CreateCategory;
import com.simibubi.create.compat.eiv.EivCommonPlugin;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public class SandPaperPolishingCategory extends CreateCategory {
	@Override
	public Component getDisplayName() {
		return CreateLang.translateDirect("recipe.sandpaper_polishing");
	}

	@Override
	public int getDisplayHeight() {
		return 48;
	}

	@Override
	public int getSlotCount() {
		return 2;
	}

	@Override
	public Identifier getId() {
		return EivCommonPlugin.SANDPAPER_POLISHING.getId();
	}

	@Override
	public ItemStack getIcon() {
		return AllItems.SAND_PAPER.get().getDefaultInstance();
	}

	@Override
	public List<ItemStack> getCraftReferences() {
		return List.of(AllItems.SAND_PAPER.get().getDefaultInstance(), AllItems.RED_SAND_PAPER.get().getDefaultInstance());
	}
}
