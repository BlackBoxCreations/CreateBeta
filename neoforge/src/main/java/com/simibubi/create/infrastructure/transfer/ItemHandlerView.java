package com.simibubi.create.infrastructure.transfer;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * A NeoForge item handler seen through the operations Create's inventory wrapper uses on Fabric. Every NeoForge
 * handler is slotted and accepts both insertion and extraction, so those questions always answer yes.
 */
public final class ItemHandlerView implements Iterable<ItemSlotView> {
	private final ResourceHandler<ItemResource> handler;
	private ItemSlotView[] slots = new ItemSlotView[0];

	public ItemHandlerView(ResourceHandler<ItemResource> handler) {
		this.handler = handler;
	}

	static int clamp(long amount) {
		return (int) Math.min(amount, Integer.MAX_VALUE);
	}

	public ResourceHandler<ItemResource> handler() {
		return handler;
	}

	public int getSlotCount() {
		return handler.size();
	}

	public ItemSlotView getSlot(int index) {
		if (index >= slots.length) {
			int size = Math.max(index + 1, handler.size());
			ItemSlotView[] grown = new ItemSlotView[size];
			System.arraycopy(slots, 0, grown, 0, slots.length);
			slots = grown;
		}
		ItemSlotView slot = slots[index];
		if (slot == null) {
			slot = slots[index] = new ItemSlotView(handler, index);
		}
		return slot;
	}

	public boolean supportsInsertion() {
		return true;
	}

	public boolean supportsExtraction() {
		return true;
	}

	public long insert(ItemResource resource, long amount, TransactionContext transaction) {
		return handler.insert(resource, clamp(amount), transaction);
	}

	public long extract(ItemResource resource, long amount, TransactionContext transaction) {
		return handler.extract(resource, clamp(amount), transaction);
	}

	@Override
	public Iterator<ItemSlotView> iterator() {
		int size = handler.size();
		List<ItemSlotView> all = new ArrayList<>(size);
		for (int i = 0; i < size; i++) {
			all.add(getSlot(i));
		}
		return all.iterator();
	}

	/**
	 * The slots holding something right now.
	 */
	public Iterable<ItemSlotView> nonEmptyViews() {
		int size = handler.size();
		List<ItemSlotView> filled = new ArrayList<>(size);
		for (int i = 0; i < size; i++) {
			if (handler.getAmountAsLong(i) > 0 && !handler.getResource(i).isEmpty()) {
				filled.add(getSlot(i));
			}
		}
		return filled;
	}
}
