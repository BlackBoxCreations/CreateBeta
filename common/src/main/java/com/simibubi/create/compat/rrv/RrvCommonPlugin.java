package com.simibubi.create.compat.rrv;

import com.simibubi.create.Create;

import cc.cassian.rrv.api.ReliableRecipeViewerPlugin;
import cc.cassian.rrv.api.recipe.ItemView;
import cc.cassian.rrv.api.recipe.ReliableServerRecipeType;
import net.minecraft.resources.Identifier;


public class RrvCommonPlugin implements ReliableRecipeViewerPlugin {
	public static final ReliableServerRecipeType<PotionDisplay> POTION = ReliableServerRecipeType.register(
		Identifier.fromNamespaceAndPath(
			Create.ID,
			"potion"
		), PotionDisplay::new
	);

	@Override
	public void onIntegrationInitialize() {
		ItemView.addServerRecipeProvider(PotionDisplay::register);
	}
}
