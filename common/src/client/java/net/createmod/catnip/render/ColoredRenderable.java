package net.createmod.catnip.render;

import net.createmod.catnip.theme.Color;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public interface ColoredRenderable {

	void render(GuiGraphicsExtractor graphics, int x, int y, Color c);

}
