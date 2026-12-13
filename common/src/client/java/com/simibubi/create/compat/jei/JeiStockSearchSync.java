package com.simibubi.create.compat.jei;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.content.logistics.stockTicker.StockSearchSync;

import mezz.jei.api.runtime.IIngredientFilter;
import mezz.jei.api.runtime.IIngredientListOverlay;

public record JeiStockSearchSync(IIngredientFilter filter, IIngredientListOverlay overlay) implements StockSearchSync {
	@Override
	public boolean slotSync() {
		return false;
	}

	@Override
	public void set(String value) {
		filter.setFilterText(value);
	}

	@Nullable
	@Override
	public String get(boolean force) {
		if (force || overlay.hasKeyboardFocus()) {
			return filter.getFilterText();
		}
		return null;
	}
}
