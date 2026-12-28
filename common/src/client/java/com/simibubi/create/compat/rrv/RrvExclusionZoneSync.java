package com.simibubi.create.compat.rrv;

import java.util.List;

import com.simibubi.create.Create;
import com.simibubi.create.foundation.gui.menu.ExclusionZoneSync;

import cc.cassian.rrv.common.overlay.BlockingGuiComponent;
import cc.cassian.rrv.common.overlay.OverlayManager;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.resources.Identifier;


public record RrvExclusionZoneSync(OverlayManager manager) implements ExclusionZoneSync {
	@Override
	public void set(List<Rect2i> extraAreas) {
		List<BlockingGuiComponent> list = manager.exclusionAreas();
		list.removeIf(comp -> comp.id().getNamespace().equals(Create.ID));
		for (int i = 0, size = extraAreas.size(); i < size; i++) {
			Rect2i rect = extraAreas.get(i);
			list.add(new BlockingGuiComponent(
				Identifier.fromNamespaceAndPath(Create.ID, "exclusion_zone_" + i),
				rect.getX(),
				rect.getY(),
				rect.getWidth(),
				rect.getHeight()
			));
		}
		manager.updateOverlaysAndWidgets(true);
	}

	@Override
	public void clear() {
		manager.exclusionAreas().removeIf(comp -> comp.id().getNamespace().equals(Create.ID));
	}
}
