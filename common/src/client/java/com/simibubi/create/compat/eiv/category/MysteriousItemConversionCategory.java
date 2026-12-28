package com.simibubi.create.compat.eiv.category;

import com.simibubi.create.AllItems;
import com.simibubi.create.compat.eiv.CreateCategory;
import com.simibubi.create.compat.eiv.EivCommonPlugin;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public class MysteriousItemConversionCategory extends CreateCategory {
	@Override
	public Component getDisplayName() {
		return CreateLang.translateDirect("recipe.mystery_conversion");
	}

	@Override
	public int getDisplayHeight() {
		return 29;
	}

	@Override
	public int getSlotCount() {
		return 2;
	}

	@Override
	public Identifier getId() {
		return EivCommonPlugin.MYSTERY_CONVERSION.getId();
	}

	@Override
	public ItemStack getIcon() {
		return AllItems.PECULIAR_BELL.get().getDefaultInstance();
	}
}
