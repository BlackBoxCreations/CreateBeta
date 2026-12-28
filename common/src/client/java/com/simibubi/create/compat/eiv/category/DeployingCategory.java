package com.simibubi.create.compat.eiv.category;

import java.util.List;

import com.simibubi.create.AllItems;
import com.simibubi.create.compat.eiv.CreateCategory;
import com.simibubi.create.compat.eiv.EivCommonPlugin;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public class DeployingCategory extends CreateCategory {
	@Override
	public Component getDisplayName() {
		return CreateLang.translateDirect("recipe.deploying");
	}

	@Override
	public int getDisplayHeight() {
		return 70;
	}

	@Override
	public int getSlotCount() {
		return 3;
	}

	@Override
	public Identifier getId() {
		return EivCommonPlugin.DEPLOYING.getId();
	}

	@Override
	public ItemStack getIcon() {
		return AllItems.DEPLOYER.get().getDefaultInstance();
	}

	@Override
	public List<ItemStack> getCraftReferences() {
		return List.of(
			AllItems.DEPLOYER.get().getDefaultInstance(),
			AllItems.DEPOT.get().getDefaultInstance(),
			AllItems.BELT_CONNECTOR.get().getDefaultInstance()
		);
	}
}
