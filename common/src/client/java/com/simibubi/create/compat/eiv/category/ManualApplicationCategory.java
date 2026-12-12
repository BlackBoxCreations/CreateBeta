package com.simibubi.create.compat.eiv.category;

import com.simibubi.create.AllItems;
import com.simibubi.create.compat.eiv.CreateCategory;
import com.simibubi.create.compat.eiv.EivCommonPlugin;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public class ManualApplicationCategory extends CreateCategory {
	@Override
	public Component getDisplayName() {
		return CreateLang.translateDirect("recipe.item_application");
	}

	@Override
	public int getDisplayHeight() {
		return 59;
	}

	@Override
	public int getSlotCount() {
		return 3;
	}

	@Override
	public Identifier getId() {
		return EivCommonPlugin.ITEM_APPLICATION.getId();
	}

	@Override
	public ItemStack getIcon() {
		return AllItems.BRASS_HAND.get().getDefaultInstance();
	}
}
