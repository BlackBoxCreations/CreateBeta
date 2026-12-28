package com.simibubi.create.compat.eiv.category;

import java.util.List;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllItems;
import com.simibubi.create.compat.eiv.CreateCategory;
import com.simibubi.create.compat.eiv.EivCommonPlugin;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public class PressingCategory extends CreateCategory {
	@Override
	public Component getDisplayName() {
		return CreateLang.translateDirect("recipe.pressing");
	}

	@Override
	public int getDisplayHeight() {
		return 72;
	}

	@Override
	public int getSlotCount() {
		return 2;
	}

	@Override
	public Identifier getId() {
		return EivCommonPlugin.PRESSING.getId();
	}

	@Override
	public ItemStack getIcon() {
		return AllItems.MECHANICAL_PRESS.get().getDefaultInstance();
	}

	@Override
	public @Nullable ItemStack getSubIcon() {
		return AllItems.IRON_SHEET.get().getDefaultInstance();
	}

	@Override
	public List<ItemStack> getCraftReferences() {
		return List.of(AllItems.MECHANICAL_PRESS.get().getDefaultInstance());
	}
}
