package net.createmod.catnip.config.ui.entries;

import net.createmod.catnip.config.ConfigEntry;
import net.createmod.catnip.config.ui.ConfigButton;
import net.createmod.catnip.config.ui.ConfigEditor;
import net.createmod.catnip.gui.widget.AbstractSimiWidget;
import net.createmod.ponder.enums.PonderGuiTextures;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class BooleanEntry extends ValueEntry<Boolean> {
	private final ConfigButton button;

	public BooleanEntry(ConfigEditor editor, ConfigEntry<Boolean> entry, boolean editable) {
		super(editor, entry, editable);
		button = addWidget(new ConfigButton(0, 0, 35, 16, Component.literal(label)));
		button.withCallback(() -> {
			boolean value = !editor.getValue(entry);
			setValue(value);
			bumpCog(value ? 15 : -16);
		});
		button.active = editable;
		button.updateGradientFromState();
		onValueChange(editor.getValue(entry));
	}

	@Override
	protected void onValueChange(Boolean value) {
		button.withIcon(value ? PonderGuiTextures.ICON_CONFIRM : PonderGuiTextures.ICON_DISABLE);
		button.withIconColor((value ? AbstractSimiWidget.COLOR_SUCCESS : AbstractSimiWidget.COLOR_FAIL).getFirst());
		button.setMessage(CommonComponents.optionStatus(Component.literal(label), value));
	}

	@Override
	protected void layout(int x, int y, int width, int height) {
		super.layout(x, y, width, height);
		button.setPosition(x + width - 80 - RESET_WIDTH, y + 10);
	}
}
