package com.simibubi.create.compat.rrv.view;

import java.util.List;

import org.joml.Matrix3x2f;

import com.simibubi.create.AllItems;
import com.simibubi.create.compat.rrv.CreateView;
import com.simibubi.create.compat.rrv.category.PotionCategory;
import com.simibubi.create.content.kinetics.mixer.PotionRecipe;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.gui.render.BasinBlazeBurnerRenderState;
import com.simibubi.create.foundation.gui.render.MixingBasinRenderState;
import com.simibubi.create.foundation.utility.CreateLang;

import cc.cassian.rrv.api.client.RecipeScreenContext;
import cc.cassian.rrv.api.recipe.ReliableClientRecipeType;
import cc.cassian.rrv.api.recipe.SlotPlacementDefinition;
import cc.cassian.rrv.common.recipe.inventory.SlotContent;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public class PotionView extends CreateView {
	private final Identifier id;
	private final SlotContent result;
	private final SlotContent ingredient;
	private final SlotContent fluidIngredient;
	private final SlotContent burner;

	public PotionView(Identifier id, PotionRecipe recipe) {
		this.id = id;
		result = createSlot(recipe.result());
		ingredient = SlotContent.of(recipe.ingredient());
		fluidIngredient = createSlot(recipe.fluidIngredient());
		burner = SlotContent.of(AllItems.BLAZE_BURNER.get());
	}

	@Override
	public Identifier getId() {
		return id;
	}

	@Override
	public ReliableClientRecipeType getType() {
		return PotionCategory.INSTANCE;
	}

	@Override
	public List<SlotContent> getIngredients() {
		return List.of(ingredient, fluidIngredient);
	}

	@Override
	public List<SlotContent> getResults() {
		return List.of(result);
	}

	@Override
	public void addSlots(SlotPlacementDefinition builder) {
		builder.addItemSlot(21, 51).bindSlot(ingredient).addSlotBackground(SLOT);
		builder.addItemSlot(40, 51).bindSlot(fluidIngredient).addSlotBackground(SLOT);
		builder.addItemSlot(142, 51).bindSlot(result).addSlotBackground(SLOT);
		builder.addItemSlot(130, 81).bindSlot(burner);
	}

	@Override
	public void renderRecipe(RecipeScreenContext context) {
		GuiGraphicsExtractor graphics = context.guiGraphics();
		HeatCondition requiredHeat = HeatCondition.HEATED;
		AllGuiTextures.JEI_DOWN_ARROW.render(graphics, 136, 32);
		Matrix3x2f pose = new Matrix3x2f(graphics.pose());
		AllGuiTextures.JEI_HEAT_BAR.render(graphics, 0, 80);
		AllGuiTextures.JEI_LIGHT.render(graphics, 77, 88);
		graphics.guiRenderState.addPicturesInPictureState(new BasinBlazeBurnerRenderState(
			pose,
			87,
			69,
			requiredHeat.visualizeAsBlazeBurner()
		));
		graphics.guiRenderState.addPicturesInPictureState(new MixingBasinRenderState(pose, 87, -5));
		graphics.text(
			context.font(),
			CreateLang.translateDirect(requiredHeat.getTranslationKey()),
			5,
			86,
			requiredHeat.getColor(),
			false
		);
	}
}
