package net.createmod.catnip.config.ui.entries;

import org.jspecify.annotations.Nullable;

import net.createmod.catnip.config.ConfigEntry;
import net.createmod.catnip.config.ui.ConfigButton;
import net.createmod.catnip.config.ui.ConfigEditor;
import net.createmod.catnip.config.ui.ConfigMetadata;
import net.createmod.catnip.config.ui.ConfigScreen;
import net.createmod.catnip.config.ui.ConfigScreenList;
import net.createmod.catnip.lang.FontHelper;
import net.createmod.catnip.lang.FontHelper.Palette;
import net.createmod.catnip.theme.Color;
import net.createmod.ponder.enums.PonderGuiTextures;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/**
 * A row for one setting, with a button that sets it back to its default.
 */
public abstract class ValueEntry<T> extends ConfigScreenList.Entry {
	/**
	 * The width of the reset button and the space around it.
	 */
	protected static final int RESET_WIDTH = 28;

	private static final Color RESTART_COLOR = new Color(0x50_601010, true).setImmutable();
	private static final Color RELOG_COLOR = new Color(0x40_eefb17, true).setImmutable();

	protected final ConfigEditor editor;
	protected final ConfigEntry<T> entry;
	protected final ConfigMetadata metadata;
	protected final boolean editable;
	private final ConfigButton resetButton;
	private final String fullPath;
	private T shown;

	protected ValueEntry(ConfigEditor editor, ConfigEntry<T> entry, boolean editable) {
		super(ConfigEditor.toHumanReadable(entry.getName()));
		this.editor = editor;
		this.entry = entry;
		this.editable = editable;
		metadata = ConfigMetadata.of(entry.getComments());
		unit = metadata.unit();
		fullPath = editor.getModId() + ":" + editor.getType() + "." + entry.getPath();
		shown = editor.getValue(entry);
		resetButton = addWidget(new ConfigButton(0, 0, RESET_WIDTH - 12, 16, Component.translatable("controls.reset"))
			.withIcon(PonderGuiTextures.ICON_CONFIG_RESET));
		resetButton.withCallback(this::reset);
		resetButton.active = editable && !isDefault();
		resetButton.updateGradientFromState();
		buildTooltip();
	}

	private void buildTooltip() {
		tooltip.add(Component.literal(label).withStyle(ChatFormatting.WHITE));
		for (String line : metadata.lines()) {
			tooltip.addAll(FontHelper.cutTextComponent(Component.literal(line.equals(".") ? " " : line), Palette.ALL_GRAY));
		}
		String range = describeRange();
		if (range != null) {
			tooltip.add(Component.translatable("catnip.ui.value_entry.range").append(": " + range).withStyle(ChatFormatting.GRAY));
		}
		if (metadata.requiresRelog()) {
			tooltip.addAll(FontHelper.cutTextComponent(Component.translatable("catnip.ui.value_entry.relog_required"), Palette.GRAY_AND_GOLD));
		}
		if (metadata.requiresRestart()) {
			tooltip.addAll(FontHelper.cutTextComponent(Component.translatable("catnip.ui.value_entry.restart_required"), Palette.GRAY_AND_RED));
		}
		String path = fullPath;
		if (font.width(path) > FontHelper.MAX_WIDTH_PER_LINE) {
			path = "..." + font.plainSubstrByWidth(path, FontHelper.MAX_WIDTH_PER_LINE - font.width("..."), true);
		}
		tooltip.add(Component.literal(path).withStyle(ChatFormatting.DARK_GRAY));
	}

	/**
	 * The allowed values as text, or null if everything goes.
	 */
	protected @Nullable String describeRange() {
		return null;
	}

	@Override
	public void tick() {
		super.tick();
		T value = editor.getValue(entry);
		if (!value.equals(shown)) {
			shown = value;
			onValueChange(value);
		}
		resetButton.setEnabled(editable && !isDefault());
	}

	protected boolean isDefault() {
		return entry.getDefault().equals(editor.getValue(entry));
	}

	/**
	 * Called when the value is no longer the one shown, whoever changed it.
	 */
	protected abstract void onValueChange(T value);

	protected void reset() {
		setValue(entry.getDefault());
	}

	protected void setValue(T value) {
		editor.setValue(entry, value);
		shown = value;
		onValueChange(value);
	}

	/**
	 * Drops the unsaved change while the widget keeps showing what was typed.
	 */
	protected void revert() {
		editor.revert(entry);
		shown = editor.getValue(entry);
	}

	protected void bumpCog(float force) {
		ConfigScreen.cogSpin.bump(3, force);
	}

	@Override
	protected boolean isChanged() {
		return editor.isChanged(entry.getPath());
	}

	@Override
	protected @Nullable Color getChangeColor() {
		if (metadata.requiresRestart()) {
			return RESTART_COLOR;
		}
		return metadata.requiresRelog() ? RELOG_COLOR : null;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
		if (super.mouseClicked(event, doubled)) {
			return true;
		}
		if (event.button() != 0 || !event.hasControlDown() || !isOverLabel(event.x(), event.y())) {
			return false;
		}
		Minecraft.getInstance().keyboardHandler.setClipboard(fullPath);
		flash();
		return true;
	}

	@Override
	protected void layout(int x, int y, int width, int height) {
		resetButton.setPosition(x + width - RESET_WIDTH + 6, y + 10);
	}
}
