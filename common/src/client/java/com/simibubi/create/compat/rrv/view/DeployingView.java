package com.simibubi.create.compat.rrv.view;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix3x2f;

import com.simibubi.create.AllTags.AllItemTags;
import com.simibubi.create.compat.rrv.CreateView;
import com.simibubi.create.compat.rrv.category.DeployingCategory;
import com.simibubi.create.content.equipment.sandPaper.SandPaperPolishingRecipe;
import com.simibubi.create.content.kinetics.deployer.ItemApplicationRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.gui.render.DeployerRenderState;

import cc.cassian.rrv.api.client.RecipeScreenContext;
import cc.cassian.rrv.api.recipe.ReliableClientRecipeType;
import cc.cassian.rrv.api.recipe.SlotBuilder;
import cc.cassian.rrv.api.recipe.SlotPlacementDefinition;
import cc.cassian.rrv.common.recipe.inventory.SlotContent;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import it.unimi.dsi.fastutil.floats.FloatList;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public class DeployingView extends CreateView {
	private final Identifier id;
	private final List<SlotContent> results;
	private final FloatList chances;
	private final SlotContent target;
	private final SlotContent ingredient;
	private final boolean keepHeldItem;

	public DeployingView(Identifier id, ItemApplicationRecipe recipe) {
		this.id = id;
		List<ProcessingOutput> results = recipe.results();
		int size = results.size();
		this.results = new ArrayList<>(size);
		chances = new FloatArrayList(size);
		for (int i = 0; i < size; i++) {
			ProcessingOutput result = results.get(i);
			this.results.add(SlotContent.of(result.create()));
			chances.add(result.chance());
		}
		target = SlotContent.of(recipe.target());
		ingredient = SlotContent.of(recipe.ingredient());
		keepHeldItem = recipe.keepHeldItem();
	}

	public DeployingView(Identifier id, SandPaperPolishingRecipe recipe) {
		this.id = id;
		results = List.of(SlotContent.of(recipe.result()));
		chances = FloatList.of(1);
		target = SlotContent.of(recipe.ingredient());
		ingredient = SlotContent.of(AllItemTags.SANDPAPER.tag);
		keepHeldItem = true;
	}

	@Override
	public Identifier getId() {
		return id;
	}

	@Override
	public ReliableClientRecipeType getType() {
		return DeployingCategory.INSTANCE;
	}

	@Override
	public List<SlotContent> getIngredients() {
		return List.of(ingredient, target);
	}

	@Override
	public List<SlotContent> getResults() {
		return results;
	}

	@Override
	public void addSlots(SlotPlacementDefinition builder) {
		SlotBuilder slotBuilder = builder.addItemSlot(51, 7).bindSlot(ingredient).addSlotBackground(SLOT);
		if (keepHeldItem) {
			slotBuilder.addAdditionalStackModifier(NOT_CONSUMED);
		}
		builder.addItemSlot(27, 53).bindSlot(target).addSlotBackground(SLOT);
		int size = results.size();
		if (size == 1) {
			bindChanceSlot(builder.addItemSlot(132, 53).bindSlot(results.getFirst()), chances.getFloat(0));
		} else {
			for (int i = 0; i < size; i++) {
				bindChanceSlot(builder.addItemSlot(i % 2 == 0 ? 122 : 141, 53 + i / 2 * -19), chances.getFloat(i));
			}
		}
	}

	@Override
	public void renderRecipe(RecipeScreenContext context) {
		GuiGraphicsExtractor graphics = context.guiGraphics();
		AllGuiTextures.JEI_SHADOW.render(graphics, 62, 59);
		AllGuiTextures.JEI_DOWN_ARROW.render(graphics, 126, results.size() <= 2 ? 31 : 12);
		graphics.guiRenderState.addPicturesInPictureState(new DeployerRenderState(
			new Matrix3x2f(graphics.pose()),
			75,
			-8
		));
	}
}
