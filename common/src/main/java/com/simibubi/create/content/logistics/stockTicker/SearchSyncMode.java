package com.simibubi.create.content.logistics.stockTicker;

import java.util.Locale;

import com.simibubi.create.infrastructure.config.AllConfigsClient;

import net.createmod.catnip.config.ConfigBase.ConfigEnum;
import net.minecraft.util.StringRepresentable;

/**
 * How the stock keeper's search box and the recipe viewer's search box follow each other.
 */
public enum SearchSyncMode implements StringRepresentable {
	/**
	 * Typing in either box fills in the other.
	 */
	SYNC_BOTH,
	/**
	 * Typing in the recipe viewer fills in the stock keeper, not the other way round.
	 */
	SYNC_FROM_JEI,
	/**
	 * Typing in the stock keeper fills in the recipe viewer, not the other way round.
	 */
	SYNC_FROM_STOCK_KEEPER,
	/**
	 * The two boxes work on their own.
	 */
	NONE;

	public boolean isBothOr(SearchSyncMode mode) {
		return this == SYNC_BOTH || this == mode;
	}

	public SearchSyncMode next() {
		SearchSyncMode[] vals = values();
		return vals[(ordinal() + 1) % vals.length];
	}

	public static void cycleConfig() {
		ConfigEnum<SearchSyncMode> modeConfig = AllConfigsClient.client().syncRecipeViewerSearch;
		modeConfig.set(modeConfig.get().next());
	}

	@Override
	public String getSerializedName() {
		return name().toLowerCase(Locale.ROOT);
	}
}
