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

public class DrainingCategory extends CreateCategory {
	@Override
	public Component getDisplayName() {
		return CreateLang.translateDirect("recipe.draining");
	}

	@Override
	public int getDisplayHeight() {
		return 44;
	}

	@Override
	public int getSlotCount() {
		return 3;
	}

	@Override
	public Identifier getId() {
		return EivCommonPlugin.DRAINING.getId();
	}

	@Override
	public ItemStack getIcon() {
		return AllItems.ITEM_DRAIN.get().getDefaultInstance();
	}

	@Override
	public ItemStack getSubIcon() {
		return Items.WATER_BUCKET.getDefaultInstance();
	}

	@Override
	public List<ItemStack> getCraftReferences() {
		return List.of(AllItems.ITEM_DRAIN.get().getDefaultInstance());
	}
}
