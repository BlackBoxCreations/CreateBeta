package net.createmod.catnip.config.ui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

import org.apache.commons.lang3.StringUtils;
import org.jspecify.annotations.Nullable;

import net.createmod.catnip.config.Builder;
import net.createmod.catnip.config.ConfigEntry;
import net.createmod.catnip.config.ConfigSection;

/**
 * The unsaved changes a player has made to one config file. Settings are looked up by path every time, since a server
 * or a data pack reload can replace them while a screen is open.
 */
public class ConfigEditor {
	private final String modId;
	private final String type;
	private final Builder builder;
	private final Map<String, Object> changes = new LinkedHashMap<>();

	public ConfigEditor(String modId, String type, Builder builder) {
		this.modId = modId;
		this.type = type;
		this.builder = builder;
	}

	public String getModId() {
		return modId;
	}

	public String getType() {
		return type;
	}

	/**
	 * @param path the path of a section, empty for the whole file
	 */
	public @Nullable ConfigSection getSection(String path) {
		ConfigSection section = builder.getRootSection();
		if (path.isEmpty()) {
			return section;
		}
		for (String name : path.split("\\.")) {
			ConfigSection next = null;
			for (ConfigSection inner : section.getSections()) {
				if (inner.getName().equals(name)) {
					next = inner;
					break;
				}
			}
			if (next == null) {
				return null;
			}
			section = next;
		}
		return section;
	}

	/**
	 * The section to show for the given one. Sections that only hold one other section are skipped.
	 */
	public static ConfigSection skipLoneSections(ConfigSection section) {
		while (section.getEntries().isEmpty() && section.getSections().size() == 1) {
			section = section.getSections().iterator().next();
		}
		return section;
	}

	/**
	 * What the setting will be after saving.
	 */
	@SuppressWarnings("unchecked")
	public <T> T getValue(ConfigEntry<T> entry) {
		Object changed = changes.get(entry.getPath());
		return changed != null ? (T) changed : current(entry).get();
	}

	@SuppressWarnings("unchecked")
	private <T> ConfigEntry<T> current(ConfigEntry<T> entry) {
		ConfigEntry<?> current = builder.getEntry(entry.getPath());
		return current == null ? entry : (ConfigEntry<T>) current;
	}

	public <T> void setValue(ConfigEntry<T> entry, T value) {
		if (value.equals(current(entry).get())) {
			changes.remove(entry.getPath());
		} else {
			changes.put(entry.getPath(), value);
		}
	}

	public boolean isChanged(String path) {
		return changes.containsKey(path);
	}

	public int getChangeCount() {
		return changes.size();
	}

	/**
	 * Forgets the unsaved change of one setting.
	 */
	public void revert(ConfigEntry<?> entry) {
		changes.remove(entry.getPath());
	}

	public void discard() {
		changes.clear();
	}

	/**
	 * Sets everything in the file back to its default, without saving yet.
	 */
	public void resetAll() {
		builder.getRootSection().forEachEntry(this::reset);
	}

	public <T> void reset(ConfigEntry<T> entry) {
		setValue(entry, entry.getDefault());
	}

	public List<ConfigMetadata> getChangedMetadata() {
		List<ConfigMetadata> metadata = new ArrayList<>();
		for (String path : changes.keySet()) {
			ConfigEntry<?> entry = builder.getEntry(path);
			if (entry != null) {
				metadata.add(ConfigMetadata.of(entry.getComments()));
			}
		}
		return metadata;
	}

	/**
	 * Applies all changes and forgets them.
	 *
	 * @param remote gets the new values as text by path when they belong to the server, which then saves them itself.
	 *               Null for files of this game
	 */
	public void save(@Nullable Consumer<Map<String, String>> remote) {
		Map<String, String> values = new LinkedHashMap<>();
		changes.forEach((path, value) -> {
			ConfigEntry<?> entry = builder.getEntry(path);
			if (entry != null) {
				values.put(path, apply(entry, value));
			}
		});
		changes.clear();
		if (values.isEmpty()) {
			return;
		}
		if (remote == null) {
			builder.save();
		} else {
			remote.accept(Collections.unmodifiableMap(values));
		}
	}

	@SuppressWarnings("unchecked")
	private static <T> String apply(ConfigEntry<T> entry, Object value) {
		entry.set((T) value);
		return entry.format((T) value);
	}

	/**
	 * Finds settings in a section by name. A few typos are fine in longer searches. The best matches come first.
	 */
	public static List<ConfigEntry<?>> search(ConfigSection section, String query) {
		String wanted = query.toLowerCase(Locale.ROOT).replaceAll("[\\s_]+", "");
		record Match(ConfigEntry<?> entry, float distance) {
		}
		List<Match> matches = new ArrayList<>();
		section.forEachEntry(entry -> {
			float distance = distance(wanted, entry.getName().toLowerCase(Locale.ROOT).replace("_", ""));
			if (distance >= 0) {
				matches.add(new Match(entry, distance));
			}
		});
		matches.sort(Comparator.comparing(Match::distance));
		return matches.stream().<ConfigEntry<?>>map(Match::entry).toList();
	}

	private static float distance(String query, String name) {
		if (name.contains(query)) {
			return 0;
		}
		int[] previous = new int[name.length() + 1];
		int[] row = new int[name.length() + 1];
		for (int i = 1; i <= query.length(); i++) {
			row[0] = i;
			for (int j = 1; j <= name.length(); j++) {
				int replaced = previous[j - 1] + (query.charAt(i - 1) == name.charAt(j - 1) ? 0 : 1);
				row[j] = Math.min(replaced, Math.min(row[j - 1], previous[j]) + 1);
			}
			int[] swap = previous;
			previous = row;
			row = swap;
		}
		int best = query.length();
		for (int edits : previous) {
			best = Math.min(best, edits);
		}
		return best <= query.length() / 3 ? (float) best / query.length() : -1;
	}

	/**
	 * Turns a name such as "maxBeltLength" or "large_cogwheel" into "Max Belt Length" or "Large Cogwheel".
	 */
	public static String toHumanReadable(String key) {
		StringBuilder name = new StringBuilder();
		for (String word : StringUtils.splitByCharacterTypeCamelCase(key.replace('_', ' '))) {
			if (!word.isBlank()) {
				name.append(name.isEmpty() ? "" : " ").append(StringUtils.capitalize(word));
			}
		}
		return name.toString();
	}
}
