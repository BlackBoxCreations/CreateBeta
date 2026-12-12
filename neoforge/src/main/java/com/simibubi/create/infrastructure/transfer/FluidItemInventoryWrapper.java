package com.simibubi.create.infrastructure.transfer;

import java.util.ArrayDeque;
import java.util.Deque;

import com.simibubi.create.infrastructure.fluids.FluidItemInventory;
import com.simibubi.create.infrastructure.fluids.FluidStack;

import net.minecraft.world.item.ItemStack;

import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public class FluidItemInventoryWrapper extends FluidInventoryWrapper<FluidHandlerView, FluidSlotView> implements FluidItemInventory {
	private static final Deque<FluidItemInventoryWrapper> POOL = new ArrayDeque<>();
	private FluidItemAccess context;
	private int size;

	private FluidItemInventoryWrapper(FluidHandlerView storage) {
		super(storage);
	}

	public static FluidItemInventory of(ResourceHandler<FluidResource> handler, FluidItemAccess context) {
		FluidItemInventoryWrapper inventory = POOL.pollFirst();
		FluidHandlerView storage = new FluidHandlerView(handler);
		if (inventory == null) {
			inventory = new FluidItemInventoryWrapper(storage);
		} else {
			inventory.storage = storage;
			inventory.init();
		}
		inventory.context = context;
		return inventory;
	}

	@Override
	public void close() {
		context.close();
		storage = null;
		context = null;
		POOL.addLast(this);
	}

	@Override
	public ItemStack getContainer() {
		return context.getStack();
	}

	@Override
	public boolean isEmpty() {
		return context.getStack().isEmpty();
	}

	@Override
	public int size() {
		return size;
	}

	@Override
	public int insert(FluidStack stack) {
		if (!storage.supportsInsertion()) {
			return 0;
		}
		return super.insert(stack);
	}

	@Override
	public int insert(FluidStack stack, int maxAmount) {
		if (!storage.supportsInsertion()) {
			return 0;
		}
		return super.insert(stack, maxAmount);
	}

	@Override
	public boolean preciseInsert(FluidStack stack) {
		if (!storage.supportsInsertion()) {
			return false;
		}
		return super.preciseInsert(stack);
	}

	@Override
	public int extract(FluidStack stack) {
		if (!storage.supportsExtraction()) {
			return 0;
		}
		return super.extract(stack);
	}

	@Override
	public int extract(FluidStack stack, int maxAmount) {
		if (!storage.supportsExtraction()) {
			return 0;
		}
		return super.extract(stack, maxAmount);
	}

	@Override
	public FluidStack extractAny(int maxAmount) {
		if (!storage.supportsExtraction()) {
			return FluidStack.EMPTY;
		}
		return super.extractAny(maxAmount);
	}

	@Override
	public boolean preciseExtract(FluidStack stack) {
		if (!storage.supportsExtraction()) {
			return false;
		}
		return super.preciseExtract(stack);
	}

	@Override
	public int count(FluidStack stack) {
		if (!storage.supportsExtraction()) {
			return 0;
		}
		return super.count(stack);
	}

	@Override
	public int count(FluidStack stack, int maxAmount) {
		if (!storage.supportsExtraction()) {
			return 0;
		}
		return super.count(stack, maxAmount);
	}

	@Override
	public int countSpace(FluidStack stack) {
		if (!storage.supportsInsertion()) {
			return 0;
		}
		return super.countSpace(stack);
	}

	@Override
	public int countSpace(FluidStack stack, int maxAmount) {
		if (!storage.supportsInsertion()) {
			return 0;
		}
		return super.countSpace(stack, maxAmount);
	}

	@Override
	public FluidStack removeStack(int slot) {
		if (!storage.supportsExtraction()) {
			return FluidStack.EMPTY;
		}
		return super.removeStack(slot);
	}

	@Override
	public FluidStack removeStack(int slot, int amount) {
		if (!storage.supportsExtraction()) {
			return FluidStack.EMPTY;
		}
		return super.removeStack(slot, amount);
	}

	@Override
	protected void insert(FluidSlotView view, FluidResource variant, int amount, Transaction transaction) {
		storage.insert(variant, amount, transaction);
	}

	@Override
	protected FluidSlotView getSlot(int slot) {
		return storage.getSlot(slot);
	}

	@Override
	protected void init() {
		size = storage.getSlotCount();
		super.init();
	}
}
