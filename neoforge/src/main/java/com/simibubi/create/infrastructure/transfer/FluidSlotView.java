package com.simibubi.create.infrastructure.transfer;

import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * One slot of a NeoForge fluid handler, with the same operations as a slot view on Fabric, so Create's wrappers read
 * the same on both loaders.
 */
public final class FluidSlotView {
	private final ResourceHandler<FluidResource> handler;
	private final int index;

	FluidSlotView(ResourceHandler<FluidResource> handler, int index) {
		this.handler = handler;
		this.index = index;
	}

	public FluidResource getResource() {
		return handler.getResource(index);
	}

	public long getAmount() {
		return handler.getAmountAsLong(index);
	}

	public long getCapacity() {
		return handler.getCapacityAsLong(index, getResource());
	}

	public boolean isResourceBlank() {
		return getResource().isEmpty();
	}

	public long insert(FluidResource resource, long amount, TransactionContext transaction) {
		return handler.insert(index, resource, FluidHandlerView.clamp(amount), transaction);
	}

	public long extract(FluidResource resource, long amount, TransactionContext transaction) {
		return handler.extract(index, resource, FluidHandlerView.clamp(amount), transaction);
	}
}
