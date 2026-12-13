package com.simibubi.create.infrastructure.transfer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.infrastructure.fluids.FluidInventory;
import com.simibubi.create.infrastructure.fluids.FluidStack;

import it.unimi.dsi.fastutil.objects.Object2IntLinkedOpenCustomHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntSortedMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;

import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/**
 * A NeoForge fluid handler as one of Create's fluid inventories. Every change goes through the handler in a
 * transaction.
 */
public abstract class FluidInventoryWrapper<T extends FluidHandlerView, S extends FluidSlotView> implements FluidInventory {
	protected T storage;
	protected int capacity;

	public FluidInventoryWrapper(T storage) {
		this.storage = storage;
		init();
	}

	public static FluidInventory of(ResourceHandler<FluidResource> handler) {
		return new Slotted(new FluidHandlerView(handler));
	}

	@Override
	public void clearContent() {
		try (Transaction transaction = Transaction.openRoot()) {
			for (FluidSlotView view : storage.nonEmptyViews()) {
				view.extract(view.getResource(), view.getAmount(), transaction);
			}
			transaction.commit();
		}
	}

	@Override
	public int count(FluidStack stack) {
		int maxAmount = stack.getAmount();
		if (maxAmount == 0) {
			return 0;
		}
		return count(stack, maxAmount);
	}

	@Override
	public int count(FluidStack stack, int maxAmount) {
		try (Transaction transaction = Transaction.openRoot()) {
			long extract = storage.extract(
				FluidResource.of(stack.getFluid(), stack.getComponentChanges()),
				maxAmount,
				transaction
			);
			return (int) extract;
		}
	}

	@Override
	public FluidStack count(Predicate<FluidStack> predicate) {
		try (Transaction transaction = Transaction.openRoot()) {
			for (FluidSlotView view : storage.nonEmptyViews()) {
				FluidResource variant = view.getResource();
				FluidStack stack = FluidResources.cachedStack(variant);
				if (predicate.test(stack)) {
					long extract = view.extract(variant, view.getAmount(), transaction);
					if (extract == 0) {
						continue;
					}
					return stack.directCopy((int) extract);
				}
			}
		}
		return FluidStack.EMPTY;
	}

	@Override
	public FluidStack count(Predicate<FluidStack> predicate, int maxAmount) {
		if (maxAmount == 0) {
			return FluidStack.EMPTY;
		}
		try (Transaction transaction = Transaction.openRoot()) {
			for (FluidSlotView view : storage.nonEmptyViews()) {
				FluidResource variant = view.getResource();
				FluidStack stack = FluidResources.cachedStack(variant);
				if (predicate.test(stack)) {
					long extract = storage.extract(variant, maxAmount, transaction);
					if (extract == 0) {
						continue;
					}
					return stack.directCopy((int) extract);
				}
			}
		}
		return FluidStack.EMPTY;
	}

	@Override
	public FluidStack countAny() {
		try (Transaction transaction = Transaction.openRoot()) {
			for (FluidSlotView view : storage.nonEmptyViews()) {
				FluidResource variant = view.getResource();
				FluidStack stack = FluidResources.cachedStack(variant);
				long extract = view.extract(variant, view.getAmount(), transaction);
				if (extract == 0) {
					continue;
				}
				return stack.directCopy((int) extract);
			}
		}
		return FluidStack.EMPTY;
	}

	@Override
	public FluidStack countAny(int maxAmount) {
		if (maxAmount == 0) {
			return FluidStack.EMPTY;
		}
		try (Transaction transaction = Transaction.openRoot()) {
			for (FluidSlotView view : storage.nonEmptyViews()) {
				FluidResource variant = view.getResource();
				FluidStack stack = FluidResources.cachedStack(variant);
				long extract = storage.extract(variant, maxAmount, transaction);
				if (extract == 0) {
					continue;
				}
				return stack.directCopy((int) extract);
			}
		}
		return FluidStack.EMPTY;
	}

	@Override
	public int countSpace(FluidStack stack) {
		int maxAmount = stack.getAmount();
		if (maxAmount == 0) {
			return 0;
		}
		return countSpace(stack, maxAmount);
	}

	@Override
	public int countSpace(FluidStack stack, int maxAmount) {
		try (Transaction transaction = Transaction.openRoot()) {
			long insert = storage.insert(
				FluidResource.of(stack.getFluid(), stack.getComponentChanges()),
				maxAmount,
				transaction
			);
			return (int) insert;
		}
	}

	@Override
	public boolean countSpace(List<FluidStack> stacks) {
		int listSize = stacks.size();
		if (listSize == 0) {
			return true;
		}
		if (listSize == 1) {
			FluidStack stack = stacks.getFirst();
			int amount = stack.getAmount();
			return countSpace(stack, amount) == amount;
		}
		Object2IntLinkedOpenCustomHashMap<FluidStack> map = new Object2IntLinkedOpenCustomHashMap<>(
			FLUID_STACK_HASH_STRATEGY);
		for (FluidStack stack : stacks) {
			map.merge(stack, stack.getAmount(), Integer::sum);
		}
		Object2IntSortedMap.FastSortedEntrySet<FluidStack> entries = map.object2IntEntrySet();
		if (entries.size() == 1) {
			Object2IntMap.Entry<FluidStack> entry = entries.first();
			FluidStack stack = entry.getKey();
			int amount = entry.getIntValue();
			return countSpace(stack, amount) == amount;
		}
		try (Transaction transaction = Transaction.openRoot()) {
			ObjectIterator<Object2IntMap.Entry<FluidStack>> iterator = entries.fastIterator();
			do {
				Object2IntMap.Entry<FluidStack> entry = iterator.next();
				FluidStack stack = entry.getKey();
				int amount = entry.getIntValue();
				long insert = storage.insert(
					FluidResource.of(stack.getFluid(), stack.getComponentChanges()),
					amount,
					transaction
				);
				if (insert < amount) {
					return false;
				}
			} while (iterator.hasNext());
			return true;
		}
	}

	@Override
	public int extract(FluidStack stack) {
		int maxAmount = stack.getAmount();
		if (maxAmount == 0) {
			return 0;
		}
		return extract(stack, maxAmount);
	}

	@Override
	public int extract(FluidStack stack, int maxAmount) {
		try (Transaction transaction = Transaction.openRoot()) {
			long extract = storage.extract(
				FluidResource.of(stack.getFluid(), stack.getComponentChanges()),
				maxAmount,
				transaction
			);
			transaction.commit();
			return (int) extract;
		}
	}

	@Override
	public FluidStack extract(Predicate<FluidStack> predicate) {
		try (Transaction transaction = Transaction.openRoot()) {
			for (FluidSlotView view : storage.nonEmptyViews()) {
				FluidResource variant = view.getResource();
				FluidStack stack = FluidResources.cachedStack(variant);
				if (predicate.test(stack)) {
					long extract = view.extract(variant, view.getAmount(), transaction);
					if (extract == 0) {
						continue;
					}
					transaction.commit();
					return stack.directCopy((int) extract);
				}
			}
		}
		return FluidStack.EMPTY;
	}

	@Override
	public FluidStack extract(Predicate<FluidStack> predicate, int maxAmount) {
		if (maxAmount == 0) {
			return FluidStack.EMPTY;
		}
		try (Transaction transaction = Transaction.openRoot()) {
			for (FluidSlotView view : storage.nonEmptyViews()) {
				FluidResource variant = view.getResource();
				FluidStack stack = FluidResources.cachedStack(variant);
				if (predicate.test(stack)) {
					long extract = storage.extract(variant, maxAmount, transaction);
					if (extract == 0) {
						continue;
					}
					transaction.commit();
					return stack.directCopy((int) extract);
				}
			}
		}
		return FluidStack.EMPTY;
	}

	@Override
	public FluidStack extractAny() {
		try (Transaction transaction = Transaction.openRoot()) {
			for (FluidSlotView view : storage.nonEmptyViews()) {
				FluidResource variant = view.getResource();
				long extract = view.extract(variant, view.getAmount(), transaction);
				if (extract == 0) {
					continue;
				}
				transaction.commit();
				return FluidResources.cachedStack(variant).directCopy((int) extract);
			}
		}
		return FluidStack.EMPTY;
	}

	@Override
	public FluidStack extractAny(int maxAmount) {
		if (maxAmount == 0) {
			return FluidStack.EMPTY;
		}
		try (Transaction transaction = Transaction.openRoot()) {
			for (FluidSlotView view : storage.nonEmptyViews()) {
				FluidResource variant = view.getResource();
				long extract = view.extract(variant, maxAmount, transaction);
				if (extract == 0) {
					continue;
				}
				transaction.commit();
				return FluidResources.cachedStack(variant).directCopy((int) extract);
			}
		}
		return FluidStack.EMPTY;
	}

	@Override
	public int forceInsert(FluidStack stack) {
		return insert(stack);
	}

	@Override
	public int forceInsert(FluidStack stack, int maxAmount) {
		return insert(stack, maxAmount);
	}

	@Override
	public boolean forcePreciseInsert(FluidStack stack) {
		return preciseInsert(stack);
	}

	@Override
	public boolean forcePreciseInsert(FluidStack stack, int maxAmount) {
		return preciseInsert(stack, maxAmount);
	}

	@Override
	public int getMaxAmountPerStack() {
		return capacity;
	}

	@Nullable
	protected abstract S getSlot(int slot);

	@Override
	public FluidStack getStack(int slot) {
		if (slot >= size()) {
			return FluidStack.EMPTY;
		}
		FluidSlotView view = getSlot(slot);
		if (view == null) {
			return FluidStack.EMPTY;
		}
		FluidResource variant = view.getResource();
		return new FluidStack(variant.value(), view.getAmount(), variant.getComponentsPatch());
	}

	protected void init() {
		int max = 0;
		for (FluidSlotView view : storage) {
			long capacity = view.getCapacity();
			if (max < capacity) {
				max = (int) capacity;
			}
		}
		capacity = max;
	}

	protected abstract void insert(S view, FluidResource variant, int amount, Transaction transaction);

	@Override
	public int insert(FluidStack stack) {
		int maxAmount = stack.getAmount();
		if (maxAmount == 0) {
			return 0;
		}
		return insert(stack, maxAmount);
	}

	@Override
	public int insert(FluidStack stack, int maxAmount) {
		try (Transaction transaction = Transaction.openRoot()) {
			long insert = storage.insert(
				FluidResource.of(stack.getFluid(), stack.getComponentChanges()),
				maxAmount,
				transaction
			);
			transaction.commit();
			return (int) insert;
		}
	}

	@Override
	public List<FluidStack> insert(List<FluidStack> stacks) {
		int listSize = stacks.size();
		if (listSize == 0) {
			return stacks;
		}
		if (listSize == 1) {
			FluidStack stack = stacks.getFirst();
			int amount = stack.getAmount();
			int insert = insert(stacks.getFirst());
			if (amount == insert) {
				return List.of();
			}
			if (insert == 0) {
				return stacks;
			}
			return List.of(stack.directCopy(amount - insert));
		}
		Object2IntLinkedOpenCustomHashMap<FluidStack> map = new Object2IntLinkedOpenCustomHashMap<>(
			FLUID_STACK_HASH_STRATEGY);
		for (FluidStack stack : stacks) {
			map.merge(stack, stack.getAmount(), Integer::sum);
		}
		Object2IntSortedMap.FastSortedEntrySet<FluidStack> entries = map.object2IntEntrySet();
		if (entries.size() == 1) {
			Object2IntMap.Entry<FluidStack> entry = entries.first();
			FluidStack stack = entry.getKey();
			int amount = entry.getIntValue();
			int insert = insert(stack, amount);
			if (amount == insert) {
				return List.of();
			}
			if (insert == 0) {
				return stacks;
			}
			return List.of(stack.directCopy(amount - insert));
		}
		try (Transaction transaction = Transaction.openRoot()) {
			boolean dirty = false;
			ObjectIterator<Object2IntMap.Entry<FluidStack>> iterator = entries.fastIterator();
			do {
				Object2IntMap.Entry<FluidStack> entry = iterator.next();
				FluidStack stack = entry.getKey();
				int amount = entry.getIntValue();
				long insert = storage.insert(
					FluidResource.of(stack.getFluid(), stack.getComponentChanges()),
					amount,
					transaction
				);
				if (insert == amount) {
					iterator.remove();
					if (entries.isEmpty()) {
						transaction.commit();
						return List.of();
					}
					dirty = true;
				} else if (insert != 0) {
					entry.setValue(amount - (int) insert);
					dirty = true;
				}
			} while (iterator.hasNext());
			if (dirty) {
				List<FluidStack> result = new ArrayList<>();
				for (Object2IntMap.Entry<FluidStack> entry : entries) {
					FluidStack stack = entry.getKey();
					int amount = entry.getIntValue();
					if (stack.getAmount() == amount) {
						result.add(stack);
					} else {
						result.add(stack.directCopy(amount));
					}
				}
				transaction.commit();
				return result;
			}
			return stacks;
		}
	}

	@Override
	public int insertExist(FluidStack stack) {
		if (stack.isEmpty()) {
			return 0;
		}
		try (Transaction transaction = Transaction.openRoot()) {
			long insert = storage.insert(
				FluidResource.of(stack.getFluid(), stack.getComponentChanges()),
				stack.getAmount(),
				transaction
			);
			transaction.commit();
			return (int) insert;
		}
	}

	@Override
	public boolean isEmpty() {
		for (FluidSlotView _ : storage.nonEmptyViews()) {
			return false;
		}
		return true;
	}

	@Override
	public java.util.Iterator<FluidStack> iterator() {
		return storage.supportsExtraction() ? new Iterator(storage) : Collections.emptyIterator();
	}

	@Override
	public boolean preciseExtract(FluidStack stack) {
		if (stack.isEmpty()) {
			return true;
		}
		try (Transaction transaction = Transaction.openRoot()) {
			int amount = stack.getAmount();
			long extract = storage.extract(
				FluidResource.of(stack.getFluid(), stack.getComponentChanges()),
				amount,
				transaction
			);
			if (extract < amount) {
				return false;
			}
			transaction.commit();
			return true;
		}
	}

	@Override
	public FluidStack preciseExtract(Predicate<FluidStack> predicate, int maxAmount) {
		if (maxAmount == 0) {
			return FluidStack.EMPTY;
		}
		try (Transaction transaction = Transaction.openRoot()) {
			for (FluidSlotView view : storage.nonEmptyViews()) {
				FluidResource variant = view.getResource();
				FluidStack stack = FluidResources.cachedStack(variant);
				if (predicate.test(stack)) {
					long extract = storage.extract(variant, maxAmount, transaction);
					if (extract == 0) {
						continue;
					}
					if (extract == maxAmount) {
						transaction.commit();
						return stack.directCopy(maxAmount);
					}
				}
			}
		}
		return FluidStack.EMPTY;
	}

	@Override
	public boolean preciseInsert(FluidStack stack) {
		int maxAmount = stack.getAmount();
		if (maxAmount == 0) {
			return true;
		}
		return preciseInsert(stack, maxAmount);
	}

	@Override
	public boolean preciseInsert(FluidStack stack, int maxAmount) {
		try (Transaction transaction = Transaction.openRoot()) {
			long insert = storage.insert(
				FluidResource.of(stack.getFluid(), stack.getComponentChanges()),
				maxAmount,
				transaction
			);
			if (insert < maxAmount) {
				return false;
			}
			transaction.commit();
			return true;
		}
	}

	@Override
	public boolean preciseInsert(List<FluidStack> stacks) {
		int listSize = stacks.size();
		if (listSize == 0) {
			return true;
		}
		if (listSize == 1) {
			return preciseInsert(stacks.getFirst());
		}
		Object2IntLinkedOpenCustomHashMap<FluidStack> map = new Object2IntLinkedOpenCustomHashMap<>(
			FLUID_STACK_HASH_STRATEGY);
		for (FluidStack stack : stacks) {
			map.merge(stack, stack.getAmount(), Integer::sum);
		}
		Object2IntSortedMap.FastSortedEntrySet<FluidStack> entries = map.object2IntEntrySet();
		if (entries.size() == 1) {
			Object2IntMap.Entry<FluidStack> entry = entries.first();
			return preciseInsert(entry.getKey(), entry.getIntValue());
		}
		try (Transaction transaction = Transaction.openRoot()) {
			ObjectIterator<Object2IntMap.Entry<FluidStack>> iterator = entries.fastIterator();
			do {
				Object2IntMap.Entry<FluidStack> entry = iterator.next();
				FluidStack stack = entry.getKey();
				int amount = entry.getIntValue();
				long insert = storage.insert(
					FluidResource.of(stack.getFluid(), stack.getComponentChanges()),
					amount,
					transaction
				);
				if (insert < amount) {
					return false;
				}
			} while (iterator.hasNext());
			transaction.commit();
			return true;
		}
	}

	@Override
	public FluidStack removeStack(int slot) {
		if (slot >= size()) {
			return FluidStack.EMPTY;
		}
		FluidSlotView view = getSlot(slot);
		if (view == null) {
			return FluidStack.EMPTY;
		}
		FluidResource variant = view.getResource();
		long amount = view.getAmount();
		if (variant.isEmpty() || amount == 0) {
			return FluidStack.EMPTY;
		}
		try (Transaction transaction = Transaction.openRoot()) {
			amount = view.extract(variant, amount, transaction);
			transaction.commit();
		}
		return new FluidStack(variant.value(), amount, variant.getComponentsPatch());
	}

	@Override
	public FluidStack removeStack(int slot, int amount) {
		if (slot >= size()) {
			return FluidStack.EMPTY;
		}
		FluidSlotView view = getSlot(slot);
		if (view == null) {
			return FluidStack.EMPTY;
		}
		FluidResource variant = view.getResource();
		if (variant.isEmpty() || view.getAmount() == 0) {
			return FluidStack.EMPTY;
		}
		try (Transaction transaction = Transaction.openRoot()) {
			amount = (int) view.extract(variant, amount, transaction);
			transaction.commit();
		}
		return new FluidStack(variant.value(), amount, variant.getComponentsPatch());
	}

	@Override
	public void setStack(int slot, FluidStack stack) {
		if (slot >= size()) {
			return;
		}
		S view = getSlot(slot);
		if (view == null) {
			return;
		}
		FluidResource variant = view.getResource();
		try (Transaction transaction = Transaction.openRoot()) {
			if (variant.isEmpty() || view.getAmount() == 0) {
				if (stack.isEmpty()) {
					return;
				}
				insert(
					view,
					FluidResource.of(stack.getFluid(), stack.getComponentChanges()),
					stack.getAmount(),
					transaction
				);
			} else if (FluidResources.matches(variant, stack)) {
				int amount = stack.getAmount();
				int targetAmount = (int) view.getAmount();
				if (amount == targetAmount) {
					return;
				}
				int change = targetAmount - amount;
				if (amount < targetAmount) {
					insert(view, variant, change, transaction);
				} else {
					view.extract(variant, change, transaction);
				}
			} else {
				view.extract(variant, view.getAmount(), transaction);
				insert(
					view,
					FluidResource.of(stack.getFluid(), stack.getComponentChanges()),
					stack.getAmount(),
					transaction
				);
			}
			transaction.commit();
		}
	}

	@Override
	public Stream<FluidStack> stream() {
		return storage.supportsExtraction() ? FluidInventory.super.stream() : Stream.empty();
	}

	protected static class Slotted extends FluidInventoryWrapper<FluidHandlerView, FluidSlotView> {
		public Slotted(FluidHandlerView storage) {
			super(storage);
		}

		@Override
		protected FluidSlotView getSlot(int slot) {
			return storage.getSlot(slot);
		}

		@Override
		protected void insert(
			FluidSlotView view,
			FluidResource variant,
			int amount,
			Transaction transaction
		) {
			view.insert(variant, amount, transaction);
		}

		@Override
		public int insertExist(FluidStack stack) {
			if (stack.isEmpty()) {
				return 0;
			}
			try (Transaction transaction = Transaction.openRoot()) {
				List<FluidSlotView> emptys = new ArrayList<>();
				FluidResource variant = FluidResource.of(stack.getFluid(), stack.getComponentChanges());
				int maxAmount = stack.getAmount();
				long remaining = maxAmount;
				for (int i = 0, size = storage.getSlotCount(); i < size; i++) {
					FluidSlotView target = storage.getSlot(i);
					if (target.getAmount() == 0 || target.isResourceBlank()) {
						emptys.add(target);
					} else {
						long insert = target.insert(variant, remaining, transaction);
						if (insert == remaining) {
							transaction.commit();
							return maxAmount;
						}
						remaining -= insert;
					}
				}
				for (FluidSlotView target : emptys) {
					long insert = target.insert(variant, remaining, transaction);
					if (insert == remaining) {
						transaction.commit();
						return maxAmount;
					}
					remaining -= insert;
				}
				transaction.commit();
				return maxAmount - (int) remaining;
			}
		}

		@Override
		public int size() {
			return storage.getSlotCount();
		}
	}

	static class Iterator implements java.util.Iterator<FluidStack> {
		private final java.util.Iterator<FluidSlotView> iterator;

		public Iterator(FluidHandlerView storage) {
			iterator = storage.iterator();
		}

		@Override
		public boolean hasNext() {
			return iterator.hasNext();
		}

		@Override
		public FluidStack next() {
			FluidSlotView view = iterator.next();
			FluidResource variant = view.getResource();
			return new FluidStack(variant.value(), view.getAmount(), variant.getComponentsPatch());
		}
	}
}
