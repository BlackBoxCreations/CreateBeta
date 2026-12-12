package com.simibubi.create.compat.eiv;

import java.util.List;
import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.Create;

import de.crafty.eiv.common.overlay.BlockingGuiComponent;
import de.crafty.eiv.common.overlay.OverlayManager;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.resources.Identifier;


public class EivExclusionZoneHelper {
	private static @Nullable Consumer<List<Rect2i>> setExclusionZone;
	private static @Nullable Runnable removeExclusionZone;

	public static void setExclusionZone(List<Rect2i> extraAreas) {
		if (setExclusionZone != null) {
			setExclusionZone.accept(extraAreas);
		}
	}

	public static void removeExclusionZone() {
		if (removeExclusionZone != null) {
			removeExclusionZone.run();
		}
	}

	public static void setRuntime(OverlayManager manager) {
		removeExclusionZone = () -> manager.allGuiBlockings().removeIf(comp -> comp.id().getNamespace().equals(Create.ID));
		setExclusionZone = extraAreas -> {
			List<BlockingGuiComponent> list = manager.allGuiBlockings();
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
			manager.updateOverlaysAndWidgets();
		};
	}
}
