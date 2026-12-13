package com.simibubi.create.infrastructure.transfer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.infrastructure.items.ItemInventory;
import com.simibubi.create.neoforge.mixin.ItemResourceAccessor;

import it.unimi.dsi.fastutil.objects.Object2IntLinkedOpenCustomHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntSortedMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/**
 * A NeoForge item handler as one of Create's inventories, so Create's machines can work with other mods' storage the
 * same way they do with their own. Every change goes through the handler in a transaction.
 */
public abstract class InventoryWrapper<T extends ItemHandlerView, S extends ItemSlotView> implements ItemInventory {
	protected T storage;
	protected int capacity;

	public InventoryWrapper(T storage) {
		this.storage = storage;
		init();
	}

	public static Container of(ResourceHandler<ItemResource> handler) {
		return new Slotted(new ItemHandlerView(handler));
	}

	@Override
	public void clearContent() {
		try (Transaction transaction = Transaction.openRoot()) {
			for (ItemSlotView view : storage.nonEmptyViews()) {
				view.extract(view.getResource(), view.getAmount(), transaction);
			}
			transaction.commit();
		}
	}

	@Override
	public int count(ItemStack stack) {
		int maxAmount = stack.getCount();
		if (maxAmount == 0) {
			return 0;
		}
		return count(stack, maxAmount);
	}

	@Override
	public int count(ItemStack stack, int maxAmount) {
		try (Transaction transaction = Transaction.openRoot()) {
			long extract = storage.extract(
				ItemResource.of(stack.getItem(), stack.getComponentsPatch()),
				maxAmount,
				transaction
			);
			return (int) extract;
		}
	}

	@Override
	public ItemStack count(Predicate<ItemStack> predicate) {
		try (Transaction transaction = Transaction.openRoot()) {
			for (ItemSlotView view : storage.nonEmptyViews()) {
				ItemResource variant = view.getResource();
				ItemStack stack = ((ItemResourceAccessor) (Object) variant).create$getInnerStack();
				if (predicate.test(stack)) {
					long extract = view.extract(variant, view.getAmount(), transaction);
					if (extract == 0) {
						continue;
					}
					return directCopy(stack, (int) extract);
				}
			}
		}
		return ItemStack.EMPTY;
	}

	@Override
	public ItemStack count(Predicate<ItemStack> predicate, int maxAmount) {
		if (maxAmount == 0) {
			return ItemStack.EMPTY;
		}
		try (Transaction transaction = Transaction.openRoot()) {
			for (ItemSlotView view : storage.nonEmptyViews()) {
				ItemResource variant = view.getResource();
				ItemStack stack = ((ItemResourceAccessor) (Object) variant).create$getInnerStack();
				if (predicate.test(stack)) {
					long extract = storage.extract(variant, maxAmount, transaction);
					if (extract == 0) {
						continue;
					}
					return directCopy(stack, (int) extract);
				}
			}
		}
		return ItemStack.EMPTY;
	}

	@Override
	public ItemStack preciseCount(Predicate<ItemStack> predicate, int maxAmount) {
		if (maxAmount == 0) {
			return ItemStack.EMPTY;
		}
		try (Transaction transaction = Transaction.openRoot()) {
			for (ItemSlotView view : storage.nonEmptyViews()) {
				ItemResource variant = view.getResource();
				ItemStack stack = ((ItemResourceAccessor) (Object) variant).create$getInnerStack();
				if (predicate.test(stack)) {
					long extract = storage.extract(variant, maxAmount, transaction);
					if (extract != maxAmount) {
						continue;
					}
					return directCopy(stack, (int) extract);
				}
			}
		}
		return ItemStack.EMPTY;
	}

	@Override
	public int countAll(Predicate<ItemStack> predicate, int maxAmount) {
		if (maxAmount == 0) {
			return 0;
		}
		long count = 0;
		try (Transaction transaction = Transaction.openRoot()) {
			for (ItemSlotView view : storage.nonEmptyViews()) {
				ItemResource variant = view.getResource();
				if (predicate.test(((ItemResourceAccessor) (Object) variant).create$getInnerStack())) {
					count += view.extract(variant, view.getAmount(), transaction);
					if (count >= maxAmount) {
						return maxAmount;
					}
				}
			}
		}
		return (int) count;
	}

	@Override
	public ItemStack countAny() {
		try (Transaction transaction = Transaction.openRoot()) {
			for (ItemSlotView view : storage.nonEmptyViews()) {
				ItemResource variant = view.getResource();
				ItemStack stack = ((ItemResourceAccessor) (Object) variant).create$getInnerStack();
				long extract = view.extract(variant, view.getAmount(), transaction);
				if (extract == 0) {
					continue;
				}
				return directCopy(stack, (int) extract);
			}
		}
		return ItemStack.EMPTY;
	}

	@Override
	public ItemStack countAny(int maxAmount) {
		if (maxAmount == 0) {
			return ItemStack.EMPTY;
		}
		try (Transaction transaction = Transaction.openRoot()) {
			for (ItemSlotView view : storage.nonEmptyViews()) {
				ItemResource variant = view.getResource();
				ItemStack stack = ((ItemResourceAccessor) (Object) variant).create$getInnerStack();
				long extract = storage.extract(variant, maxAmount, transaction);
				if (extract == 0) {
					continue;
				}
				return directCopy(stack, (int) extract);
			}
		}
		return ItemStack.EMPTY;
	}

	@Override
	public int countSpace(ItemStack stack) {
		int maxAmount = stack.getCount();
		if (maxAmount == 0) {
			return 0;
		}
		return countSpace(stack, maxAmount);
	}

	@Override
	public int countSpace(ItemStack stack, int maxAmount) {
		try (Transaction transaction = Transaction.openRoot()) {
			long insert = storage.insert(
				ItemResource.of(stack.getItem(), stack.getComponentsPatch()),
				maxAmount,
				transaction
			);
			return (int) insert;
		}
	}

	@Override
	public boolean countSpace(List<ItemStack> stacks) {
		int listSize = stacks.size();
		if (listSize == 0) {
			return true;
		}
		if (listSize == 1) {
			ItemStack stack = stacks.getFirst();
			int count = stack.getCount();
			return countSpace(stack, count) == count;
		}
		Object2IntLinkedOpenCustomHashMap<ItemStack> map = new Object2IntLinkedOpenCustomHashMap<>(
			ITEM_STACK_HASH_STRATEGY);
		for (ItemStack stack : stacks) {
			map.merge(stack, stack.getCount(), Integer::sum);
		}
		Object2IntSortedMap.FastSortedEntrySet<ItemStack> entries = map.object2IntEntrySet();
		if (entries.size() == 1) {
			Object2IntMap.Entry<ItemStack> entry = entries.first();
			ItemStack stack = entry.getKey();
			int count = entry.getIntValue();
			return countSpace(stack, count) == count;
		}
		try (Transaction transaction = Transaction.openRoot()) {
			ObjectIterator<Object2IntMap.Entry<ItemStack>> iterator = entries.fastIterator();
			do {
				Object2IntMap.Entry<ItemStack> entry = iterator.next();
				ItemStack stack = entry.getKey();
				int count = entry.getIntValue();
				long insert = storage.insert(
					ItemResource.of(stack.getItem(), stack.getComponentsPatch()),
					count,
					transaction
				);
				if (insert < count) {
					return false;
				}
			} while (iterator.hasNext());
			return true;
		}
	}

	@Override
	public int countSpace(ItemStack stack, int maxAmount, int start, int end) {
		return countSpace(stack, maxAmount);
	}

	@Override
	public boolean countSpace(List<ItemStack> stacks, int start, int end) {
		return countSpace(stacks);
	}

	@Override
	public int extract(ItemStack stack) {
		int maxAmount = stack.getCount();
		if (maxAmount == 0) {
			return 0;
		}
		return extract(stack, maxAmount);
	}

	@Override
	public int extract(ItemStack stack, int maxAmount) {
		try (Transaction transaction = Transaction.openRoot()) {
			long extract = storage.extract(
				ItemResource.of(stack.getItem(), stack.getComponentsPatch()),
				maxAmount,
				transaction
			);
			transaction.commit();
			return (int) extract;
		}
	}

	@Override
	public ItemStack extract(Predicate<ItemStack> predicate) {
		try (Transaction transaction = Transaction.openRoot()) {
			for (ItemSlotView view : storage.nonEmptyViews()) {
				ItemResource variant = view.getResource();
				ItemStack stack = ((ItemResourceAccessor) (Object) variant).create$getInnerStack();
				if (predicate.test(stack)) {
					long extract = view.extract(variant, view.getAmount(), transaction);
					if (extract == 0) {
						continue;
					}
					transaction.commit();
					return directCopy(stack, (int) extract);
				}
			}
		}
		return ItemStack.EMPTY;
	}

	@Override
	public ItemStack extract(Predicate<ItemStack> predicate, int maxAmount) {
		if (maxAmount == 0) {
			return ItemStack.EMPTY;
		}
		try (Transaction transaction = Transaction.openRoot()) {
			for (ItemSlotView view : storage.nonEmptyViews()) {
				ItemResource variant = view.getResource();
				ItemStack stack = ((ItemResourceAccessor) (Object) variant).create$getInnerStack();
				if (predicate.test(stack)) {
					long extract = storage.extract(variant, maxAmount, transaction);
					if (extract == 0) {
						continue;
					}
					transaction.commit();
					return directCopy(stack, (int) extract);
				}
			}
		}
		return ItemStack.EMPTY;
	}

	@Override
	public List<ItemStack> extract(List<ItemStack> stacks) {
		int listSize = stacks.size();
		if (listSize == 0) {
			return stacks;
		}
		if (listSize == 1) {
			ItemStack stack = stacks.getFirst();
			int count = stack.getCount();
			int extract = extract(stacks.getFirst(), count);
			if (count == extract) {
				return List.of();
			}
			if (extract == 0) {
				return stacks;
			}
			return List.of(directCopy(stack, count - extract));
		}
		Object2IntLinkedOpenCustomHashMap<ItemStack> map = new Object2IntLinkedOpenCustomHashMap<>(
			ITEM_STACK_HASH_STRATEGY);
		for (ItemStack stack : stacks) {
			map.merge(stack, stack.getCount(), Integer::sum);
		}
		Object2IntSortedMap.FastSortedEntrySet<ItemStack> entries = map.object2IntEntrySet();
		if (entries.size() == 1) {
			Object2IntMap.Entry<ItemStack> entry = entries.first();
			ItemStack stack = entry.getKey();
			int count = entry.getIntValue();
			int extract = extract(stack, count);
			if (count == extract) {
				return List.of();
			}
			if (extract == 0) {
				return stacks;
			}
			return List.of(directCopy(stack, count - extract));
		}
		try (Transaction transaction = Transaction.openRoot()) {
			boolean dirty = false;
			Map<ItemStack, ItemResource> cache = new IdentityHashMap<>();
			for (ItemSlotView view : storage.nonEmptyViews()) {
				ObjectIterator<Object2IntMap.Entry<ItemStack>> iterator = entries.fastIterator();
				do {
					Object2IntMap.Entry<ItemStack> entry = iterator.next();
					ItemStack stack = entry.getKey();
					int count = entry.getIntValue();
					ItemResource variant = cache.computeIfAbsent(stack, ItemResource::of);
					long extract = view.extract(variant, count, transaction);
					if (extract == 0) {
						continue;
					}
					if (extract == count) {
						iterator.remove();
						if (entries.isEmpty()) {
							transaction.commit();
							return List.of();
						}
					} else {
						entry.setValue(count - (int) extract);
					}
					dirty = true;
					break;
				} while (iterator.hasNext());
			}
			if (dirty) {
				List<ItemStack> result = new ArrayList<>();
				for (Object2IntMap.Entry<ItemStack> entry : entries) {
					ItemStack stack = entry.getKey();
					int count = entry.getIntValue();
					if (stack.getCount() == count) {
						result.add(stack);
					} else {
						result.add(directCopy(stack, count));
					}
				}
				transaction.commit();
				return result;
			}
			return stacks;
		}
	}

	@Override
	public ItemStack extractAny() {
		try (Transaction transaction = Transaction.openRoot()) {
			for (ItemSlotView view : storage.nonEmptyViews()) {
				ItemResource variant = view.getResource();
				long extract = view.extract(variant, view.getAmount(), transaction);
				if (extract == 0) {
					continue;
				}
				transaction.commit();
				return directCopy(((ItemResourceAccessor) (Object) variant).create$getInnerStack(), (int) extract);
			}
		}
		return ItemStack.EMPTY;
	}

	@Override
	public ItemStack extractAny(int maxAmount) {
		if (maxAmount == 0) {
			return ItemStack.EMPTY;
		}
		try (Transaction transaction = Transaction.openRoot()) {
			for (ItemSlotView view : storage.nonEmptyViews()) {
				ItemResource variant = view.getResource();
				long extract = storage.extract(variant, maxAmount, transaction);
				if (extract == 0) {
					continue;
				}
				transaction.commit();
				return directCopy(((ItemResourceAccessor) (Object) variant).create$getInnerStack(), (int) extract);
			}
		}
		return ItemStack.EMPTY;
	}

	@Override
	public ItemStack extractAnyMax() {
		try (Transaction transaction = Transaction.openRoot()) {
			for (ItemSlotView view : storage.nonEmptyViews()) {
				ItemResource variant = view.getResource();
				int maxAmount = variant.getComponents().getOrDefault(DataComponents.MAX_STACK_SIZE, 1);
				long extract = storage.extract(variant, maxAmount, transaction);
				if (extract == 0) {
					continue;
				}
				transaction.commit();
				return directCopy(((ItemResourceAccessor) (Object) variant).create$getInnerStack(), (int) extract);
			}
		}
		return ItemStack.EMPTY;
	}

	@Override
	public ItemStack extractMax(Predicate<ItemStack> predicate) {
		try (Transaction transaction = Transaction.openRoot()) {
			for (ItemSlotView view : storage.nonEmptyViews()) {
				ItemResource variant = view.getResource();
				ItemStack stack = ((ItemResourceAccessor) (Object) variant).create$getInnerStack();
				if (predicate.test(stack)) {
					int maxAmount = variant.getComponents().getOrDefault(DataComponents.MAX_STACK_SIZE, 1);
					long extract = storage.extract(variant, maxAmount, transaction);
					if (extract == 0) {
						continue;
					}
					transaction.commit();
					return directCopy(stack, (int) extract);
				}
			}
		}
		return ItemStack.EMPTY;
	}

	@Override
	public int extractAll(Predicate<ItemStack> predicate, int maxAmount) {
		if (maxAmount == 0) {
			return 0;
		}
		long remaining = maxAmount;
		try (Transaction transaction = Transaction.openRoot()) {
			for (ItemSlotView view : storage.nonEmptyViews()) {
				ItemResource variant = view.getResource();
				if (predicate.test(((ItemResourceAccessor) (Object) variant).create$getInnerStack())) {
					long extract = view.extract(variant, remaining, transaction);
					if (extract == remaining) {
						transaction.commit();
						return maxAmount;
					}
					remaining -= extract;
				}
			}
			transaction.commit();
		}
		return (int) (maxAmount - remaining);
	}

	@Override
	public int forceInsert(ItemStack stack) {
		return insert(stack);
	}

	@Override
	public int forceInsert(ItemStack stack, int maxAmount) {
		return insert(stack, maxAmount);
	}

	@Override
	public boolean forcePreciseInsert(ItemStack stack) {
		return preciseInsert(stack);
	}

	@Override
	public boolean forcePreciseInsert(ItemStack stack, int maxAmount) {
		return preciseInsert(stack, maxAmount);
	}

	@Override
	public int getMaxStackSize() {
		return capacity;
	}

	@Override
	public int getSlotLimit(int slot) {
		S view = slot < getContainerSize() ? getSlotView(slot) : null;
		return view == null ? 0 : (int) Math.min(view.getGeneralCapacity(), Integer.MAX_VALUE);
	}

	@Nullable
	protected abstract S getSlotView(int slot);

	@Override
	public ItemStack getItem(int slot) {
		if (slot >= getContainerSize()) {
			return ItemStack.EMPTY;
		}
		ItemSlotView view = getSlotView(slot);
		if (view == null) {
			return ItemStack.EMPTY;
		}
		ItemResource variant = view.getResource();
		return new ItemStack(variant.typeHolder(), (int) view.getAmount(), variant.getComponentsPatch());
	}

	protected void init() {
		int max = 0;
		for (ItemSlotView view : storage) {
			long capacity = view.getCapacity();
			if (max < capacity) {
				max = (int) capacity;
			}
		}
		capacity = max;
	}

	protected abstract void insert(S view, ItemResource variant, int amount, Transaction transaction);

	@Override
	public int insert(ItemStack stack) {
		int maxAmount = stack.getCount();
		if (maxAmount == 0) {
			return 0;
		}
		return insert(stack, maxAmount);
	}

	@Override
	public int insert(ItemStack stack, int maxAmount) {
		try (Transaction transaction = Transaction.openRoot()) {
			long insert = storage.insert(
				ItemResource.of(stack.getItem(), stack.getComponentsPatch()),
				maxAmount,
				transaction
			);
			transaction.commit();
			return (int) insert;
		}
	}

	@Override
	public List<ItemStack> insert(List<ItemStack> stacks) {
		int listSize = stacks.size();
		if (listSize == 0) {
			return stacks;
		}
		if (listSize == 1) {
			ItemStack stack = stacks.getFirst();
			int count = stack.getCount();
			int insert = insert(stacks.getFirst(), count);
			if (count == insert) {
				return List.of();
			}
			if (insert == 0) {
				return stacks;
			}
			return List.of(directCopy(stack, count - insert));
		}
		Object2IntLinkedOpenCustomHashMap<ItemStack> map = new Object2IntLinkedOpenCustomHashMap<>(
			ITEM_STACK_HASH_STRATEGY);
		for (ItemStack stack : stacks) {
			map.merge(stack, stack.getCount(), Integer::sum);
		}
		Object2IntSortedMap.FastSortedEntrySet<ItemStack> entries = map.object2IntEntrySet();
		if (entries.size() == 1) {
			Object2IntMap.Entry<ItemStack> entry = entries.first();
			ItemStack stack = entry.getKey();
			int count = entry.getIntValue();
			int insert = insert(stack, count);
			if (count == insert) {
				return List.of();
			}
			if (insert == 0) {
				return stacks;
			}
			return List.of(directCopy(stack, count - insert));
		}
		try (Transaction transaction = Transaction.openRoot()) {
			boolean dirty = false;
			ObjectIterator<Object2IntMap.Entry<ItemStack>> iterator = entries.fastIterator();
			do {
				Object2IntMap.Entry<ItemStack> entry = iterator.next();
				ItemStack stack = entry.getKey();
				int count = entry.getIntValue();
				long insert = storage.insert(
					ItemResource.of(stack.getItem(), stack.getComponentsPatch()),
					count,
					transaction
				);
				if (insert == count) {
					iterator.remove();
					if (entries.isEmpty()) {
						transaction.commit();
						return List.of();
					}
					dirty = true;
				} else if (insert != 0) {
					entry.setValue(count - (int) insert);
					dirty = true;
				}
			} while (iterator.hasNext());
			if (dirty) {
				List<ItemStack> result = new ArrayList<>();
				for (Object2IntMap.Entry<ItemStack> entry : entries) {
					ItemStack stack = entry.getKey();
					int count = entry.getIntValue();
					if (stack.getCount() == count) {
						result.add(stack);
					} else {
						result.add(directCopy(stack, count));
					}
				}
				transaction.commit();
				return result;
			}
			return stacks;
		}
	}

	@Override
	public int insert(ItemStack stack, int maxAmount, int start, int end) {
		return insert(stack, maxAmount);
	}

	@Override
	public List<ItemStack> insert(List<ItemStack> stacks, int start, int end) {
		return insert(stacks);
	}

	@Override
	public int insertExist(ItemStack stack) {
		int maxAmount = stack.getCount();
		if (maxAmount == 0) {
			return 0;
		}
		return insertExist(stack, maxAmount);
	}

	@Override
	public int insertExist(ItemStack stack, int maxAmount) {
		try (Transaction transaction = Transaction.openRoot()) {
			long insert = storage.insert(
				ItemResource.of(stack.getItem(), stack.getComponentsPatch()),
				maxAmount,
				transaction
			);
			transaction.commit();
			return (int) insert;
		}
	}

	@Override
	public boolean isEmpty() {
		for (ItemSlotView _ : storage.nonEmptyViews()) {
			return false;
		}
		return true;
	}

	@Override
	public java.util.Iterator<ItemStack> iterator() {
		return storage.supportsExtraction() ? new Iterator(storage) : Collections.emptyIterator();
	}

	@Override
	public boolean preciseExtract(ItemStack stack) {
		if (stack.isEmpty()) {
			return true;
		}
		try (Transaction transaction = Transaction.openRoot()) {
			int amount = stack.getCount();
			long extract = storage.extract(
				ItemResource.of(stack.getItem(), stack.getComponentsPatch()),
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
	public ItemStack preciseExtract(Predicate<ItemStack> predicate, int maxAmount) {
		if (maxAmount == 0) {
			return ItemStack.EMPTY;
		}
		for (ItemSlotView view : storage.nonEmptyViews()) {
			ItemResource variant = view.getResource();
			ItemStack stack = ((ItemResourceAccessor) (Object) variant).create$getInnerStack();
			if (predicate.test(stack)) {
				try (Transaction transaction = Transaction.openRoot()) {
					long extract = storage.extract(variant, maxAmount, transaction);
					if (extract != maxAmount) {
						continue;
					}
					transaction.commit();
					return directCopy(stack, maxAmount);
				}
			}
		}
		return ItemStack.EMPTY;
	}

	@Override
	public boolean preciseInsert(ItemStack stack) {
		int maxAmount = stack.getCount();
		if (maxAmount == 0) {
			return true;
		}
		return preciseInsert(stack, maxAmount);
	}

	@Override
	public boolean preciseInsert(ItemStack stack, int maxAmount) {
		try (Transaction transaction = Transaction.openRoot()) {
			long insert = storage.insert(
				ItemResource.of(stack.getItem(), stack.getComponentsPatch()),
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
	public boolean preciseInsert(List<ItemStack> stacks) {
		int listSize = stacks.size();
		if (listSize == 0) {
			return true;
		}
		if (listSize == 1) {
			return preciseInsert(stacks.getFirst());
		}
		Object2IntLinkedOpenCustomHashMap<ItemStack> map = new Object2IntLinkedOpenCustomHashMap<>(
			ITEM_STACK_HASH_STRATEGY);
		for (ItemStack stack : stacks) {
			map.merge(stack, stack.getCount(), Integer::sum);
		}
		Object2IntSortedMap.FastSortedEntrySet<ItemStack> entries = map.object2IntEntrySet();
		if (entries.size() == 1) {
			Object2IntMap.Entry<ItemStack> entry = entries.first();
			return preciseInsert(entry.getKey(), entry.getIntValue());
		}
		try (Transaction transaction = Transaction.openRoot()) {
			ObjectIterator<Object2IntMap.Entry<ItemStack>> iterator = entries.fastIterator();
			do {
				Object2IntMap.Entry<ItemStack> entry = iterator.next();
				ItemStack stack = entry.getKey();
				int count = entry.getIntValue();
				long insert = storage.insert(
					ItemResource.of(stack.getItem(), stack.getComponentsPatch()),
					count,
					transaction
				);
				if (insert < count) {
					return false;
				}
			} while (iterator.hasNext());
			transaction.commit();
			return true;
		}
	}

	@Override
	public ItemStack removeItemNoUpdate(int slot) {
		if (slot >= getContainerSize()) {
			return ItemStack.EMPTY;
		}
		ItemSlotView view = getSlotView(slot);
		if (view == null) {
			return ItemStack.EMPTY;
		}
		ItemResource variant = view.getResource();
		long amount = view.getAmount();
		if (variant.isEmpty() || amount == 0) {
			return ItemStack.EMPTY;
		}
		try (Transaction transaction = Transaction.openRoot()) {
			amount = view.extract(variant, amount, transaction);
			transaction.commit();
		}
		return new ItemStack(variant.typeHolder(), (int) amount, variant.getComponentsPatch());
	}

	@Override
	public ItemStack removeItem(int slot, int amount) {
		if (slot >= getContainerSize()) {
			return ItemStack.EMPTY;
		}
		ItemSlotView view = getSlotView(slot);
		if (view == null) {
			return ItemStack.EMPTY;
		}
		ItemResource variant = view.getResource();
		if (variant.isEmpty() || view.getAmount() == 0) {
			return ItemStack.EMPTY;
		}
		try (Transaction transaction = Transaction.openRoot()) {
			amount = (int) view.extract(variant, amount, transaction);
			transaction.commit();
		}
		return new ItemStack(variant.typeHolder(), amount, variant.getComponentsPatch());
	}

	@Override
	public void setItem(int slot, ItemStack stack) {
		if (slot >= getContainerSize()) {
			return;
		}
		S view = getSlotView(slot);
		if (view == null) {
			return;
		}
		ItemResource variant = view.getResource();
		try (Transaction transaction = Transaction.openRoot()) {
			if (variant.isEmpty() || view.getAmount() == 0) {
				if (stack.isEmpty()) {
					return;
				}
				insert(
					view,
					ItemResource.of(stack.getItem(), stack.getComponentsPatch()),
					stack.getCount(),
					transaction
				);
			} else if (variant.matches(stack)) {
				int amount = stack.getCount();
				int targetCount = (int) view.getAmount();
				if (amount == targetCount) {
					return;
				}
				int change = targetCount - amount;
				if (amount < targetCount) {
					insert(view, variant, change, transaction);
				} else {
					view.extract(variant, change, transaction);
				}
			} else {
				view.extract(variant, view.getAmount(), transaction);
				insert(
					view,
					ItemResource.of(stack.getItem(), stack.getComponentsPatch()),
					stack.getCount(),
					transaction
				);
			}
			transaction.commit();
		}
	}

	@Override
	public boolean update(Predicate<ItemStack> predicate, Function<ItemStack, ItemStack> update) {
		for (ItemSlotView view : storage.nonEmptyViews()) {
			ItemResource variant = view.getResource();
			ItemStack stack = ((ItemResourceAccessor) (Object) variant).create$getInnerStack();
			if (predicate.test(stack)) {
				try (Transaction transaction = Transaction.openRoot()) {
					long amount = view.getAmount();
					ItemStack replace = update.apply(new ItemStack(
						variant.typeHolder(),
						(int) amount,
						variant.getComponentsPatch()
					));
					if (ItemStack.isSameItemSameComponents(stack, replace)) {
						int count = replace.getCount();
						if (count == amount) {
							return true;
						}
						long change;
						if (count < amount) {
							change = view.extract(variant, amount - count, transaction);
						} else {
							change = storage.insert(variant, count - amount, transaction);
						}
						if (change != 0) {
							transaction.commit();
							return true;
						}
					} else {
						long extract = view.extract(variant, amount, transaction);
						if (extract != 0) {
							if (replace.isEmpty()) {
								transaction.commit();
								return true;
							}
							long insert = storage.insert(
								ItemResource.of(replace.getItem(), replace.getComponentsPatch()),
								replace.getCount(),
								transaction
							);
							if (insert != 0) {
								transaction.commit();
								return true;
							}
						}
						return false;
					}
				}
			}
		}
		return false;
	}

	@Override
	public Stream<ItemStack> stream() {
		return storage.supportsExtraction() ? ItemInventory.super.stream() : Stream.empty();
	}

	protected static class Slotted extends InventoryWrapper<ItemHandlerView, ItemSlotView> {
		public Slotted(ItemHandlerView storage) {
			super(storage);
		}

		@Override
		protected ItemSlotView getSlotView(int slot) {
			return storage.getSlot(slot);
		}

		@Override
		protected void insert(
			ItemSlotView view,
			ItemResource variant,
			int amount,
			Transaction transaction
		) {
			view.insert(variant, amount, transaction);
		}

		@Override
		public int insertExist(ItemStack stack) {
			if (stack.isEmpty()) {
				return 0;
			}
			try (Transaction transaction = Transaction.openRoot()) {
				List<ItemSlotView> emptys = new ArrayList<>();
				ItemResource variant = ItemResource.of(stack.getItem(), stack.getComponentsPatch());
				int maxAmount = stack.getCount();
				long remaining = maxAmount;
				for (int i = 0, size = storage.getSlotCount(); i < size; i++) {
					ItemSlotView target = storage.getSlot(i);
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
				for (ItemSlotView target : emptys) {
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
		public int countSpace(ItemStack stack, int maxAmount, int start, int end) {
			try (Transaction transaction = Transaction.openRoot()) {
				ItemResource variant = ItemResource.of(stack.getItem(), stack.getComponentsPatch());
				long remaining = maxAmount;
				for (int i = start; i <= end; i++) {
					ItemSlotView target = storage.getSlot(i);
					long insert = target.insert(variant, remaining, transaction);
					if (insert == remaining) {
						return maxAmount;
					}
					remaining -= insert;
				}
				return maxAmount - (int) remaining;
			}
		}

		@Override
		public boolean countSpace(List<ItemStack> stacks, int start, int end) {
			int listSize = stacks.size();
			if (listSize == 0) {
				return true;
			}
			if (listSize == 1) {
				ItemStack stack = stacks.getFirst();
				int count = stack.getCount();
				return countSpace(stack, count, start, end) == count;
			}
			Object2IntLinkedOpenCustomHashMap<ItemStack> map = new Object2IntLinkedOpenCustomHashMap<>(
				ITEM_STACK_HASH_STRATEGY);
			for (ItemStack stack : stacks) {
				map.merge(stack, stack.getCount(), Integer::sum);
			}
			Object2IntSortedMap.FastSortedEntrySet<ItemStack> entries = map.object2IntEntrySet();
			if (entries.size() == 1) {
				Object2IntMap.Entry<ItemStack> entry = entries.first();
				ItemStack stack = entry.getKey();
				int count = entry.getIntValue();
				return countSpace(stack, count, start, end) == count;
			}
			try (Transaction transaction = Transaction.openRoot()) {
				ObjectIterator<Object2IntMap.Entry<ItemStack>> iterator = entries.fastIterator();
				do {
					Object2IntMap.Entry<ItemStack> entry = iterator.next();
					ItemStack stack = entry.getKey();
					int count = entry.getIntValue();
					ItemResource variant = ItemResource.of(stack.getItem(), stack.getComponentsPatch());
					long remaining = count;
					for (int i = start; i <= end; i++) {
						ItemSlotView target = storage.getSlot(i);
						remaining -= target.insert(variant, remaining, transaction);
						if (remaining == 0) {
							break;
						}
					}
					if (remaining == 0) {
						iterator.remove();
						if (entries.isEmpty()) {
							return true;
						}
					} else if (remaining != count) {
						entry.setValue((int) remaining);
					}
				} while (iterator.hasNext());
				return false;
			}
		}

		@Override
		public int insert(ItemStack stack, int maxAmount, int start, int end) {
			try (Transaction transaction = Transaction.openRoot()) {
				ItemResource variant = ItemResource.of(stack.getItem(), stack.getComponentsPatch());
				long remaining = maxAmount;
				for (int i = start; i <= end; i++) {
					ItemSlotView target = storage.getSlot(i);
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
		public List<ItemStack> insert(List<ItemStack> stacks) {
			int listSize = stacks.size();
			if (listSize == 0) {
				return stacks;
			}
			if (listSize == 1) {
				ItemStack stack = stacks.getFirst();
				int count = stack.getCount();
				int insert = insert(stacks.getFirst(), count);
				if (count == insert) {
					return List.of();
				}
				if (insert == 0) {
					return stacks;
				}
				return List.of(directCopy(stack, count - insert));
			}
			Object2IntLinkedOpenCustomHashMap<ItemStack> map = new Object2IntLinkedOpenCustomHashMap<>(
				ITEM_STACK_HASH_STRATEGY);
			for (ItemStack stack : stacks) {
				map.merge(stack, stack.getCount(), Integer::sum);
			}
			Object2IntSortedMap.FastSortedEntrySet<ItemStack> entries = map.object2IntEntrySet();
			if (entries.size() == 1) {
				Object2IntMap.Entry<ItemStack> entry = entries.first();
				ItemStack stack = entry.getKey();
				int count = entry.getIntValue();
				int insert = insert(stack, count);
				if (count == insert) {
					return List.of();
				}
				if (insert == 0) {
					return stacks;
				}
				return List.of(directCopy(stack, count - insert));
			}
			try (Transaction transaction = Transaction.openRoot()) {
				boolean dirty = false;
				Map<ItemStack, ItemResource> cache = new IdentityHashMap<>();
				for (int i = 0, size = storage.getSlotCount(); i < size; i++) {
					ItemSlotView slot = storage.getSlot(i);
					ObjectIterator<Object2IntMap.Entry<ItemStack>> iterator = entries.fastIterator();
					do {
						Object2IntMap.Entry<ItemStack> entry = iterator.next();
						ItemStack stack = entry.getKey();
						int count = entry.getIntValue();
						ItemResource variant = cache.computeIfAbsent(stack, ItemResource::of);
						long insert = slot.insert(variant, count, transaction);
						if (insert == 0) {
							continue;
						}
						if (insert == count) {
							iterator.remove();
							if (entries.isEmpty()) {
								transaction.commit();
								return List.of();
							}
						} else {
							entry.setValue(count - (int) insert);
						}
						dirty = true;
						break;
					} while (iterator.hasNext());
				}
				if (dirty) {
					List<ItemStack> result = new ArrayList<>();
					for (Object2IntMap.Entry<ItemStack> entry : entries) {
						ItemStack stack = entry.getKey();
						int count = entry.getIntValue();
						if (stack.getCount() == count) {
							result.add(stack);
						} else {
							result.add(directCopy(stack, count));
						}
					}
					transaction.commit();
					return result;
				}
				return stacks;
			}
		}

		@Override
		public List<ItemStack> insert(List<ItemStack> stacks, int start, int end) {
			int listSize = stacks.size();
			if (listSize == 0) {
				return stacks;
			}
			if (listSize == 1) {
				ItemStack stack = stacks.getFirst();
				int count = stack.getCount();
				int insert = insert(stacks.getFirst(), count, start, end);
				if (count == insert) {
					return List.of();
				}
				if (insert == 0) {
					return stacks;
				}
				return List.of(directCopy(stack, count - insert));
			}
			Object2IntLinkedOpenCustomHashMap<ItemStack> map = new Object2IntLinkedOpenCustomHashMap<>(
				ITEM_STACK_HASH_STRATEGY);
			for (ItemStack stack : stacks) {
				map.merge(stack, stack.getCount(), Integer::sum);
			}
			Object2IntSortedMap.FastSortedEntrySet<ItemStack> entries = map.object2IntEntrySet();
			if (entries.size() == 1) {
				Object2IntMap.Entry<ItemStack> entry = entries.first();
				ItemStack stack = entry.getKey();
				int count = entry.getIntValue();
				int insert = insert(stack, count, start, end);
				if (count == insert) {
					return List.of();
				}
				if (insert == 0) {
					return stacks;
				}
				return List.of(directCopy(stack, count - insert));
			}
			try (Transaction transaction = Transaction.openRoot()) {
				boolean dirty = false;
				ObjectIterator<Object2IntMap.Entry<ItemStack>> iterator = entries.fastIterator();
				do {
					Object2IntMap.Entry<ItemStack> entry = iterator.next();
					ItemStack stack = entry.getKey();
					int count = entry.getIntValue();
					ItemResource variant = ItemResource.of(stack.getItem(), stack.getComponentsPatch());
					long remaining = count;
					for (int i = start; i <= end; i++) {
						ItemSlotView target = storage.getSlot(i);
						remaining -= target.insert(variant, remaining, transaction);
						if (remaining == 0) {
							break;
						}
					}
					if (remaining == 0) {
						iterator.remove();
						if (entries.isEmpty()) {
							transaction.commit();
							return List.of();
						}
						dirty = true;
					} else if (remaining != count) {
						entry.setValue((int) remaining);
						dirty = true;
					}
				} while (iterator.hasNext());
				if (dirty) {
					List<ItemStack> result = new ArrayList<>();
					for (Object2IntMap.Entry<ItemStack> entry : entries) {
						ItemStack stack = entry.getKey();
						int count = entry.getIntValue();
						if (stack.getCount() == count) {
							result.add(stack);
						} else {
							result.add(directCopy(stack, count));
						}
					}
					transaction.commit();
					return result;
				}
				return stacks;
			}
		}

		@Override
			public boolean update(Predicate<ItemStack> predicate, Function<ItemStack, ItemStack> update) {
			for (int i = 0, size = storage.getSlotCount(); i < size; i++) {
				ItemSlotView slot = storage.getSlot(i);
				ItemResource variant = slot.getResource();
				ItemStack stack = ((ItemResourceAccessor) (Object) variant).create$getInnerStack();
				if (predicate.test(stack)) {
					try (Transaction transaction = Transaction.openRoot()) {
						long amount = slot.getAmount();
						ItemStack replace = update.apply(new ItemStack(
							variant.typeHolder(),
							(int) amount,
							variant.getComponentsPatch()
						));
						if (ItemStack.isSameItemSameComponents(stack, replace)) {
							int count = replace.getCount();
							if (count == amount) {
								return true;
							}
							long change;
							if (count < amount) {
								change = slot.extract(variant, amount - count, transaction);
							} else {
								change = slot.insert(variant, count - amount, transaction);
							}
							if (change != 0) {
								transaction.commit();
								return true;
							}
						} else {
							long extract = slot.extract(variant, amount, transaction);
							if (extract != 0) {
								if (replace.isEmpty()) {
									transaction.commit();
									return true;
								}
								long insert = slot.insert(
									ItemResource.of(replace.getItem(), replace.getComponentsPatch()),
									replace.getCount(),
									transaction
								);
								if (insert != 0) {
									transaction.commit();
									return true;
								}
							}
							return false;
						}
					}
				}
			}
			return false;
		}

		@Override
		public int getContainerSize() {
			return storage.getSlotCount();
		}
	}

	static class Iterator implements java.util.Iterator<ItemStack> {
		private final java.util.Iterator<ItemSlotView> iterator;

		public Iterator(ItemHandlerView storage) {
			iterator = storage.iterator();
		}

		@Override
		public boolean hasNext() {
			return iterator.hasNext();
		}

		@Override
		public ItemStack next() {
			ItemSlotView view = iterator.next();
			if (view.getAmount() == 0 || view.isResourceBlank()) {
				return ItemStack.EMPTY;
			}
			ItemResource variant = view.getResource();
			return new ItemStack(variant.typeHolder(), (int) view.getAmount(), variant.getComponentsPatch());
		}
	}
}
