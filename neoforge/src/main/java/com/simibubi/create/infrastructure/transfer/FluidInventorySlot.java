package com.simibubi.create.infrastructure.transfer;

import java.util.Objects;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.infrastructure.fluids.FluidStack;

import net.minecraft.core.component.DataComponentType;

import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * One slot of a Create fluid inventory, changed in transactions and put back as it was if one is cancelled.
 */
final class FluidInventorySlot extends SnapshotJournal<FluidStack> {
	private final FluidInventoryHandler handler;
	final int slot;

	FluidInventorySlot(FluidInventoryHandler handler, int slot) {
		this.handler = handler;
		this.slot = slot;
	}

	FluidStack getStack() {
		return handler.inventory.getStack(slot);
	}

	private void setStack(FluidStack stack) {
		handler.inventory.setStack(slot, stack);
	}

	FluidResource getResource() {
		FluidStack stack = getStack();
		return stack.isEmpty() ? FluidResource.EMPTY : FluidResource.of(stack.getFluid(), stack.getComponentChanges());
	}

	long getAmount() {
		return getStack().getAmount();
	}

	boolean isValid(FluidResource resource) {
		return handler.inventory.isValid(slot, FluidResources.cachedStack(resource));
	}

	long getCapacity(FluidResource resource) {
		Integer capacity = getStack().get(AllDataComponents.FLUID_MAX_CAPACITY);
		if (capacity != null) {
			return Math.min(handler.inventory.getMaxAmountPerStack(), capacity);
		}
		if (resource.isEmpty()) {
			return handler.inventory.getMaxAmountPerStack();
		}
		return handler.inventory.getMaxAmount(FluidResources.cachedStack(resource));
	}

	int insert(FluidResource resource, int amount, TransactionContext transaction) {
		TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
		if (!isValid(resource)) {
			return 0;
		}
		FluidStack currentStack = getStack();
		if (!currentStack.isEmpty() && !FluidResources.matches(resource, currentStack)) {
			return 0;
		}
		int inserted = (int) Math.min(amount, getCapacity(resource) - currentStack.getAmount());
		if (inserted <= 0) {
			return 0;
		}
		updateSnapshots(transaction);
		currentStack = getStack();
		if (currentStack.isEmpty()) {
			Integer capacity = currentStack.get(AllDataComponents.FLUID_MAX_CAPACITY);
			currentStack = new FluidStack(resource.value(), inserted, resource.getComponentsPatch());
			if (capacity != null) {
				currentStack.set(AllDataComponents.FLUID_MAX_CAPACITY, capacity);
			}
		} else {
			currentStack.increment(inserted);
		}
		setStack(currentStack);
		return inserted;
	}

	int extract(FluidResource resource, int amount, TransactionContext transaction) {
		TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
		FluidStack currentStack = getStack();
		if (!FluidResources.matches(resource, currentStack)) {
			return 0;
		}
		int extracted = Math.min(currentStack.getAmount(), amount);
		if (extracted <= 0) {
			return 0;
		}
		updateSnapshots(transaction);
		currentStack = getStack();
		currentStack.decrement(extracted);
		setStack(currentStack);
		return extracted;
	}

	@Override
	public void updateSnapshots(TransactionContext transaction) {
		handler.markDirty.updateSnapshots(transaction);
		super.updateSnapshots(transaction);
	}

	@Override
	protected FluidStack createSnapshot() {
		FluidStack original = getStack();
		setStack(original.copy());
		return original;
	}

	@Override
	protected void revertToSnapshot(FluidStack snapshot) {
		setStack(snapshot);
	}

	/**
	 * Puts the result back into the stack instance the slot had before, so anything holding on to that stack sees it.
	 */
	@Override
	protected void onRootCommit(FluidStack original) {
		FluidStack currentStack = getStack();
		if (!original.isEmpty() && original.getFluid() == currentStack.getFluid()) {
			if (!Objects.equals(original.getComponentChanges(), currentStack.getComponentChanges())) {
				for (DataComponentType<?> type : original.getComponents().keySet()) {
					original.set(type, null);
				}
				original.applyComponentsFrom(currentStack.getComponents());
			}
			original.setAmount(currentStack.getAmount());
			setStack(original);
		} else {
			original.setAmount(0);
		}
	}
}
