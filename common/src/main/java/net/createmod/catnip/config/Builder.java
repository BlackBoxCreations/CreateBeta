package net.createmod.catnip.config;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

import org.apache.commons.io.FileUtils;
import org.jspecify.annotations.Nullable;

import com.google.common.base.Splitter;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.simibubi.create.platform.Services;

public class Builder {
	private static final Splitter DOT_SPLITTER = Splitter.on(".");
	public static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
	public final File configDir;
	public final String type;
	private final List<JsonObject> stack = new LinkedList<>();
	private final List<String> comments = new LinkedList<>();
	private final List<String> pendingComments = new ArrayList<>();
	private final ConfigBase config;
	private JsonObject root = new JsonObject();
	private ConfigSection rootSection = new ConfigSection(null, "", List.of());
	private ConfigSection section = rootSection;
	private Map<String, ConfigEntry<?>> entries = new LinkedHashMap<>();
	public JsonObject object = root;
	public boolean ignoreComments;

	Builder(ConfigBase config, String id, String type, boolean single) {
		this.config = config;
		if (single) {
			configDir = Services.PLATFORM.getConfigDir().toFile();
		} else {
			configDir = new File(Services.PLATFORM.getConfigDir().toFile(), id);
		}
		this.type = single ? id + "-" + type : type;
		if (new File(configDir, this.type + ".json").exists()) {
			read();
		}
	}

	public static <T extends ConfigBase> T create(Supplier<T> factory, String id, String type) {
		return create(factory, id, type, false);
	}

	public static <T extends ConfigBase> T create(Supplier<T> factory, String id, String type, boolean single) {
		T config = factory.get();
		Builder builder = new Builder(config, id, type, single);
		config.registerAll(builder);
		builder.pop(builder.stack.size());
		builder.ignoreComments = true;
		builder.save();
		if (!single) {
			ConfigRegistry.add(id, type, builder);
		}
		return config;
	}

	public void pop(int depth) {
		if (depth > stack.size()) {
			throw new IllegalArgumentException("Cannot pop more than the current depth!");
		}
		for (int i = 0; i < depth; i++) {
			object = stack.removeLast();
			section = section.parent;
		}
	}

	public void pop() {
		pop(1);
	}

	/**
	 * Takes over new settings for the whole file and keeps every value object that is looked up by its config class.
	 *
	 * @param settings the settings to use, or null to read the file again
	 */
	public void reload(@Nullable JsonObject settings) {
		if (settings == null) {
			read();
		} else {
			root = settings;
		}
		stack.clear();
		object = root;
		rootSection = new ConfigSection(null, "", List.of());
		section = rootSection;
		entries = new LinkedHashMap<>();
		config.depth = 0;
		config.registerAll(this);
		pop(stack.size());
	}

	/**
	 * Everything in this file, in the form it is saved in.
	 */
	public JsonObject getRoot() {
		return root;
	}

	public ConfigSection getRootSection() {
		return rootSection;
	}

	/**
	 * @param path the names of all sections around the setting and its own, joined by dots
	 */
	public @Nullable ConfigEntry<?> getEntry(String path) {
		return entries.get(path);
	}

	/**
	 * Changes a setting in memory if it exists and the text is a value it allows.
	 */
	public boolean edit(String path, String text) {
		return edit(entries.get(path), text);
	}

	private static <T> boolean edit(@Nullable ConfigEntry<T> entry, String text) {
		if (entry == null) {
			return false;
		}
		try {
			entry.set(entry.parse(text));
			return true;
		} catch (IllegalArgumentException e) {
			return false;
		}
	}

	public Builder comment(String... value) {
		pendingComments.addAll(Arrays.asList(value));
		if (ignoreComments) {
			return this;
		}
		comments.addAll(Arrays.asList(value));
		return this;
	}

	public void addComments(JsonObject object) {
		if (ignoreComments) {
			return;
		}
		switch (comments.size()) {
			case 0:
				return;
			case 1:
				object.addProperty("comment", comments.getFirst());
				break;
			default:
				object.add("comment", GSON.toJsonTree(comments));
				break;
		}
		comments.clear();
	}

	private List<String> takeComments() {
		List<String> lines = List.copyOf(pendingComments);
		pendingComments.clear();
		return lines;
	}

	private <T> void track(
		String name,
		List<String> comments,
		T defaultValue,
		@Nullable Number min,
		@Nullable Number max,
		Supplier<T> getter,
		Consumer<T> setter
	) {
		pendingComments.clear();
		ConfigEntry<T> entry = new ConfigEntry<>(section.pathOf(name), comments, defaultValue, min, max, getter, setter);
		section.add(name, entry);
		entries.put(entry.getPath(), entry);
	}

	private <T, V extends ConfigValue<T>> V track(
		String name,
		List<String> comments,
		V value,
		@Nullable Number min,
		@Nullable Number max
	) {
		track(name, comments, value.getDefault(), min, max, value::get, value::set);
		return value;
	}

	public void push(String path) {
		List<String> lines = takeComments();
		for (String name : DOT_SPLITTER.split(path)) {
			stack.add(object);
			JsonObject value = object.getAsJsonObject(name);
			if (value == null) {
				value = new JsonObject();
				addComments(value);
				object.add(name, value);
			} else {
				addComments(value);
			}
			object = value;
			section = section.enter(name, lines);
		}
	}

	public StringValue define(String name, String defaultValue) {
		List<String> lines = takeComments();
		return track(name, lines, new StringValue(this, object, name, defaultValue), null, null);
	}

	public BooleanValue define(String name, boolean defaultValue) {
		List<String> lines = takeComments();
		return track(name, lines, new BooleanValue(this, object, name, defaultValue), null, null);
	}

	public DoubleRawValue define(String name, double defaultValue) {
		List<String> lines = takeComments();
		DoubleRawValue value = new DoubleRawValue(this, object, name, defaultValue);
		track(name, lines, defaultValue, null, null, value::get, value::set);
		return value;
	}

	public <T extends Enum<T>> ConfigValue<T> defineEnum(String name, T defaultValue) {
		List<String> lines = takeComments();
		return track(name, lines, new EnumValue<>(this, object, name, defaultValue), null, null);
	}

	public FloatValue defineInRange(String name, float defaultValue, float min, float max) {
		List<String> lines = takeComments();
		return track(name, lines, new FloatValue(this, object, name, defaultValue, min, max), min, max);
	}

	public IntValue defineInRange(String name, int defaultValue, int min, int max) {
		List<String> lines = takeComments();
		return track(name, lines, new IntValue(this, object, name, defaultValue, min, max), min, max);
	}

	public void read() {
		File file = new File(configDir, type + ".json");
		try {
			final String fileContents = FileUtils.readFileToString(file, StandardCharsets.UTF_8);
			JsonObject settings = GSON.fromJson(fileContents, JsonObject.class);
			if (settings != null) {
				root = settings;
				object = settings;
			}
		} catch (IOException e) {
			System.err.println("Failed to read config file: " + file.getAbsolutePath());
			e.printStackTrace();
		}
	}

	public void save() {
		if (!configDir.exists() && !configDir.mkdirs()) {
			throw new RuntimeException("Failed to write config file: " + configDir.getAbsolutePath());
		}
		String jsonStr = GSON.toJson(root);
		File file = new File(configDir, type + ".json");
		try {
			FileUtils.writeStringToFile(file, jsonStr, StandardCharsets.UTF_8);
		} catch (IOException e) {
			throw new RuntimeException("Failed to write config file: " + file.getAbsolutePath(), e);
		}
	}
}
