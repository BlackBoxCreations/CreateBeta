package com.simibubi.create.compat.rei;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.content.logistics.stockTicker.StockSearchSync;

import me.shedaniel.rei.api.client.gui.widgets.TextField;

public record ReiStockSearchSync(TextField search) implements StockSearchSync {
	@Override
	public boolean slotSync() {
		return false;
	}

	@Override
	public void set(String value) {
		search.setText(value);
	}

	@Nullable
	@Override
	public String get(boolean force) {
		if (force || search.isFocused()) {
			return search.getText();
		}
		return null;
	}
}
