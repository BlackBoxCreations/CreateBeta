package net.createmod.catnip.config.ui.entries;

import java.util.Locale;

import net.createmod.catnip.config.ConfigEntry;
import net.createmod.catnip.config.ui.ConfigButton;
import net.createmod.catnip.config.ui.ConfigEditor;
import net.createmod.catnip.gui.UIRenderHelper;
import net.createmod.ponder.enums.PonderGuiTextures;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

public class EnumEntry<T extends Enum<T>> extends ValueEntry<T> {
	private static final int ARROW_WIDTH = 16;

	private final ConfigButton previous;
	private final ConfigButton next;
	private String text = "";

	public EnumEntry(ConfigEditor editor, ConfigEntry<T> entry, boolean editable) {
		super(editor, entry, editable);
		previous = addArrow(PonderGuiTextures.ICON_CONFIG_PREV, -1);
		next = addArrow(PonderGuiTextures.ICON_CONFIG_NEXT, 1);
		onValueChange(editor.getValue(entry));
	}

	private ConfigButton addArrow(PonderGuiTextures icon, int direction) {
		ConfigButton arrow = addWidget(new ConfigButton(0, 0, ARROW_WIDTH, 16, Component.literal(label)).withIcon(icon));
		arrow.withCallback(() -> cycle(direction));
		arrow.active = editable;
		arrow.updateGradientFromState();
		return arrow;
	}

	private void cycle(int direction) {
		T value = editor.getValue(entry);
		T[] options = value.getDeclaringClass().getEnumConstants();
		setValue(options[Math.floorMod(value.ordinal() + direction, options.length)]);
		bumpCog(direction * 15);
	}

	@Override
	protected void onValueChange(T value) {
		text = ConfigEditor.toHumanReadable(value.name().toLowerCase(Locale.ROOT));
		Component message = Component.literal(label + ": " + text);
		previous.setMessage(message);
		next.setMessage(message);
	}

	@Override
	protected void layout(int x, int y, int width, int height) {
		super.layout(x, y, width, height);
		previous.setPosition(x + getLabelWidth() + 4, y + 10);
		next.setPosition(x + width - RESET_WIDTH - ARROW_WIDTH - 2, y + 10);
	}

	@Override
	public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float partialTicks) {
		super.extractContent(graphics, mouseX, mouseY, hovered, partialTicks);
		int left = previous.getRight();
		int room = next.getX() - left;
		String visible = font.plainSubstrByWidth(text, room - 4);
		graphics.centeredText(font, visible, left + room / 2, previous.getY() + 4, UIRenderHelper.COLOR_TEXT.getFirst().getRGB());
	}
}
