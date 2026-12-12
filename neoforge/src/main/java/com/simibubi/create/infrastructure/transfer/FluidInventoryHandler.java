package com.simibubi.create.infrastructure.transfer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.jspecify.annotations.Nullable;

import com.google.common.collect.MapMaker;
import com.simibubi.create.infrastructure.fluids.FluidInventory;
import com.simibubi.create.infrastructure.fluids.SidedFluidInventory;

import net.minecraft.core.Direction;

import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.RootCommitJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * A Create fluid inventory offered to other mods as a NeoForge fluid handler. The inventory is told it changed once,
 * when the outermost transaction commits.
 */
public class FluidInventoryHandler implements ResourceHandler<FluidResource> {
	private static final Map<FluidInventory, FluidInventoryHandler> WRAPPERS = new MapMaker().weakValues().makeMap();

	final FluidInventory inventory;
	final RootCommitJournal markDirty;
	private final List<FluidInventorySlot> slots = new ArrayList<>();

	private FluidInventoryHandler(FluidInventory inventory) {
		this.inventory = inventory;
		this.markDirty = new RootCommitJournal(inventory::markDirty);
	}

	public static ResourceHandler<FluidResource> of(FluidInventory inventory, @Nullable Direction side) {
		Objects.requireNonNull(inventory, "Null fluid inventory is not supported.");
		FluidInventoryHandler handler = WRAPPERS.computeIfAbsent(inventory, FluidInventoryHandler::new);
		if (side != null && inventory instanceof SidedFluidInventory sided) {
			return new Sided(handler, sided, side);
		}
		return handler;
	}

	FluidInventorySlot slot(int index) {
		while (slots.size() <= index) {
			slots.add(new FluidInventorySlot(this, slots.size()));
		}
		return slots.get(index);
	}

	@Override
	public int size() {
		return inventory.size();
	}

	@Override
	public FluidResource getResource(int index) {
		Objects.checkIndex(index, size());
		return slot(index).getResource();
	}

	@Override
	public long getAmountAsLong(int index) {
		Objects.checkIndex(index, size());
		return slot(index).getAmount();
	}

	@Override
	public long getCapacityAsLong(int index, FluidResource resource) {
		Objects.checkIndex(index, size());
		FluidInventorySlot slot = slot(index);
		return resource.isEmpty() || slot.isValid(resource) ? slot.getCapacity(resource) : 0;
	}

	@Override
	public boolean isValid(int index, FluidResource resource) {
		Objects.checkIndex(index, size());
		return slot(index).isValid(resource);
	}

	@Override
	public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
		Objects.checkIndex(index, size());
		return slot(index).insert(resource, amount, transaction);
	}

	@Override
	public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
		Objects.checkIndex(index, size());
		return slot(index).extract(resource, amount, transaction);
	}

	@Override
	public String toString() {
		return "FluidInventoryHandler[" + inventory + "]";
	}

	/**
	 * The slots one side of a sided inventory opens to, each only taking or giving what that side allows.
	 */
	private static final class Sided implements ResourceHandler<FluidResource> {
		private final FluidInventoryHandler handler;
		private final SidedFluidInventory inventory;
		private final Direction side;
		private final int[] available;

		private Sided(FluidInventoryHandler handler, SidedFluidInventory inventory, Direction side) {
			this.handler = handler;
			this.inventory = inventory;
			this.side = side;
			this.available = inventory.getAvailableSlots(side);
		}

		@Override
		public int size() {
			return available.length;
		}

		@Override
		public FluidResource getResource(int index) {
			return handler.getResource(available[index]);
		}

		@Override
		public long getAmountAsLong(int index) {
			return handler.getAmountAsLong(available[index]);
		}

		@Override
		public long getCapacityAsLong(int index, FluidResource resource) {
			return handler.getCapacityAsLong(available[index], resource);
		}

		@Override
		public boolean isValid(int index, FluidResource resource) {
			return handler.isValid(available[index], resource);
		}

		@Override
		public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
			int slot = available[index];
			if (!inventory.canInsert(slot, FluidResources.cachedStack(resource), side)) {
				return 0;
			}
			return handler.insert(slot, resource, amount, transaction);
		}

		@Override
		public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
			int slot = available[index];
			if (!inventory.canExtract(slot, FluidResources.cachedStack(resource), side)) {
				return 0;
			}
			return handler.extract(slot, resource, amount, transaction);
		}
	}
}
