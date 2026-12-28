package net.createmod.catnip.lang;

import java.util.function.Supplier;
import java.util.function.ToIntFunction;

/**
 * Text measurements for tooltip code that is shared between client and server. The client installs lookups of its
 * current font and language when it starts; until then, and on a dedicated server, a fixed six pixels per character
 * and {@code en_us} stand in.
 */
public final class TextMetrics {
	private static ToIntFunction<String> width = text -> text.length() * 6;
	private static Supplier<String> language = () -> "en_us";

	private TextMetrics() {
	}

	public static void install(ToIntFunction<String> width, Supplier<String> language) {
		TextMetrics.width = width;
		TextMetrics.language = language;
	}

	public static int width(String text) {
		return width.applyAsInt(text);
	}

	public static String languageCode() {
		return language.get();
	}
}
