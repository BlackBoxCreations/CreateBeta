package com.simibubi.create.compat.computercraft.implementation;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.compat.computercraft.implementation.luaObjects.LuaComparable;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.packager.InventorySummary;

import dan200.computercraft.api.detail.VanillaDetailRegistries;
import dan200.computercraft.api.lua.LuaException;
import net.createmod.catnip.data.Glob;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.Container;

public class ComputerUtil {

	public static int bigItemStackToLuaTableFilter(
		RegistryAccess registryAccess,
		BigItemStack entry,
		Map<?, ?> filter
	) throws LuaException {
		Map<String, Object> details = VanillaDetailRegistries.ITEM_STACK.getDetails(registryAccess, entry.stack);

		details.put("count", entry.count);

		if (filter.containsKey("name") && filter.get("name") instanceof String name) {
			if (!name.contains(":")) {
				details.put("name", "minecraft:" + name);
			}
		}

		if (!deepEquals(new HashMap<>(filter), details)) {
			return 0;
		}
		return entry.count;
	}

	private static boolean deepEquals(Object fVal, @Nullable Object iVal) throws LuaException {
		if (Objects.equals(iVal, fVal)) {
			return true;
		}

		if (iVal instanceof LuaComparable iStack) {
			return deepEquals(fVal, iStack.getTableRepresentation());
		}

		if (fVal instanceof Number fn && iVal instanceof Number in) {
			return Double.compare(fn.doubleValue(), in.doubleValue()) == 0;
		}

		if (fVal instanceof Map<?, ?> fMap && fMap.get("_op") instanceof String op && fMap.get("value") != null) {
			Object fValue = fMap.get("value");
			switch (op) {
				case "not" -> {
					return !deepEquals(fValue, iVal);
				}
				case "any", "all" -> {
					final String errorMsg = op + " operator requires a list of values";

					if (!(fValue instanceof Map<?, ?> valueMap)) {
						throw new LuaException(errorMsg);
					}

					List<?> values = toOrderedList(valueMap);
					if (values == null) {
						throw new LuaException(errorMsg);
					}

					boolean isAll = op.equals("all");
					for (Object v : values) {
						boolean match = deepEquals(v, iVal);
						if (isAll) {
							if (!match) {
								return false;
							}
						} else {
							if (match) {
								return true;
							}
						}
					}
					return isAll;
				}
				case "type" -> {
					if (!(fValue instanceof String type)) {
						throw new LuaException("Type operator requires a string value");
					}
					if (iVal == null) {
						return type.equals("nil");
					}
					return switch (type) {
						case "nil" -> iVal == null;
						case "number" -> iVal instanceof Number;
						case "string" -> iVal instanceof String;
						case "boolean" -> iVal instanceof Boolean;
						case "table" -> iVal instanceof Map<?, ?> || iVal instanceof List<?>;
						case "list" -> iVal instanceof List<?>;
						case "map" -> iVal instanceof Map<?, ?>;
						case "object" -> iVal instanceof LuaComparable;
						default -> throw new LuaException("Unknown type: " + type);
					};
				}
			}

			if (iVal instanceof Number in && fValue instanceof Number val) {
				return switch (op) {
					case ">" -> in.doubleValue() > val.doubleValue();
					case ">=" -> in.doubleValue() >= val.doubleValue();
					case "<" -> in.doubleValue() < val.doubleValue();
					case "<=" -> in.doubleValue() <= val.doubleValue();
					case "==" -> in.doubleValue() == val.doubleValue();
					case "~=" -> in.doubleValue() != val.doubleValue();
					default -> throw new LuaException("Unknown operator: " + op);
				};
			}

			if (iVal instanceof String inStr && fValue instanceof String fStr) {
				return switch (op) {
					case "glob" -> inStr.matches(Glob.toRegexPattern(fStr, ""));
					case "regex" -> inStr.matches(fStr);
					default -> throw new LuaException("Unknown operator: " + op);
				};
			}

			throw new LuaException("Operator " + op + " not supported for type " + (fValue == null ? "null" :
				fValue.getClass().getSimpleName()));
		}

		Collection fColl = Collection.of(fVal);
		Collection iColl = Collection.of(iVal);
		if (fColl == null || iColl == null) {
			return false;
		}

		if (iColl.isList() && fColl.isList()) {
			return matchList(fColl, iColl);
		}
		if (iColl.isMap() && fColl.isMap()) {
			return matchMap(fColl, iColl);
		}
		return false;
	}

	private static boolean matchList(Collection f, Collection i) throws LuaException {
		switch (f.mode) {
			case EXACT -> {
				if (f.list.size() != i.list.size()) {
					return false;
				}
				for (int k = 0; k < f.list.size(); k++) {
					if (!deepEquals(f.list.get(k), i.list.get(k))) {
						return false;
					}
				}
				return true;
			}
			case CONTAINS -> {
				outer:
				for (Object fVal : f.list) {
					for (Iterator<?> it = i.list.iterator(); it.hasNext(); ) {
						Object iVal = it.next();
						if (deepEquals(fVal, iVal)) {
							it.remove();
							continue outer;
						}
					}
					return false;
				}
				return true;
			}
			case CONTAINED -> {
				outer:
				for (Object iVal : i.list) {
					for (Iterator<?> it = f.list.iterator(); it.hasNext(); ) {
						Object fVal = it.next();
						if (deepEquals(fVal, iVal)) {
							it.remove();
							continue outer;
						}
					}
					return false;
				}
				return true;
			}
		}
		return false;
	}

	private static boolean matchMap(Collection f, Collection i) throws LuaException {
		switch (f.mode) {
			case EXACT -> {
				if (!f.map.keySet().equals(i.map.keySet())) {
					return false;
				}
				for (var e : f.map.entrySet()) {
					if (!deepEquals(e.getValue(), i.map.get(e.getKey()))) {
						return false;
					}
				}
				return true;
			}
			case CONTAINS -> {
				for (var e : f.map.entrySet()) {
					if (!i.map.containsKey(e.getKey()) || !deepEquals(e.getValue(), i.map.get(e.getKey()))) {
						return false;
					}
				}
				return true;
			}
			case CONTAINED -> {
				for (var e : i.map.entrySet()) {
					if (!f.map.containsKey(e.getKey()) || !deepEquals(f.map.get(e.getKey()), e.getValue())) {
						return false;
					}
				}
				return true;
			}
		}
		return false;
	}

	private record Collection(MatchMode mode, List<?> list, Map<?, ?> map) {
		boolean isList() {
			return list != null;
		}

		boolean isMap() {
			return map != null;
		}

		@Nullable
		static Collection of(Object o) throws LuaException {
			if (o instanceof Map<?, ?> m) {
				MatchMode mode = MatchMode.parse(m.get("_mode"));
				m.remove("_mode");
				List<Object> lst = toOrderedList(m);
				return new Collection(mode, lst, m);
			}
			if (o instanceof List<?> raw) {
				return new Collection(MatchMode.CONTAINS, raw, null);
			}
			return null;
		}
	}

	private enum MatchMode {
		EXACT, CONTAINS, CONTAINED;

		static MatchMode parse(Object t) throws LuaException {
			if (!(t instanceof String s)) {
				return CONTAINS;
			}
			return switch (s.toLowerCase()) {
				case "exact" -> EXACT;
				case "contains" -> CONTAINS;
				case "contained" -> CONTAINED;
				default ->
					throw new LuaException("Invalid match mode: " + s + ", expected 'exact', 'contained' or 'contains'");
			};
		}
	}

	private static boolean isArrayLike(Map<?, ?> map) {
		int n = map.size();
		if (n == 0) {
			return true;
		}

		boolean[] seen = new boolean[n];
		for (Object keyObj : map.keySet()) {
			if (!(keyObj instanceof Number)) {
				return false;
			}
			int k = ((Number) keyObj).intValue() - 1;
			if (k != (double) k) {
				return false;
			}
			if (k < 0 || k >= n || seen[k]) {
				return false;
			}
			seen[k] = true;
		}

		for (boolean ok : seen) {
			if (!ok) {
				return false;
			}
		}

		return true;
	}

	@Nullable
	private static List<Object> toOrderedList(Map<?, ?> m) {
		if (!isArrayLike(m)) {
			return null;
		}
		int n = m.size();
		List<Object> out = new ArrayList<>(Collections.nCopies(n, null));
		for (var e : m.entrySet()) {
			out.set(((Number) e.getKey()).intValue() - 1, e.getValue());
		}
		return out;
	}

	public static Map<Integer, Map<String, ?>> list(RegistryAccess registryAccess, Container inventory) {
		Map<Integer, Map<String, ?>> result = new HashMap<>();
		var size = inventory.getContainerSize();
		for (var i = 0; i < size; i++) {
			var stack = inventory.getItem(i);
			if (!stack.isEmpty()) {
				result.put(i + 1, VanillaDetailRegistries.ITEM_STACK.getBasicDetails(registryAccess, stack));
			}
		}

		return result;
	}

	@Nullable
	public static Map<String, ?> getItemDetail(
		RegistryAccess registryAccess,
		Container inventory,
		int slot
	) throws LuaException {

		int maxSlots = inventory.getContainerSize();
		if (slot < 1 || slot > maxSlots) {
			throw new LuaException(String.format("Slot " + slot + " out of range, available slots between " + 1 + " and " + maxSlots));
		}
		var stack = inventory.getItem(slot - 1);
		return stack.isEmpty() ? null : VanillaDetailRegistries.ITEM_STACK.getDetails(registryAccess, stack);
	}

	@Nullable
	public static Map<String, ?> getItemDetail(
		RegistryAccess registryAccess,
		InventorySummary itemStacks,
		int slot
	) throws LuaException {
		List<BigItemStack> stacks = itemStacks.getStacks();
		int maxSlots = stacks.size();
		if (slot < 1 || slot > maxSlots) {
			throw new LuaException(String.format("Slot " + slot + " out of range, available slots between " + 1 + " and " + maxSlots));
		}
		BigItemStack entry = stacks.get(slot - 1);
		Map<String, Object> details = new HashMap<>(VanillaDetailRegistries.ITEM_STACK.getDetails(
			registryAccess,
			entry.stack
		));
		details.put("count", entry.count);

		return entry.stack.isEmpty() ? null : details;
	}
}
