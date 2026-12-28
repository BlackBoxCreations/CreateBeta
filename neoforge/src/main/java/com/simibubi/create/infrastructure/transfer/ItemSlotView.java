package com.simibubi.create.infrastructure.transfer;

import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public final class ItemSlotView {
	private final ResourceHandler<ItemResource> handler;
	private final int index;

	ItemSlotView(ResourceHandler<ItemResource> handler, int index) {
		this.handler = handler;
		this.index = index;
	}

	public ItemResource getResource() {
		return handler.getResource(index);
	}

	public long getAmount() {
		return handler.getAmountAsLong(index);
	}

	public long getCapacity() {
		return handler.getCapacityAsLong(index, getResource());
	}

	public long getGeneralCapacity() {
		return handler.getCapacityAsLong(index, ItemResource.EMPTY);
	}

	public boolean isResourceBlank() {
		return getResource().isEmpty();
	}

	public long insert(ItemResource resource, long amount, TransactionContext transaction) {
		return handler.insert(index, resource, ItemHandlerView.clamp(amount), transaction);
	}

	public long extract(ItemResource resource, long amount, TransactionContext transaction) {
		return handler.extract(index, resource, ItemHandlerView.clamp(amount), transaction);
	}
}
