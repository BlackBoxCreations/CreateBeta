package com.simibubi.create.compat.eiv.category;

import java.util.List;

import com.simibubi.create.AllItems;
import com.simibubi.create.compat.eiv.CreateCategory;
import com.simibubi.create.compat.eiv.EivCommonPlugin;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public class MixingCategory extends CreateCategory {
	@Override
	public Component getDisplayName() {
		return CreateLang.translateDirect("recipe.mixing");
	}

	@Override
	public int getDisplayHeight() {
		return 99;
	}

	@Override
	public int getSlotCount() {
		return 9;
	}

	@Override
	public Identifier getId() {
		return EivCommonPlugin.MIXING.getId();
	}

	@Override
	public ItemStack getIcon() {
		return AllItems.MECHANICAL_MIXER.get().getDefaultInstance();
	}

	@Override
	public ItemStack getSubIcon() {
		return AllItems.BASIN.get().getDefaultInstance();
	}

	@Override
	public List<ItemStack> getCraftReferences() {
		return List.of(AllItems.MECHANICAL_MIXER.get().getDefaultInstance(), AllItems.BASIN.get().getDefaultInstance());
	}
}
