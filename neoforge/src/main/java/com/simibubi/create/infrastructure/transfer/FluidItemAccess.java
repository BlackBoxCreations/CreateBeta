package com.simibubi.create.infrastructure.transfer;

import java.util.ArrayDeque;
import java.util.Deque;

import net.minecraft.world.item.ItemStack;

import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStackResourceHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * The item a fluid container lives in while Create fills or empties it. Unlike NeoForge's stack access, the item may
 * change, so a bucket can become an empty bucket and Create gets the new stack back.
 */
public final class FluidItemAccess implements ItemAccess, AutoCloseable {
	private static final Deque<FluidItemAccess> POOL = new ArrayDeque<>();

	private final Slot slot = new Slot();
	private ItemStack stack = ItemStack.EMPTY;

	private FluidItemAccess() {
	}

	public static FluidItemAccess of(ItemStack stack) {
		FluidItemAccess access = POOL.pollFirst();
		if (access == null) {
			access = new FluidItemAccess();
		}
		access.stack = stack;
		return access;
	}

	public ItemStack getStack() {
		return stack;
	}

	@Override
	public void close() {
		stack = ItemStack.EMPTY;
		POOL.addLast(this);
	}

	@Override
	public ItemResource getResource() {
		return slot.getResource(0);
	}

	@Override
	public int getAmount() {
		return slot.getAmountAsInt(0);
	}

	@Override
	public int insert(ItemResource resource, int amount, TransactionContext transaction) {
		return slot.insert(0, resource, amount, transaction);
	}

	@Override
	public int extract(ItemResource resource, int amount, TransactionContext transaction) {
		return slot.extract(0, resource, amount, transaction);
	}

	private final class Slot extends ItemStackResourceHandler {
		@Override
		protected ItemStack getStack() {
			return stack;
		}

		@Override
		protected void setStack(ItemStack newStack) {
			stack = newStack;
		}
	}
}
