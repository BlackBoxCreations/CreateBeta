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

public class SawingCategory extends CreateCategory {
	@Override
	public Component getDisplayName() {
		return CreateLang.translateDirect("recipe.sawing");
	}

	@Override
	public int getDisplayHeight() {
		return 62;
	}

	@Override
	public int getSlotCount() {
		return 2;
	}

	@Override
	public Identifier getId() {
		return EivCommonPlugin.SAWING.getId();
	}

	@Override
	public ItemStack getIcon() {
		return AllItems.MECHANICAL_SAW.get().getDefaultInstance();
	}

	@Override
	public ItemStack getSubIcon() {
		return Items.OAK_LOG.getDefaultInstance();
	}

	@Override
	public List<ItemStack> getCraftReferences() {
		return List.of(AllItems.MECHANICAL_SAW.get().getDefaultInstance());
	}
}
