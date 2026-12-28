package net.createmod.catnip.config.ui.entries;

import net.createmod.catnip.config.ui.ConfigButton;
import net.createmod.catnip.config.ui.ConfigScreenList;
import net.createmod.ponder.enums.PonderGuiTextures;
import net.minecraft.network.chat.Component;

/**
 * A row that leads to another screen.
 */
public class OpenEntry extends ConfigScreenList.Entry {
	private final ConfigButton button;

	public OpenEntry(String label, Component description, Runnable open) {
		super(label);
		button = addWidget(new ConfigButton(0, 0, 35, 16, description).withIcon(PonderGuiTextures.ICON_CONFIG_OPEN));
		button.withCallback(open);
	}

	public void addTooltip(Component line) {
		tooltip.add(line);
	}

	@Override
	protected void layout(int x, int y, int width, int height) {
		button.setPosition(x + width - 108, y + 10);
	}
}
