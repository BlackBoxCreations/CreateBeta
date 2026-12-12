package com.simibubi.create.compat.eiv.view;

import java.util.List;

import com.simibubi.create.compat.eiv.CreateView;
import com.simibubi.create.compat.eiv.EivClientPlugin;
import com.simibubi.create.compat.eiv.display.MysteriousItemConversionDisplay;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import de.crafty.eiv.common.api.recipe.IEivRecipeViewType;
import de.crafty.eiv.common.recipe.inventory.RecipeViewMenu.SlotDefinition;
import de.crafty.eiv.common.recipe.inventory.RecipeViewMenu.SlotFillContext;
import de.crafty.eiv.common.recipe.inventory.RecipeViewScreen;
import de.crafty.eiv.common.recipe.inventory.SlotContent;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class MysteriousItemConversionView extends CreateView {
	private final SlotContent ingredient;
	private final SlotContent result;

	public MysteriousItemConversionView(MysteriousItemConversionDisplay display) {
		ingredient = SlotContent.of(display.ingredient);
		result = SlotContent.of(display.result);
	}

	@Override
	public IEivRecipeViewType getViewType() {
		return EivClientPlugin.MYSTERY_CONVERSION;
	}

	@Override
	public List<SlotContent> getIngredients() {
		return List.of(ingredient);
	}

	@Override
	public List<SlotContent> getResults() {
		return List.of(result);
	}

	@Override
	public void placeSlots(SlotDefinition slotDefinition) {
		slotDefinition.addItemSlot(0, 27, 12);
		slotDefinition.addItemSlot(1, 132, 12);
	}

	@Override
	public void bindSlots(SlotFillContext slotFillContext) {
		slotFillContext.bindOptionalSlot(0, ingredient, SLOT);
		slotFillContext.bindOptionalSlot(1, result, SLOT);
	}

	@Override
	public void renderRecipe(
		RecipeViewScreen screen,
		RecipePosition position,
		GuiGraphicsExtractor context,
		int mouseX,
		int mouseY,
		float partialTicks
	) {
		AllGuiTextures.JEI_LONG_ARROW.render(context, 52, 15);
		AllGuiTextures.JEI_QUESTION_MARK.render(context, 77, 0);
	}
}
