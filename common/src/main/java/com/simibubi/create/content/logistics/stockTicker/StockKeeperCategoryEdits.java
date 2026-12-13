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

/**
 * Keeps the stock keeper's category editor honest.
 * <p>
 * The editor screen rearranges categories on the client and only reports the result. So the server keeps its own
 * account of which filters really changed hands: filters a player dropped into the editor slot or lifted out of an
 * existing category sit in that player's pool while the editor is open, and go back into the categories when it
 * closes, so a disconnect never loses one. Edits and refunds may only use filters that are in the categories or in
 * the pool, which stops a modified client from conjuring filters.
 */
public class StockKeeperCategoryEdits {
	/**
	 * Longest category name the editor lets you type.
	 */
	public static final int MAX_NAME_LENGTH = 28;
	private static final int MAX_CATEGORIES = 256;

	private final Map<UUID, List<ItemStack>> pools = new HashMap<>();

	private List<ItemStack> pool(ServerPlayer player) {
		return pools.computeIfAbsent(player.getUUID(), uuid -> new ArrayList<>());
	}

	/**
	 * The editor asks to show {@code requested} in its slot (a category being edited), or to clear the slot once
	 * editing is done.
	 */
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

	/**
	 * The editor closed. Whatever is still in its slot or the pool becomes a category again; the final list, which
	 * arrives right after, then puts everything in order. If the stock ticker is gone, the filters go to the player.
	 */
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

	/**
	 * Deleting a category gives its filter back, if the server agrees that filter is there.
	 */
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

	/**
	 * The editor sent its final list. Entries are rebuilt from filters the server can account for, keeping the names
	 * the player typed; filters the list doesn't mention stay as categories at the end, so nothing is ever lost.
	 */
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

	/**
	 * Removes and returns the first stack in {@code from} that is the same filter as {@code wanted}, names aside.
	 */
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
