package com.simibubi.create.compat.rrv.category;

import java.util.List;

import com.simibubi.create.AllItems;
import com.simibubi.create.Create;
import com.simibubi.create.compat.rrv.CreateCategory;
import com.simibubi.create.compat.rrv.view.MysteriousItemConversionView;

import cc.cassian.rrv.api.recipe.ReliableClientRecipe;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;


public class MysteriousItemConversionCategory extends CreateCategory {
	public static final MysteriousItemConversionCategory INSTANCE = new MysteriousItemConversionCategory();

	public static void register(List<ReliableClientRecipe> output) {
		output.add(new MysteriousItemConversionView(
			Identifier.fromNamespaceAndPath(Create.ID, "to_blaze_burner"),
			AllItems.EMPTY_BLAZE_BURNER.get(),
			AllItems.BLAZE_BURNER.get()
		));
		output.add(new MysteriousItemConversionView(
			Identifier.fromNamespaceAndPath(Create.ID, "to_haunted_bell"),
			AllItems.PECULIAR_BELL.get(),
			AllItems.HAUNTED_BELL.get()
		));
	}

	public MysteriousItemConversionCategory() {
		super("mystery_conversion");
	}

	@Override
	public int getDisplayHeight() {
		return 29;
	}

	@Override
	public ItemStack getIcon() {
		return AllItems.PECULIAR_BELL.get().getDefaultInstance();
	}
}
