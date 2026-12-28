package net.createmod.catnip.config;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

/**
 * A named group of settings in a config file, in the order they were declared.
 */
public class ConfigSection {
	final @Nullable ConfigSection parent;
	private final String path;
	private final List<String> comments;
	private final Map<String, ConfigSection> sections = new LinkedHashMap<>();
	private final Map<String, ConfigEntry<?>> entries = new LinkedHashMap<>();

	ConfigSection(@Nullable ConfigSection parent, String path, List<String> comments) {
		this.parent = parent;
		this.path = path;
		this.comments = comments;
	}

	String pathOf(String name) {
		return path.isEmpty() ? name : path + "." + name;
	}

	ConfigSection enter(String name, List<String> comments) {
		return sections.computeIfAbsent(name, $ -> new ConfigSection(this, pathOf(name), comments));
	}

	void add(String name, ConfigEntry<?> entry) {
		entries.put(name, entry);
	}

	/**
	 * The names of all sections around this one and its own, joined by dots. Empty for the whole file.
	 */
	public String getPath() {
		return path;
	}

	public String getName() {
		return path.substring(path.lastIndexOf('.') + 1);
	}

	public List<String> getComments() {
		return comments;
	}

	public Collection<ConfigSection> getSections() {
		return Collections.unmodifiableCollection(sections.values());
	}

	public Collection<ConfigEntry<?>> getEntries() {
		return Collections.unmodifiableCollection(entries.values());
	}

	/**
	 * Visits every setting in this section and the ones inside it.
	 */
	public void forEachEntry(Consumer<ConfigEntry<?>> consumer) {
		entries.values().forEach(consumer);
		sections.values().forEach(section -> section.forEachEntry(consumer));
	}
}
