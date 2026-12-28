package com.simibubi.create.content.logistics.stockTicker;

import java.util.Locale;

import com.simibubi.create.infrastructure.config.AllConfigsClient;

import net.createmod.catnip.config.ConfigBase.ConfigEnum;
import net.minecraft.util.StringRepresentable;

public enum SearchSyncMode implements StringRepresentable {
	SYNC_BOTH,
	SYNC_FROM_JEI,
	SYNC_FROM_STOCK_KEEPER,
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
