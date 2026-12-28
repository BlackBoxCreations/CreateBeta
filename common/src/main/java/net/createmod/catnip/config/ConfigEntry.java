package net.createmod.catnip.config;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;

/**
 * One setting of a config file: where it is, what it may hold, and how to read and change it.
 */
public class ConfigEntry<T> {
	private final String path;
	private final List<String> comments;
	private final T defaultValue;
	private final @Nullable Number min;
	private final @Nullable Number max;
	private final Supplier<T> getter;
	private final Consumer<T> setter;

	ConfigEntry(
		String path,
		List<String> comments,
		T defaultValue,
		@Nullable Number min,
		@Nullable Number max,
		Supplier<T> getter,
		Consumer<T> setter
	) {
		this.path = path;
		this.comments = comments;
		this.defaultValue = defaultValue;
		this.min = min;
		this.max = max;
		this.getter = getter;
		this.setter = setter;
	}

	/**
	 * The names of all sections around this setting and its own, joined by dots.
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

	public T getDefault() {
		return defaultValue;
	}

	public @Nullable Number getMin() {
		return min;
	}

	public @Nullable Number getMax() {
		return max;
	}

	public T get() {
		return getter.get();
	}

	/**
	 * Changes the value in memory. The file is only written by {@link Builder#save()}.
	 */
	public void set(T value) {
		if (!accepts(value)) {
			throw new IllegalArgumentException(value + " is not allowed for " + path);
		}
		setter.accept(value);
	}

	public boolean accepts(T value) {
		if (!(value instanceof Number number)) {
			return true;
		}
		double d = number.doubleValue();
		return Double.isFinite(d) && (min == null || d >= min.doubleValue()) && (max == null || d <= max.doubleValue());
	}

	/**
	 * Reads a value from text written by {@link #format}. Whole numbers may also be hexadecimal or binary.
	 *
	 * @throws IllegalArgumentException if the text is no such value or out of range
	 */
	@SuppressWarnings("unchecked")
	public T parse(String text) {
		Object value = switch (defaultValue) {
			case Boolean ignored -> parseBoolean(text);
			case Integer ignored -> parseInt(text);
			case Float ignored -> Float.parseFloat(text);
			case Double ignored -> Double.parseDouble(text);
			case Enum<?> constant -> parseEnum(constant, text);
			case String ignored -> text;
			default -> throw new IllegalArgumentException("Unknown kind of setting: " + defaultValue.getClass());
		};
		if (!accepts((T) value)) {
			throw new IllegalArgumentException(text + " is not allowed for " + path);
		}
		return (T) value;
	}

	public String format(T value) {
		return value instanceof Enum<?> constant ? constant.name() : String.valueOf(value);
	}

	private static boolean parseBoolean(String text) {
		return switch (text) {
			case "true" -> true;
			case "false" -> false;
			default -> throw new IllegalArgumentException(text + " is neither true nor false");
		};
	}

	private static int parseInt(String text) {
		if (text.startsWith("#")) {
			return Integer.parseUnsignedInt(text.substring(1), 16);
		}
		if (text.startsWith("0x")) {
			return Integer.parseUnsignedInt(text.substring(2), 16);
		}
		if (text.startsWith("0b")) {
			return Integer.parseUnsignedInt(text.substring(2), 2);
		}
		return Integer.parseInt(text);
	}

	private static Enum<?> parseEnum(Enum<?> constant, String text) {
		for (Enum<?> option : constant.getDeclaringClass().getEnumConstants()) {
			if (option.name().equals(text)) {
				return option;
			}
		}
		throw new IllegalArgumentException(text + " is not one of the allowed values");
	}
}
