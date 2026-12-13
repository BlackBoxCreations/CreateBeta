package com.simibubi.create.infrastructure.transfer;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * A NeoForge fluid handler seen through the operations Create's fluid inventory wrapper uses on Fabric. Every NeoForge
 * handler is slotted and accepts both insertion and extraction, so those questions always answer yes.
 */
public final class FluidHandlerView implements Iterable<FluidSlotView> {
	private final ResourceHandler<FluidResource> handler;
	private FluidSlotView[] slots = new FluidSlotView[0];

	public FluidHandlerView(ResourceHandler<FluidResource> handler) {
		this.handler = handler;
	}

	static int clamp(long amount) {
		return (int) Math.min(amount, Integer.MAX_VALUE);
	}

	public ResourceHandler<FluidResource> handler() {
		return handler;
	}

	public int getSlotCount() {
		return handler.size();
	}

	public FluidSlotView getSlot(int index) {
		if (index >= slots.length) {
			int size = Math.max(index + 1, handler.size());
			FluidSlotView[] grown = new FluidSlotView[size];
			System.arraycopy(slots, 0, grown, 0, slots.length);
			slots = grown;
		}
		FluidSlotView slot = slots[index];
		if (slot == null) {
			slot = slots[index] = new FluidSlotView(handler, index);
		}
		return slot;
	}

	public boolean supportsInsertion() {
		return true;
	}

	public boolean supportsExtraction() {
		return true;
	}

	public long insert(FluidResource resource, long amount, TransactionContext transaction) {
		return handler.insert(resource, clamp(amount), transaction);
	}

	public long extract(FluidResource resource, long amount, TransactionContext transaction) {
		return handler.extract(resource, clamp(amount), transaction);
	}

	@Override
	public Iterator<FluidSlotView> iterator() {
		int size = handler.size();
		List<FluidSlotView> all = new ArrayList<>(size);
		for (int i = 0; i < size; i++) {
			all.add(getSlot(i));
		}
		return all.iterator();
	}

	/**
	 * The slots holding something right now.
	 */
	public Iterable<FluidSlotView> nonEmptyViews() {
		int size = handler.size();
		List<FluidSlotView> filled = new ArrayList<>(size);
		for (int i = 0; i < size; i++) {
			if (handler.getAmountAsLong(i) > 0 && !handler.getResource(i).isEmpty()) {
				filled.add(getSlot(i));
			}
		}
		return filled;
	}
}
