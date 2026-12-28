package com.simibubi.create.content.logistics.stockTicker;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.content.logistics.filter.FilterItem;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.item.ItemStack;

public class StockKeeperCategoryEdits {
	public static final int MAX_NAME_LENGTH = 28;
	private static final int MAX_CATEGORIES = 256;

	private final Map<UUID, List<ItemStack>> pools = new HashMap<>();

	private List<ItemStack> pool(ServerPlayer player) {
		return pools.computeIfAbsent(player.getUUID(), uuid -> new ArrayList<>());
	}

	public void submitToSlot(ServerPlayer player, StockTickerBlockEntity be, StockKeeperCategoryMenu menu, ItemStack requested) {
		ItemStack current = menu.proxyInventory.getItem(0);
		if (requested.isEmpty()) {
			if (!current.isEmpty()) {
				pool(player).add(current);
				menu.proxyInventory.setItem(0, ItemStack.EMPTY);
			}
			return;
		}
		if (!current.isEmpty() || !(requested.getItem() instanceof FilterItem)) {
			return;
		}
		ItemStack taken = take(be.categories, requested);
		if (taken == null) {
			taken = take(pool(player), requested);
		}
		if (taken != null) {
			menu.proxyInventory.setItem(0, taken);
			be.setChanged();
		}
	}

	public void menuClosed(ServerPlayer player, StockTickerBlockEntity be, StockKeeperCategoryMenu menu) {
		List<ItemStack> pool = pools.remove(player.getUUID());
		List<ItemStack> left = pool == null ? new ArrayList<>() : pool;
		ItemStack inSlot = menu.proxyInventory.getItem(0);
		if (!inSlot.isEmpty()) {
			left.add(inSlot);
			menu.proxyInventory.setItem(0, ItemStack.EMPTY);
		}
		if (left.isEmpty()) {
			return;
		}
		if (be.isRemoved()) {
			for (ItemStack stack : left) {
				player.getInventory().placeItemBackInInventory(stack, Prediction.SERVER_ONLY);
			}
			return;
		}
		be.categories.addAll(left);
		be.notifyUpdate();
	}

	public void refund(ServerPlayer player, StockTickerBlockEntity be, ItemStack filter) {
		if (filter.isEmpty()) {
			return;
		}
		ItemStack taken = take(be.categories, filter);
		if (taken == null) {
			taken = take(pool(player), filter);
		}
		if (taken != null) {
			player.getInventory().placeItemBackInInventory(taken, Prediction.SERVER_ONLY);
			be.setChanged();
		}
	}

	public void apply(ServerPlayer player, StockTickerBlockEntity be, List<ItemStack> requested) {
		if (player.containerMenu instanceof StockKeeperCategoryMenu menu && menu.contentHolder == be) {
			menuClosed(player, be, menu);
		}
		List<ItemStack> pool = pools.remove(player.getUUID());
		if (pool == null) {
			pool = new ArrayList<>();
		}
		List<ItemStack> remaining = new ArrayList<>(be.categories);
		remaining.removeIf(ItemStack::isEmpty);
		List<ItemStack> result = new ArrayList<>();

		for (ItemStack entry : requested) {
			if (result.size() >= MAX_CATEGORIES) {
				break;
			}
			if (entry.isEmpty()) {
				result.add(ItemStack.EMPTY);
				continue;
			}
			ItemStack taken = take(remaining, entry);
			if (taken == null) {
				taken = take(pool, entry);
			}
			if (taken == null) {
				continue;
			}
			Component name = entry.get(DataComponents.CUSTOM_NAME);
			if (name == null) {
				taken.remove(DataComponents.CUSTOM_NAME);
			} else {
				String text = name.getString();
				taken.set(DataComponents.CUSTOM_NAME, Component.literal(text.length() > MAX_NAME_LENGTH ? text.substring(0, MAX_NAME_LENGTH) : text));
			}
			result.add(taken);
		}

		result.addAll(remaining);
		result.addAll(pool);

		be.categories = result;
		be.notifyUpdate();
	}

	private static @Nullable ItemStack take(List<ItemStack> from, ItemStack wanted) {
		ItemStack plainWanted = withoutName(wanted);
		for (Iterator<ItemStack> iterator = from.iterator(); iterator.hasNext(); ) {
			ItemStack candidate = iterator.next();
			if (!candidate.isEmpty() && ItemStack.isSameItemSameComponents(withoutName(candidate), plainWanted)) {
				iterator.remove();
				return candidate;
			}
		}
		return null;
	}

	private static ItemStack withoutName(ItemStack stack) {
		ItemStack copy = stack.copyWithCount(1);
		copy.remove(DataComponents.CUSTOM_NAME);
		return copy;
	}
}
