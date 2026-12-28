package net.createmod.catnip.config.ui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.jspecify.annotations.Nullable;

/**
 * What the comments of a setting say: its unit, its {@link ConfigAnnotations} and the lines meant for people.
 *
 * @param unit the unit as written, such as "in Ticks"
 */
public record ConfigMetadata(@Nullable String unit, Map<String, String> annotations, List<String> lines) {
	private static final Pattern UNIT = Pattern.compile("\\[(in .*)]");
	private static final Pattern ANNOTATION = Pattern.compile("\\[@cui:([^:]*)(?::(.*))?]");

	public static ConfigMetadata of(List<String> comments) {
		String unit = null;
		Map<String, String> annotations = new HashMap<>();
		List<String> lines = new ArrayList<>();
		for (String line : comments) {
			if (line.isBlank()) {
				continue;
			}
			Matcher annotation = ANNOTATION.matcher(line);
			if (annotation.matches()) {
				String value = annotation.group(2);
				annotations.putIfAbsent(annotation.group(1), value == null ? "" : value);
				continue;
			}
			Matcher matcher = UNIT.matcher(line);
			if (matcher.matches()) {
				unit = matcher.group(1);
			}
			lines.add(line);
		}
		return new ConfigMetadata(unit, annotations, lines);
	}

	public boolean requiresRelog() {
		return annotations.containsKey(ConfigAnnotations.RequiresRelog.TRUE.getName());
	}

	public boolean requiresRestart() {
		return annotations.containsKey(ConfigAnnotations.RequiresRestart.CLIENT.getName());
	}
}
