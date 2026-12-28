package com.simibubi.create.api.behaviour.display;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.google.common.collect.ImmutableList;
import com.simibubi.create.AllDisplaySources;
import com.simibubi.create.Create;
import com.simibubi.create.api.registry.CreateBuiltInRegistries;
import com.simibubi.create.api.registry.SimpleRegistry;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayBoardTarget;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import com.simibubi.create.content.trains.display.FlapDisplayBlockEntity;
import com.simibubi.create.content.trains.display.FlapDisplayLayout;

import net.createmod.catnip.nbt.NBTProcessors;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class DisplaySource {
	public static final SimpleRegistry.Multi<Block, DisplaySource> BY_BLOCK = SimpleRegistry.Multi.create();
	public static final SimpleRegistry.Multi<BlockEntityType<?>, DisplaySource> BY_BLOCK_ENTITY = SimpleRegistry.Multi.create();

	public static final List<MutableComponent> EMPTY = ImmutableList.of(Component.empty());
	public static final MutableComponent EMPTY_LINE = Component.empty();
	public static final MutableComponent WHITESPACE = CommonComponents.space();
	public @Nullable Object attachRender;

	@SuppressWarnings("unchecked")
	@Nullable
	public <T> T getAttachRender() {
		return (T) attachRender;
	}

	public abstract List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats);

	public void transferData(DisplayLinkContext context, DisplayTarget activeTarget, int line) {
		DisplayTargetStats stats = activeTarget.provideStats(context);

		if (activeTarget instanceof DisplayBoardTarget fddt) {
			List<List<MutableComponent>> flapDisplayText = provideFlapDisplayText(context, stats);
			fddt.acceptFlapText(line, flapDisplayText, context);
		}

		List<MutableComponent> text = provideText(context, stats);
		if (text.isEmpty()) {
			text = EMPTY;
		}

		if (activeTarget.requiresComponentSanitization()) {
			for (MutableComponent component : text) {
				if (NBTProcessors.textComponentHasClickEvent(component)) {
					return;
				}
			}
		}

		activeTarget.acceptText(line, text, context);
	}

	public void onSignalReset(DisplayLinkContext context) {
	}

	public void populateData(DisplayLinkContext context) {
	}

	public int getPassiveRefreshTicks() {
		return 100;
	}

	public boolean shouldPassiveReset() {
		return true;
	}

	protected final Identifier getId() {
		return CreateBuiltInRegistries.DISPLAY_SOURCE.getKey(this);
	}

	protected String getTranslationKey() {
		return getId().getPath();
	}

	public Component getName() {
		return Component.translatable(getId().getNamespace() + ".display_source." + getTranslationKey());
	}

	public void loadFlapDisplayLayout(
		DisplayLinkContext context,
		FlapDisplayBlockEntity flapDisplay,
		FlapDisplayLayout layout,
		int lineIndex
	) {
		loadFlapDisplayLayout(context, flapDisplay, layout);
	}

	public void loadFlapDisplayLayout(
		DisplayLinkContext context,
		FlapDisplayBlockEntity flapDisplay,
		FlapDisplayLayout layout
	) {
		if (!layout.isLayout("Default")) {
			layout.loadDefault(flapDisplay.getMaxCharCount());
		}
	}

	public List<List<MutableComponent>> provideFlapDisplayText(DisplayLinkContext context, DisplayTargetStats stats) {
		return provideText(context, stats).stream().map(Arrays::asList).toList();
	}

	/**
	 * Get the DisplaySource with the given ID, accounting for legacy names.
	 */
	@Nullable
	public static DisplaySource get(@Nullable Identifier id) {
		if (id == null) {
			return null;
		}
		if (id.getNamespace().equals(Create.ID) && AllDisplaySources.LEGACY_NAMES.containsKey(id.getPath())) {
			return AllDisplaySources.LEGACY_NAMES.get(id.getPath());
		}
		return CreateBuiltInRegistries.DISPLAY_SOURCE.getValue(id);
	}

	/**
	 * Get all DisplaySources applicable to the block at the given location, checking both the Block and BlockEntity.
	 * Returns an empty list if none are present, not null.
	 */
	public static List<DisplaySource> getAll(LevelAccessor level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		List<DisplaySource> byBlock = BY_BLOCK.get(state);

		BlockEntity be = level.getBlockEntity(pos);
		if (be == null) {
			return byBlock;
		}

		List<DisplaySource> byBe = BY_BLOCK_ENTITY.get(be.getType());

		if (byBlock.isEmpty()) {
			if (byBe.isEmpty()) {
				return List.of();
			}
			return byBe;
		}
		if (byBe.isEmpty()) {
			return byBlock;
		}
		List<DisplaySource> combined = new ArrayList<>(byBlock);
		combined.addAll(byBe);
		return combined;
	}
}
