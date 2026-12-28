package com.simibubi.create.compat.jei;

import java.util.List;

import com.simibubi.create.foundation.gui.menu.AbstractSimiContainerScreen;

import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import net.minecraft.client.renderer.Rect2i;

public class JeiExclusionZones implements IGuiContainerHandler<AbstractSimiContainerScreen<?>> {
	@Override
	public List<Rect2i> getGuiExtraAreas(AbstractSimiContainerScreen<?> containerScreen) {
		return containerScreen.getExtraAreas();
	}
}
