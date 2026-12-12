package com.simibubi.create.compat.rrv.view;

import java.util.List;

import org.joml.Matrix3x2f;

import com.simibubi.create.compat.rrv.CreateView;
import com.simibubi.create.compat.rrv.category.DrainingCategory;
import com.simibubi.create.content.fluids.transfer.EmptyingRecipe;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.gui.render.DrainRenderState;
import com.simibubi.create.infrastructure.fluids.FluidStack;

import cc.cassian.rrv.api.client.RecipeScreenContext;
import cc.cassian.rrv.api.recipe.ReliableClientRecipeType;
import cc.cassian.rrv.api.recipe.SlotPlacementDefinition;
import cc.cassian.rrv.common.recipe.inventory.SlotContent;
import cc.cassian.rrv.common.recipe.item.FluidItem;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public class DrainingView extends CreateView {
	private final Identifier id;
	private final SlotContent result;
	private final SlotContent fluidResult;
	private final SlotContent ingredient;

	public DrainingView(Identifier id, EmptyingRecipe recipe) {
		this.id = id;
		result = SlotContent.of(recipe.result());
		fluidResult = createSlot(recipe.fluidResult());
		ingredient = SlotContent.of(recipe.ingredient());
	}

	public DrainingView(Identifier id, ItemStack result, FluidStack fluidResult, ItemStack ingredient) {
		this.id = id;
		this.result = SlotContent.of(result);
		this.fluidResult = createSlot(fluidResult);
		this.ingredient = SlotContent.of(ingredient);
	}

	@Override
	public Identifier getId() {
		return id;
	}

	@Override
	public ReliableClientRecipeType getType() {
		return DrainingCategory.INSTANCE;
	}

	@Override
	public List<SlotContent> getIngredients() {
		return List.of(ingredient);
	}

	@Override
	public List<SlotContent> getResults() {
		return List.of(result, fluidResult);
	}

	@Override
	public void addSlots(SlotPlacementDefinition builder) {
		builder.addItemSlot(27, 4).bindSlot(ingredient).addSlotBackground(SLOT);
		builder.addItemSlot(132, 4).bindSlot(fluidResult).addSlotBackground(SLOT);
		builder.addItemSlot(132, 23).bindSlot(result).addSlotBackground(SLOT);
	}

	@Override
	public void renderRecipe(RecipeScreenContext context) {
		GuiGraphicsExtractor graphics = context.guiGraphics();
		AllGuiTextures.JEI_SHADOW.render(graphics, 62, 33);
		AllGuiTextures.JEI_DOWN_ARROW.render(graphics, 73, 0);
		ItemStack stack = fluidResult.getByIndex(fluidResult.index());
		if (stack.getItem() instanceof FluidItem item) {
			graphics.guiRenderState.addPicturesInPictureState(new DrainRenderState(
				new Matrix3x2f(graphics.pose()),
				item.getFluid(),
				stack.getComponentsPatch(),
				75,
				19
			));
		}
	}
}
