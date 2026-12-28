package net.createmod.catnip.config.ui.entries;

import java.util.Locale;

import org.jspecify.annotations.Nullable;

import net.createmod.catnip.config.ConfigEntry;
import net.createmod.catnip.config.ui.ConfigAnnotations;
import net.createmod.catnip.config.ui.ConfigEditor;
import net.createmod.catnip.gui.UIRenderHelper;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class NumberEntry<T extends Number> extends TextEntry<T> {
	private static final int FIELD_WIDTH = 44;

	private final String minText;
	private final String maxText;

	public NumberEntry(ConfigEditor editor, ConfigEntry<T> entry, boolean editable) {
		super(editor, entry, editable);
		minText = hasMin(entry) ? formatBound(entry.getMin()) + " < " : "";
		maxText = hasMax(entry) ? " < " + formatBound(entry.getMax()) : "";
	}

	private static boolean hasMin(ConfigEntry<?> entry) {
		Number min = entry.getMin();
		return min != null && min.doubleValue() > (min instanceof Integer ? Integer.MIN_VALUE : -Float.MAX_VALUE);
	}

	private static boolean hasMax(ConfigEntry<?> entry) {
		Number max = entry.getMax();
		return max != null && max.doubleValue() < (max instanceof Integer ? Integer.MAX_VALUE : Float.MAX_VALUE);
	}

	private static String formatBound(Number bound) {
		String plain = String.valueOf(bound);
		String scientific = String.format(Locale.ROOT, "%.2E", bound.doubleValue());
		return scientific.length() < plain.length() ? scientific : plain;
	}

	@Override
	protected @Nullable String describeRange() {
		boolean min = hasMin(entry);
		boolean max = hasMax(entry);
		if (min && max) {
			return entry.getMin() + " ~ " + entry.getMax();
		}
		if (min) {
			return "> " + entry.getMin();
		}
		return max ? "< " + entry.getMax() : null;
	}

	@Override
	protected String describe(T value) {
		String display = metadata.annotations().get(ConfigAnnotations.IntDisplay.HEX.getName());
		if (display == null || !(value instanceof Integer number)) {
			return super.describe(value);
		}
		return switch (display) {
			case "#", "0x" -> display + Integer.toHexString(number).toUpperCase(Locale.ROOT);
			case "0b" -> display + Integer.toBinaryString(number);
			default -> super.describe(value);
		};
	}

	@Override
	protected void layout(int x, int y, int width, int height) {
		super.layout(x, y, width, height);
		int left = x + getLabelWidth() + 4 + font.width(minText);
		int right = x + width - RESET_WIDTH - font.width(maxText);
		int fieldWidth = Math.max(20, metadata.annotations().containsKey(ConfigAnnotations.IntDisplay.HEX.getName()) ? right - left : Math.min(right - left, FIELD_WIDTH));
		field.setX(Math.max(left, Math.min(right - fieldWidth, left + (right - left - fieldWidth) / 2)));
		field.setWidth(fieldWidth);
	}

	@Override
	public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float partialTicks) {
		super.extractContent(graphics, mouseX, mouseY, hovered, partialTicks);
		int color = UIRenderHelper.COLOR_TEXT_DARKER.getFirst().getRGB();
		int y = field.getY() + 5;
		graphics.text(font, minText, field.getX() - font.width(minText), y, color);
		graphics.text(font, maxText, field.getRight(), y, color);
	}
}
