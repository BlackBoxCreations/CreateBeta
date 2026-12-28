package net.createmod.catnip.config.ui;

import org.jspecify.annotations.Nullable;

import net.createmod.catnip.gui.widget.BoxWidget;
import net.createmod.catnip.theme.Color;
import net.createmod.ponder.enums.PonderGuiTextures;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

/**
 * A box with an icon or a label in its middle, in the color of its border.
 */
public class ConfigButton extends BoxWidget {
	private static final int ICON_SIZE = 16;

	private @Nullable PonderGuiTextures icon;
	private @Nullable Color iconColor;

	public ConfigButton(int x, int y, int width, int height, Component label) {
		super(x, y, width, height);
		setMessage(label);
	}

	public ConfigButton withIcon(PonderGuiTextures icon) {
		this.icon = icon;
		return this;
	}

	/**
	 * @param color the color to draw the icon in, or null for the one of the border
	 */
	public ConfigButton withIconColor(@Nullable Color color) {
		iconColor = color;
		return this;
	}

	/**
	 * Turns the button on or off and fades its color if that changes anything.
	 */
	public void setEnabled(boolean enabled) {
		if (active != enabled) {
			active = enabled;
			animateGradientFromState();
		}
	}

	@Override
	public void doRender(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
		super.doRender(graphics, mouseX, mouseY, partialTicks);
		Color color = active && iconColor != null ? iconColor : gradientColor.getFirst();
		if (icon != null) {
			icon.render(graphics, getX() + (width - ICON_SIZE) / 2, getY() + (height - ICON_SIZE) / 2, color);
			return;
		}
		Font font = Minecraft.getInstance().font;
		graphics.centeredText(font, getMessage(), getX() + width / 2, getY() + (height - font.lineHeight) / 2 + 1, color.getRGB());
	}
}
