package net.createmod.catnip.config.ui.entries;

import net.createmod.catnip.config.ConfigEntry;
import net.createmod.catnip.config.ui.ConfigEditor;
import net.createmod.catnip.gui.UIRenderHelper;
import net.createmod.catnip.gui.widget.AbstractSimiWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

/**
 * A row with a text field. What is typed only counts while it is a value the setting allows, and turns red otherwise.
 */
public class TextEntry<T> extends ValueEntry<T> {
	private static final int MAX_LENGTH = 1024;

	protected final EditBox field;
	private boolean updating;

	public TextEntry(ConfigEditor editor, ConfigEntry<T> entry, boolean editable) {
		super(editor, entry, editable);
		field = addWidget(new EditBox(font, 0, 0, 40, 18, Component.literal(label)));
		field.setMaxLength(MAX_LENGTH);
		field.setEditable(editable);
		field.setResponder(this::onTyped);
		show(editor.getValue(entry));
	}

	protected String describe(T value) {
		return entry.format(value);
	}

	private void show(T value) {
		updating = true;
		field.setValue(describe(value));
		field.moveCursorToStart(false);
		field.setTextColor(UIRenderHelper.COLOR_TEXT.getFirst().getRGB());
		updating = false;
	}

	private void onTyped(String text) {
		if (updating) {
			return;
		}
		boolean valid;
		try {
			setValue(entry.parse(text));
			valid = true;
		} catch (IllegalArgumentException e) {
			revert();
			valid = false;
		}
		field.setTextColor((valid ? UIRenderHelper.COLOR_TEXT : AbstractSimiWidget.COLOR_FAIL).getFirst().getRGB());
	}

	/**
	 * Leaves the text alone if it already means the value, so typing "1.50" isn't turned into "1.5" halfway.
	 */
	@Override
	protected void onValueChange(T value) {
		try {
			if (entry.parse(field.getValue()).equals(value)) {
				return;
			}
		} catch (IllegalArgumentException e) {
			show(value);
			return;
		}
		show(value);
	}

	@Override
	protected void reset() {
		super.reset();
		show(entry.getDefault());
	}

	@Override
	protected void layout(int x, int y, int width, int height) {
		super.layout(x, y, width, height);
		int left = x + getLabelWidth() + 4;
		field.setPosition(left, y + 9);
		field.setWidth(x + width - RESET_WIDTH - left);
	}
}
