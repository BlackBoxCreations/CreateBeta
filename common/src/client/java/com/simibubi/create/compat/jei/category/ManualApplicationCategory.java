package com.simibubi.create.compat.jei.category;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.joml.Matrix3x2f;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.compat.jei.CreateCategory;
import com.simibubi.create.compat.jei.JeiClientPlugin;
import com.simibubi.create.compat.jei.renderer.IconRenderer;
import com.simibubi.create.content.kinetics.deployer.ManualApplicationRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.gui.render.ManualBlockRenderState;
import com.simibubi.create.foundation.utility.CreateLang;
import com.simibubi.create.infrastructure.config.AllConfigs;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Holder;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BlockTransformers;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.blockpredicates.MatchingBlocksPredicate;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.CopyPropertiesProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.SimpleStateProvider;

public class ManualApplicationCategory extends CreateCategory<RecipeHolder<ManualApplicationRecipe>> {
	private static final String STRIPPING_SUFFIX = "_via_vanilla_stripping";

	public static List<RecipeHolder<ManualApplicationRecipe>> getRecipes(RecipeMap preparedRecipes) {
		List<RecipeHolder<ManualApplicationRecipe>> recipes = new ArrayList<>(preparedRecipes.byType(AllRecipeTypes.ITEM_APPLICATION));
		if (AllConfigs.server().recipes.displayLogStrippingRecipes.get()) {
			recipes.addAll(logStrippingRecipes());
		}
		return recipes;
	}

	/**
	 * Shows the axe's log stripping as item application, read from the game's axe block transformer so logs added by
	 * other mods show up too.
	 */
	private static List<RecipeHolder<ManualApplicationRecipe>> logStrippingRecipes() {
		ClientLevel level = Minecraft.getInstance().level;
		if (level == null) {
			return List.of();
		}
		Optional<Holder.Reference<BlockTransformer>> axe = level.registryAccess().lookupOrThrow(Registries.BLOCK_TRANSFORMER)
			.get(BlockTransformers.AXE);
		if (axe.isEmpty()) {
			return List.of();
		}
		List<RecipeHolder<ManualApplicationRecipe>> recipes = new ArrayList<>();
		Ingredient anyAxe = Ingredient.of(Items.IRON_AXE);
		for (BlockTransformer.BlockTransformData data : axe.get().value().transforms()) {
			if (!(data.blockStateProvider().value() instanceof RuleBasedStateProvider rules)) {
				continue;
			}
			for (RuleBasedStateProvider.Rule rule : rules.rules()) {
				if (!(rule.ifTrue() instanceof MatchingBlocksPredicate matching)) {
					continue;
				}
				Block stripped = providedBlock(rule.then().value());
				if (stripped == null) {
					continue;
				}
				for (Holder<Block> log : matching.blocks) {
					Item logItem = log.value().asItem();
					if (logItem == Items.AIR || !logItem.builtInRegistryHolder().is(ItemTags.LOGS)) {
						continue;
					}
					Identifier logId = BuiltInRegistries.ITEM.getKey(logItem);
					ResourceKey<Recipe<?>> id = ResourceKey.create(
						Registries.RECIPE,
						logId.withSuffix(STRIPPING_SUFFIX)
					);
					ManualApplicationRecipe recipe = new ManualApplicationRecipe(
						List.of(new ProcessingOutput(stripped, 1)),
						true,
						Ingredient.of(logItem),
						anyAxe
					);
					recipes.add(new RecipeHolder<>(id, recipe));
				}
			}
		}
		return recipes;
	}

	private static Block providedBlock(BlockStateProvider provider) {
		if (provider instanceof CopyPropertiesProvider copy) {
			provider = copy.source().value();
		}
		if (provider instanceof SimpleStateProvider simple) {
			return simple.state().getBlock();
		}
		return null;
	}

	private static ItemStack anyAxeStack() {
		ItemStack stack = new ItemStack(Items.IRON_AXE);
		stack.set(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
		stack.set(
			DataComponents.CUSTOM_NAME,
			CreateLang.translateDirect("recipe.item_application.any_axe").withStyle(style -> style.withItalic(false))
		);
		return stack;
	}

	@Override
	public IRecipeType<RecipeHolder<ManualApplicationRecipe>> getRecipeType() {
		return JeiClientPlugin.ITEM_APPLICATION;
	}

	@Override
	public Component getTitle() {
		return CreateLang.translateDirect("recipe.item_application");
	}

	@Override
	public IDrawable getIcon() {
		return new IconRenderer(AllItems.BRASS_HAND.get());
	}

	@Override
	public int getHeight() {
		return 60;
	}

	@Override
	public void setRecipe(
		IRecipeLayoutBuilder builder,
		RecipeHolder<ManualApplicationRecipe> entry,
		IFocusGroup focuses
	) {
		ManualApplicationRecipe recipe = entry.value();
		IRecipeSlotBuilder slot = builder.addInputSlot(51, 5).setBackground(SLOT, -1, -1);
		if (entry.id().identifier().getPath().endsWith(STRIPPING_SUFFIX)) {
			slot.add(anyAxeStack());
		} else {
			slot.add(recipe.ingredient());
		}
		if (recipe.keepHeldItem()) {
			slot.addRichTooltipCallback(KEEP_HELD);
		}
		builder.addInputSlot(27, 38).setSlotName("target").setBackground(SLOT, -1, -1).add(recipe.target());
		List<ProcessingOutput> results = recipe.results();
		int size = results.size();
		if (size == 1) {
			addChanceSlot(builder, 132, 38, results.getFirst());
		} else {
			for (int i = 0; i < size; i++) {
				addChanceSlot(builder, i % 2 == 0 ? 132 : 151, 38 + i / 2 * -19, results.get(i));
			}
		}
	}

	@Override
	public void draw(
		RecipeHolder<ManualApplicationRecipe> entry,
		IRecipeSlotsView recipeSlotsView,
		GuiGraphicsExtractor graphics,
		double mouseX,
		double mouseY
	) {
		AllGuiTextures.JEI_SHADOW.render(graphics, 67, 52);
		AllGuiTextures.JEI_DOWN_ARROW.render(graphics, 79, 15);
		recipeSlotsView.findSlotByName("target").flatMap(IRecipeSlotView::getDisplayedItemStack).ifPresent(stack -> {
			if (stack.getItem() instanceof BlockItem blockItem) {
				BlockState block = blockItem.getBlock().defaultBlockState();
				graphics.guiRenderState.addPicturesInPictureState(new ManualBlockRenderState(
					new Matrix3x2f(graphics.pose()),
					block,
					79,
					34
				));
			}
		});
	}
}
